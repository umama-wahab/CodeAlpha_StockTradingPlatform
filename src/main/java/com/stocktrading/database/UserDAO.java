package com.stocktrading.database;

import com.stocktrading.model.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object for User persistence.
 */
public class UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());

    // ── Queries ──────────────────────────────────────────────────────────────
    private static final String INSERT_USER =
            "INSERT INTO users (username, email, password, full_name, role, balance) " +
            "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_USERNAME =
            "SELECT * FROM users WHERE username = ? AND is_active = 1";
    private static final String SELECT_BY_ID =
            "SELECT * FROM users WHERE id = ? AND is_active = 1";
    private static final String SELECT_ALL =
            "SELECT * FROM users WHERE is_active = 1 ORDER BY created_at DESC";
    private static final String UPDATE_BALANCE =
            "UPDATE users SET balance = ? WHERE id = ?";
    private static final String UPDATE_LAST_LOGIN =
            "UPDATE users SET last_login = NOW() WHERE id = ?";
    private static final String UPDATE_USER =
            "UPDATE users SET email = ?, full_name = ?, balance = ? WHERE id = ?";
    private static final String DEACTIVATE_USER =
            "UPDATE users SET is_active = 0 WHERE id = ?";
    private static final String EXISTS_USERNAME =
            "SELECT COUNT(*) FROM users WHERE username = ?";
    private static final String EXISTS_EMAIL =
            "SELECT COUNT(*) FROM users WHERE email = ?";

    // ── CRUD ─────────────────────────────────────────────────────────────────

    /** Persist a new user and return its generated id, or -1 on failure. */
    public int createUser(User user) {
        try (PreparedStatement ps = getConn().prepareStatement(
                INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getRole().name());
            ps.setDouble(6, user.getBalance());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "createUser failed.", e);
        }
        return -1;
    }

    public Optional<User> findByUsername(String username) {
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findByUsername failed.", e);
        }
        return Optional.empty();
    }

    public Optional<User> findById(int id) {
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

    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findAll failed.", e);
        }
        return list;
    }

    public boolean updateBalance(int userId, double newBalance) {
        try (PreparedStatement ps = getConn().prepareStatement(UPDATE_BALANCE)) {
            ps.setDouble(1, newBalance);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updateBalance failed.", e);
            return false;
        }
    }

    public boolean updateLastLogin(int userId) {
        try (PreparedStatement ps = getConn().prepareStatement(UPDATE_LAST_LOGIN)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "updateLastLogin failed.", e);
            return false;
        }
    }

    public boolean usernameExists(String username) {
        return countCheck(EXISTS_USERNAME, username);
    }

    public boolean emailExists(String email) {
        return countCheck(EXISTS_EMAIL, email);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private boolean countCheck(String sql, String value) {
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "countCheck failed.", e);
            return false;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password"));
        u.setFullName(rs.getString("full_name"));
        u.setRole(User.Role.valueOf(rs.getString("role")));
        u.setBalance(rs.getDouble("balance"));
        u.setActive(rs.getBoolean("is_active"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) u.setCreatedAt(created.toLocalDateTime());
        Timestamp last = rs.getTimestamp("last_login");
        if (last != null) u.setLastLogin(last.toLocalDateTime());
        return u;
    }

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }
}
