package com.example.preorder.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.preorder.models.User;
import com.example.preorder.models.UserRole;

public class SessionManager {
    private static final String PREF_NAME = "PreorderSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_PHONE = "userPhone";
    private static final String KEY_USER_ROLE = "userRole";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        if (user.getPhone() != null) {
            editor.putLong(KEY_USER_PHONE, user.getPhone());
        }
        editor.putString(KEY_USER_ROLE, user.getRole().getValue());
        editor.commit();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public User getLoggedInUser() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        user.setId(pref.getLong(KEY_USER_ID, 0));
        user.setName(pref.getString(KEY_USER_NAME, ""));
        user.setEmail(pref.getString(KEY_USER_EMAIL, ""));
        
        long phone = pref.getLong(KEY_USER_PHONE, 0);
        if (phone != 0) {
            user.setPhone(phone);
        }
        
        String roleString = pref.getString(KEY_USER_ROLE, "CUSTOMER");
        user.setRole(UserRole.fromString(roleString));
        
        return user;
    }

    public void logout() {
        editor.clear();
        editor.commit();
    }

    public UserRole getUserRole() {
        String roleString = pref.getString(KEY_USER_ROLE, "CUSTOMER");
        return UserRole.fromString(roleString);
    }
    
    public Long getUserId() {
        if (!isLoggedIn()) {
            return null;
        }
        return pref.getLong(KEY_USER_ID, 0);
    }
}
