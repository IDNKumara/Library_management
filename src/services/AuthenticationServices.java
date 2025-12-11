// Location: src/services/AuthenticationService.java

package services;

import models.Account;
import models.Account.AccountRole;
import models.User;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class AuthenticationServices {
    private Map<String, Account> accounts;
    private Account currentAccount;
    private LibraryService libraryService;
    private int accountCounter;

    public AuthenticationServices(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.accounts = new HashMap<>();
        this.accountCounter = 1;
        initializeDefaultAccounts();
    }

    private void initializeDefaultAccounts() {
        // Create default librarian account
        Account librarianAccount = new Account(
                "ACC001",
                "admin",
                "admin123",
                null,
                AccountRole.LIBRARIAN
        );
        accounts.put("admin", librarianAccount);
        accountCounter++;

        // Create member accounts for existing users
        for (User user : libraryService.getAllUsers()) {
            String username = user.getName().toLowerCase().replace(" ", "");
            Account memberAccount = new Account(
                    "ACC" + String.format("%03d", accountCounter++),
                    username,
                    "password123",
                    user.getUserId(),
                    AccountRole.MEMBER
            );
            accounts.put(username, memberAccount);
        }
    }

    public boolean register(String username, String password, String confirmPassword,
                            String name, String email, String contactNumber,
                            User.MembershipType membershipType) {

        // Validation
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        if (password == null || password.length() < 6) {
            return false;
        }

        if (!password.equals(confirmPassword)) {
            return false;
        }

        if (accounts.containsKey(username.toLowerCase())) {
            return false;
        }

        // Create user in library system
        String userId = libraryService.addUser(name, email, contactNumber, membershipType);

        // Create account
        String accountId = "ACC" + String.format("%03d", accountCounter++);
        Account account = new Account(
                accountId,
                username.toLowerCase(),
                password,
                userId,
                AccountRole.MEMBER
        );

        accounts.put(username.toLowerCase(), account);
        return true;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        Account account = accounts.get(username.toLowerCase());

        if (account == null) {
            return false;
        }

        if (!account.isActive()) {
            return false;
        }

        if (!account.getPassword().equals(password)) {
            return false;
        }

        account.setLastLogin(LocalDateTime.now());
        currentAccount = account;
        return true;
    }

    public void logout() {
        currentAccount = null;
    }

    public boolean isLoggedIn() {
        return currentAccount != null;
    }

    public Account getCurrentAccount() {
        return currentAccount;
    }

    public User getCurrentUser() {
        if (currentAccount == null || currentAccount.getUserId() == null) {
            return null;
        }
        return libraryService.getUser(currentAccount.getUserId());
    }

    public boolean isLibrarian() {
        return currentAccount != null && currentAccount.getRole() == AccountRole.LIBRARIAN;
    }

    public boolean isMember() {
        return currentAccount != null && currentAccount.getRole() == AccountRole.MEMBER;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentAccount == null) {
            return false;
        }

        if (!currentAccount.getPassword().equals(oldPassword)) {
            return false;
        }

        if (newPassword == null || newPassword.length() < 6) {
            return false;
        }

        currentAccount.setPassword(newPassword);
        return true;
    }

    public Map<String, Account> getAllAccounts() {
        return new HashMap<>(accounts);
    }

    public boolean deleteAccount(String username) {
        if (username == null || !accounts.containsKey(username.toLowerCase())) {
            return false;
        }

        Account account = accounts.get(username.toLowerCase());

        // Cannot delete if it's the current logged-in account
        if (currentAccount != null && currentAccount.getAccountId().equals(account.getAccountId())) {
            return false;
        }

        accounts.remove(username.toLowerCase());
        return true;
    }

    public Account getAccountByUserId(String userId) {
        for (Account account : accounts.values()) {
            if (userId.equals(account.getUserId())) {
                return account;
            }
        }
        return null;
    }
}