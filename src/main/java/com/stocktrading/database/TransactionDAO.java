package com.stocktrading.database;

import com.stocktrading.model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for Transaction persistence.
 */
public class TransactionDAO {

    private static final Logger LOGGER = Logger.getLogger(TransactionDAO.class.getName());

    private static final String INSERT =
            "INSERT INTO transactions (user_id, stock_id, type, quantity, price, " +
            "total_amount, profit_loss, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_USER =
            "SELECT t.*, s.symbol, s.company_name FROM transactions t " +
            "JOIN stocks s ON t.stock_id = s.id " +
            "WHERE t.user_id = ? ORDER BY t.transaction_at DESC";
    private static final String SELECT_ALL =
            "SELECT t.*, s.symbol, s.company_name FROM transactions t " +
            "JOIN stocks s ON t.stock_id = s.id ORDER BY t.transaction_at DESC LIMIT ?";
    private static final String SELECT_BY_USER_STOCK =
            "SELECT * FROM transactions WHERE user_id = ? AND stock_id = ? " +
            "AND type = 'BUY' ORDER BY transaction_at ASC";

    public int save(Transaction tx) {
        try (PreparedStatement ps = getConn().prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tx.getUserId());
            ps.setInt(2, tx.getStockId());
            ps.setString(3, tx.getType().name());
            ps.setInt(4, tx.getQuantity());
            ps.setDouble(5, tx.getPrice());
            ps.setDouble(6, tx.getTotalAmount());
            ps.setDouble(7, tx.getProfitLoss());
            ps.setString(8, tx.getNotes());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "save transaction failed.", e);
        }
        return -1;
    }

    public List<Transaction> findByUser(int userId) {
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findByUser failed.", e);
        }
        return list;
    }

    public List<Transaction> findAll(int limit) {
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_ALL)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findAll failed.", e);
        }
        return list;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        t.setStockId(rs.getInt("stock_id"));
        t.setType(Transaction.Type.valueOf(rs.getString("type")));
        t.setQuantity(rs.getInt("quantity"));
        t.setPrice(rs.getDouble("price"));
        t.setTotalAmount(rs.getDouble("total_amount"));
        t.setProfitLoss(rs.getDouble("profit_loss"));
        Timestamp ts = rs.getTimestamp("transaction_at");
        if (ts != null) t.setTransactionAt(ts.toLocalDateTime());
        t.setNotes(rs.getString("notes"));
        // Joined columns from stocks
        try { t.setStockSymbol(rs.getString("symbol")); } catch (SQLException ignored) {}
        try { t.setCompanyName(rs.getString("company_name")); } catch (SQLException ignored) {}
        return t;
    }

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }
}
