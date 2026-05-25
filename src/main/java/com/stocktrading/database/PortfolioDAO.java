package com.stocktrading.database;

import com.stocktrading.model.PortfolioHolding;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Portfolio (holdings) persistence.
 */
public class PortfolioDAO {

    private static final Logger LOGGER = Logger.getLogger(PortfolioDAO.class.getName());

    private static final String SELECT_BY_USER =
            "SELECT p.*, s.symbol, s.company_name, s.current_price " +
            "FROM portfolios p JOIN stocks s ON p.stock_id = s.id " +
            "WHERE p.user_id = ? AND p.quantity > 0 ORDER BY s.symbol";
    private static final String SELECT_HOLDING =
            "SELECT p.*, s.symbol, s.company_name, s.current_price " +
            "FROM portfolios p JOIN stocks s ON p.stock_id = s.id " +
            "WHERE p.user_id = ? AND p.stock_id = ?";
    private static final String UPSERT =
            "INSERT INTO portfolios (user_id, stock_id, quantity, avg_buy_price, total_invested) " +
            "VALUES (?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "quantity = VALUES(quantity), avg_buy_price = VALUES(avg_buy_price), " +
            "total_invested = VALUES(total_invested), updated_at = NOW()";
    private static final String DELETE_HOLDING =
            "DELETE FROM portfolios WHERE user_id = ? AND stock_id = ?";

    public List<PortfolioHolding> findByUser(int userId) {
        List<PortfolioHolding> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findByUser portfolio failed.", e);
        }
        return list;
    }

    public Optional<PortfolioHolding> findHolding(int userId, int stockId) {
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_HOLDING)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findHolding failed.", e);
        }
        return Optional.empty();
    }

    /** Insert or update a holding. */
    public boolean saveHolding(PortfolioHolding h) {
        try (PreparedStatement ps = getConn().prepareStatement(UPSERT)) {
            ps.setInt(1, h.getUserId());
            ps.setInt(2, h.getStockId());
            ps.setInt(3, h.getQuantity());
            ps.setDouble(4, h.getAvgBuyPrice());
            ps.setDouble(5, h.getTotalInvested());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "saveHolding failed.", e);
            return false;
        }
    }

    public boolean deleteHolding(int userId, int stockId) {
        try (PreparedStatement ps = getConn().prepareStatement(DELETE_HOLDING)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "deleteHolding failed.", e);
            return false;
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private PortfolioHolding mapRow(ResultSet rs) throws SQLException {
        PortfolioHolding h = new PortfolioHolding();
        h.setId(rs.getInt("id"));
        h.setUserId(rs.getInt("user_id"));
        h.setStockId(rs.getInt("stock_id"));
        h.setQuantity(rs.getInt("quantity"));
        h.setAvgBuyPrice(rs.getDouble("avg_buy_price"));
        h.setTotalInvested(rs.getDouble("total_invested"));
        try { h.setStockSymbol(rs.getString("symbol")); } catch (SQLException ignored) {}
        try { h.setCompanyName(rs.getString("company_name")); } catch (SQLException ignored) {}
        try { h.setCurrentPrice(rs.getDouble("current_price")); } catch (SQLException ignored) {}
        return h;
    }

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }
}
