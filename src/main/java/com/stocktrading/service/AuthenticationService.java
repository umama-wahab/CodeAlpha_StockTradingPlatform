package com.stocktrading.service;

import com.stocktrading.database.UserDAO;
import com.stocktrading.model.User;
import at.favre.lib.crypto.bcrypt.BCrypt;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles user registration, login, and password security.
 * Uses BCrypt for secure password hashing.
 */
public class AuthenticationService {

    private static final Logger LOGGER = Logger.getLogger(AuthenticationService.class.getName());
    private static final int BCRYPT_COST = 12;

    private final UserDAO userDAO;
    private static User   currentUser;   // session holder

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    // ── Authentication ────────────────────────────────────────────────────────

    /**
     * Attempt login. Returns the User if credentials match, empty otherwise.
     */
    public Optional<User> login(String username, String plainPassword) {
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isBlank()) {
            return Optional.empty();
        }
        Optional<User> optUser = userDAO.findByUsername(username.trim());
        if (optUser.isEmpty()) {
            LOGGER.info("Login failed: unknown username '" + username + "'");
            return Optional.empty();
        }
        User user = optUser.get();
        if (!verifyPassword(plainPassword, user.getPasswordHash())) {
            LOGGER.info("Login failed: wrong password for '" + username + "'");
            return Optional.empty();
        }
        userDAO.updateLastLogin(user.getId());
        currentUser = user;
        LOGGER.info("User '" + username + "' logged in successfully.");
        return Optional.of(user);
    }

    /**
     * Register a new user account.
     *
     * @return created User, or empty on validation/persistence failure.
     */
    public Optional<User> register(String username, String email,
                                   String fullName, String plainPassword) {
        // ── Validate ──────────────────────────────────────────────────────────
        if (!validateRegistrationInput(username, email, fullName, plainPassword)) {
            return Optional.empty();
        }
        if (userDAO.usernameExists(username.trim())) {
            LOGGER.warning("Registration failed: username '" + username + "' already taken.");
            return Optional.empty();
        }
        if (userDAO.emailExists(email.trim())) {
            LOGGER.warning("Registration failed: email '" + email + "' already registered.");
            return Optional.empty();
        }
        // ── Create ────────────────────────────────────────────────────────────
        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setFullName(fullName.trim());
        user.setPasswordHash(hashPassword(plainPassword));
        user.setRole(User.Role.USER);
        user.setBalance(100_000.00);
        user.setActive(true);

        int id = userDAO.createUser(user);
        if (id == -1) {
            LOGGER.severe("Registration failed: could not persist user.");
            return Optional.empty();
        }
        user.setId(id);
        LOGGER.info("User '" + username + "' registered with id=" + id);
        return Optional.of(user);
    }

    public void logout() {
        LOGGER.info("User '" + (currentUser != null ? currentUser.getUsername() : "?") + "' logged out.");
        currentUser = null;
    }

    // ── Session ───────────────────────────────────────────────────────────────

    public static User getCurrentUser()  { return currentUser; }
    public static void setCurrentUser(User u) { currentUser = u; }
    public boolean isLoggedIn()          { return currentUser != null; }

    // ── Validation helpers ────────────────────────────────────────────────────

    public String getRegistrationError(String username, String email,
                                       String fullName, String password) {
        if (username == null || username.trim().length() < 3)
            return "Username must be at least 3 characters.";
        if (username.trim().length() > 50)
            return "Username must not exceed 50 characters.";
        if (!username.trim().matches("[a-zA-Z0-9_]+"))
            return "Username may only contain letters, digits, and underscores.";
        if (email == null || !email.trim().matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$"))
            return "Please enter a valid email address.";
        if (fullName == null || fullName.trim().length() < 2)
            return "Full name must be at least 2 characters.";
        if (password == null || password.length() < 6)
            return "Password must be at least 6 characters.";
        if (userDAO.usernameExists(username.trim()))
            return "Username '" + username.trim() + "' is already taken.";
        if (userDAO.emailExists(email.trim()))
            return "Email address is already registered.";
        return null;  // no error
    }

    // ── BCrypt helpers ────────────────────────────────────────────────────────

    public String hashPassword(String plainPassword) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
    }

    public boolean verifyPassword(String plain, String hash) {
        if (plain == null || hash == null) return false;
        try {
            BCrypt.Result result = BCrypt.verifyer().verify(plain.toCharArray(), hash);
            return result.verified;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Password verification error.", e);
            return false;
        }
    }

    private boolean validateRegistrationInput(String u, String e, String n, String p) {
        return u != null && !u.isBlank()
                && e != null && !e.isBlank()
                && n != null && !n.isBlank()
                && p != null && !p.isBlank();
    }
}
