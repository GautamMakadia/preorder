package com.example.preorder.utils;

import com.example.preorder.models.User;
import com.example.preorder.models.UserRole;

public class UserManager {
    private static UserManager instance;
    private User currentUser;

    private UserManager() {}

    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isCustomer() {
        return currentUser != null && currentUser.getRole() == UserRole.CUSTOMER;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == UserRole.ADMIN;
    }

    public void clearUser() {
        this.currentUser = null;
    }
}
