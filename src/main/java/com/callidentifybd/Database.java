package com.callidentifybd;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {
    private static final String URL = "jdbc:sqlite:callidentifybd.db";

    public Database() throws SQLException {
        try (Connection con = connect();
             Statement st = con.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS contacts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    phone TEXT UNIQUE NOT NULL,
                    name TEXT NOT NULL
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS spam_reports (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    phone TEXT UNIQUE NOT NULL,
                    note TEXT
                )
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS search_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    phone TEXT NOT NULL,
                    result TEXT NOT NULL,
                    searched_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
            """);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public void saveContact(String phone, String name) throws SQLException {
        String sql = """
            INSERT INTO contacts(phone, name) VALUES(?, ?)
            ON CONFLICT(phone) DO UPDATE SET name = excluded.name
        """;
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, name);
            ps.executeUpdate();
        }
    }

    public String findContact(String phone) throws SQLException {
        String sql = "SELECT name FROM contacts WHERE phone = ?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("name") : null;
            }
        }
    }

    public void reportSpam(String phone, String note) throws SQLException {
        String sql = """
            INSERT INTO spam_reports(phone, note) VALUES(?, ?)
            ON CONFLICT(phone) DO UPDATE SET note = excluded.note
        """;
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, note);
            ps.executeUpdate();
        }
    }

    public boolean isSpam(String phone) throws SQLException {
        String sql = "SELECT 1 FROM spam_reports WHERE phone = ?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void saveHistory(String phone, String result) throws SQLException {
        String sql = "INSERT INTO search_history(phone, result) VALUES(?, ?)";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, result);
            ps.executeUpdate();
        }
    }

    public List<String[]> getHistory() throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT phone, result, searched_at FROM search_history ORDER BY id DESC LIMIT 100";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[] {
                    rs.getString("phone"),
                    rs.getString("result"),
                    rs.getString("searched_at")
                });
            }
        }
        return rows;
    }

    public List<String[]> getContacts() throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT phone, name FROM contacts ORDER BY name";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[] { rs.getString("phone"), rs.getString("name") });
            }
        }
        return rows;
    }
}
