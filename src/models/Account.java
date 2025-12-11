
package models;

import java.time.LocalDateTime;

public class Account {
    private String accountId;
    private String username;
    private String password;
    private String userId; // Links to User entity
    private AccountRole role;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public enum AccountRole {
        LIBRARIAN, MEMBER
    }

    public Account(String accountId, String username, String password, String userId, AccountRole role) {
        this.accountId = accountId;
        this.username = username;
        this.password = password;
        this.userId = userId;
        this.role = role;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getAccountId() { return accountId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getUserId() { return userId; }
    public AccountRole getRole() { return role; }
    public boolean isActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastLogin() { return lastLogin; }

    public void setPassword(String password) { this.password = password; }
    public void setActive(boolean active) { isActive = active; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    public void setRole(AccountRole role) { this.role = role; }
}