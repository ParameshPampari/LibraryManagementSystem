package com.library.service;

import com.library.dao.AdminDao;

import java.sql.SQLException;

public class AuthService {
    private final AdminDao adminDao = new AdminDao();

    public boolean login(String username, String password) {
        try {
            return adminDao.login(username, password);
        } catch (SQLException e) {
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }
}
