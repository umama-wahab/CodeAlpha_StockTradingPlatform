package com.stocktrading.database;

import com.stocktrading.model.Stock;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Stock persistence.
 */
public class StockDAO {

    private static final Logger LOGGER = Logger.getLogger(StockDAO.class.getName());

    private static final String SELECT_ALL_ACTIVE =
            "SELECT * FROM stocks WHERE is_active = 1 ORDER BY symbol";
    private static final String SELECT_BY_SYMBOL =
            "SELECT * FROM stocks WHERE symbol = ? AND is_active = 1";
    private static final String SELECT_BY_ID =
            "SELECT * FROM stocks WHERE id = ? AND is_active = 1";
    private static final String UPDATE_PRICE =
            "UPDATE stocks SET current_price = ?, daily_change = ?, " +
            "high_price = ?, low_price = ?, volume = ?, last_updated = NOW() WHERE id = ?";
    private static final String SELECT_TOP_GAINERS =
            "SELECT * FROM stocks WHERE is_active = 1 ORDER BY daily_change DESC LIMIT ?";
    private static final String SELECT_TOP_LOSERS =
            "SELECT * FROM stocks WHERE is_active = 1 ORDER BY daily_change ASC LIMIT ?";
    private static final String SEARCH_STOCKS =
            "SELECT * FROM stocks WHERE is_active = 1 AND " +
            "(symbol LIKE ? OR company_name LIKE ?) ORDER BY symbol";

    public List<Stock> findAllActive() {
        List<Stock> stocks = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_ALL_ACTIVE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) stocks.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findAllActive failed.", e);
        }
        return stocks;
    }

    public Optional<Stock> findBySymbol(String symbol) {
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_BY_SYMBOL)) {
            ps.setString(1, symbol.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findBySymbol failed.", e);
        }
        return Optional.empty();
    }

    public Optional<Stock> findById(int id) {
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findById failed.", e);
        }
        return Optional.empty();
    }

    public boolean updatePrice(Stock stock) {
        try (PreparedStatement ps = getConn().prepareStatement(UPDATE_PRICE)) {
            ps.setDouble(1, stock.getCurrentPrice());
            ps.setDouble(2, stock.getDailyChange());
            ps.setDouble(3, stock.getHighPrice());
            ps.setDouble(4, stock.getLowPrice());
            ps.setLong(5, stock.getVolume());
            ps.setInt(6, stock.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "updatePrice failed for " + stock.getSymbol(), e);
            return false;
        }
    }

    public List<Stock> getTopGainers(int limit) {
        return fetchLimited(SELECT_TOP_GAINERS, limit);
    }

    public List<Stock> getTopLosers(int limit) {
        return fetchLimited(SELECT_TOP_LOSERS, limit);
    }

    public List<Stock> search(String query) {
        List<Stock> stocks = new ArrayList<>();
        String like = "%" + query + "%";
        try (PreparedStatement ps = getConn().prepareStatement(SEARCH_STOCKS)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) stocks.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "search failed.", e);
        }
        return stocks;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private List<Stock> fetchLimited(String sql, int limit) {
        List<Stock> stocks = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) stocks.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "fetchLimited failed.", e);
        }
        return stocks;
    }

    private Stock mapRow(ResultSet rs) throws SQLException {
        Stock s = new Stock();
        s.setId(rs.getInt("id"));
        s.setSymbol(rs.getString("symbol"));
        s.setCompanyName(rs.getString("company_name"));
        s.setCurrentPrice(rs.getDouble("current_price"));
        s.setOpenPrice(rs.getDouble("open_price"));
        s.setHighPrice(rs.getDouble("high_price"));
        s.setLowPrice(rs.getDouble("low_price"));
        s.setVolume(rs.getLong("volume"));
        s.setDailyChange(rs.getDouble("daily_change"));
        s.setPrevClose(rs.getDouble("prev_close"));
        s.setSector(rs.getString("sector"));
        s.setMarketCap(rs.getDouble("market_cap"));
        s.setActive(rs.getBoolean("is_active"));
        Timestamp ts = rs.getTimestamp("last_updated");
        if (ts != null) s.setLastUpdated(ts.toLocalDateTime());
        return s;
    }

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }
}
