package com.stocktrading.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.*;

/**
 * Data Access Object for the watchlist table.
 */
public class WatchlistDAO {

    private static final Logger LOGGER = Logger.getLogger(WatchlistDAO.class.getName());

    public boolean add(int userId, int stockId) {
        String sql = "INSERT IGNORE INTO watchlist (user_id, stock_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "watchlist add failed", e);
            return false;
        }
    }

    public boolean remove(int userId, int stockId) {
        String sql = "DELETE FROM watchlist WHERE user_id = ? AND stock_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "watchlist remove failed", e);
            return false;
        }
    }

    public List<Integer> getStockIds(int userId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT stock_id FROM watchlist WHERE user_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) ids.add(rs.getInt("stock_id"));
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "watchlist getStockIds failed", e);
        }
        return ids;
    }

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }
}
