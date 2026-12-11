
package com.callidentifybd;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String URL = "jdbc:sqlite:callidentify.db";

    // Database connection
    private static Connection open() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Initialize database
    public static void init() {

        try (Connection c = open();
             Statement s = c.createStatement()) {

            // User table
            s.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "password TEXT)"
            );

            // Personal contacts table
            s.execute(
                "CREATE TABLE IF NOT EXISTS contacts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "phone TEXT UNIQUE, " +
                "category TEXT DEFAULT 'Normal Caller')"
            );

            // Search history table
            s.execute(
                "CREATE TABLE IF NOT EXISTS history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "phone TEXT, " +
                "result TEXT, " +
                "details TEXT, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP)"
            );

            // Caller directory table
            s.execute(
                "CREATE TABLE IF NOT EXISTS caller_directory (" +
                "phone TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL)"
            );

            // Remove directory numbers from personal contacts
            String[] directoryNumbers = {
                "+8801610641448",
                "+8801891945609",
                "+8801797778421",
                "+8801978427556",
                "+8801721619595",
                "+8801677201404",
                "+8801706439683",
                "+8801601682480",
                "+8801741743854",
                "+8801885059350",
                "+8801705672738",
                "+8801903987710",
                "+8801600592285",
                "+8801614571416",
                "+8801306748157",
                "+8801708530918",
                "+8801859172800",
                "+8801610625327",
                "+8801776226670",
                "+8801310319141",
                "+8801947998739"
            };

            try (PreparedStatement p = c.prepareStatement(
                    "DELETE FROM contacts WHERE phone=?")) {

                for (String number : directoryNumbers) {
                    p.setString(1, number);
                    p.addBatch();
                }

                p.executeBatch();
            }

        } catch (Exception e) {
            System.out.println("Database initialization failed!");
            e.printStackTrace();
            return;
        }

        seedCallerDirectory();
    }

    // Normalize phone number
    public static String normalize(String phone) {

        if (phone == null) {
            return "";
        }

        String n = phone.trim().replaceAll("[\\s()\\-]", "");

        if (n.startsWith("00880")) {
            n = "+" + n.substring(2);
        }

        if (n.startsWith("880") && !n.startsWith("+")) {
            n = "+" + n;
        }

        if (n.startsWith("01") && n.length() == 11) {
            n = "+88" + n;
        }

        return n;
    }

    // Register user
    public static boolean register(String u, String p) {

        String sql =
            "INSERT INTO users(username,password) VALUES(?,?)";

        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {

            s.setString(1, u.trim());
            s.setString(2, p);
            s.executeUpdate();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Login user
    public static boolean login(String u, String p) {

        String sql =
            "SELECT id FROM users WHERE username=? AND password=?";

        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {

            s.setString(1, u.trim());
            s.setString(2, p);

            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Save personal contact
    public static boolean saveContact(
            String name, String phone, String category) {

        if (name == null || phone == null ||
            name.isBlank() || phone.isBlank()) {

            System.out.println("Name or phone is empty.");
            return false;
        }

        String normalizedPhone = normalize(phone);

        String sql =
            "INSERT INTO contacts(name,phone,category) VALUES(?,?,?)";

        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {

            s.setString(1, name.trim());
            s.setString(2, normalizedPhone);
            s.setString(3, category);

            s.executeUpdate();

            System.out.println("DEBUG - Name: " + name);
System.out.println("DEBUG - Phone: " + phone);
System.out.println("DEBUG - Normalized Phone: " + normalizedPhone);
            return true;

        } catch (Exception e) {
            System.out.println("Contact save failed!");
            e.printStackTrace();
            return false;
        }
    }

    // Update personal contact
    public static void updateContact(
            int id, String name, String phone, String category) {

        String sql =
            "UPDATE contacts SET name=?,phone=?,category=? WHERE id=?";

        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {

            s.setString(1, name.trim());
            s.setString(2, normalize(phone));
            s.setString(3, category);
            s.setInt(4, id);

            s.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Delete personal contact
    public static void deleteContact(int id) {

        String sql = "DELETE FROM contacts WHERE id=?";

        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {

            s.setInt(1, id);
            s.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Find saved contact or caller directory number
    public static String[] find(String phone) {

        String normalizedPhone = normalize(phone);

        System.out.println("Searching number: " + normalizedPhone);

        try (Connection c = open()) {

            // Search personal contacts first
            String sql1 =
                "SELECT name,category FROM contacts WHERE phone=?";

            try (PreparedStatement s = c.prepareStatement(sql1)) {

                s.setString(1, normalizedPhone);

                try (ResultSet r = s.executeQuery()) {

                    if (r.next()) {
                        System.out.println("Personal contact found.");

                        return new String[] {
                            r.getString("name"),
                            r.getString("category")
                        };
                    }
                }
            }

            // Search caller directory
            String sql2 =
                "SELECT name FROM caller_directory WHERE phone=?";

            try (PreparedStatement s = c.prepareStatement(sql2)) {

                s.setString(1, normalizedPhone);

                try (ResultSet r = s.executeQuery()) {

                    if (r.next()) {
                        System.out.println("Caller directory match found.");

                        return new String[] {
                            r.getString("name"),
                            "Normal Caller"
                        };
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Number search failed!");
            e.printStackTrace();
        }

        System.out.println("Contact not found in database.");
        return null;
    }

    // Get only personal saved contacts
    public static List<String[]> contacts() {

        List<String[]> list = new ArrayList<>();

        String sql =
            "SELECT id,name,phone,category " +
            "FROM contacts ORDER BY id DESC";

        try (Connection c = open();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {

                list.add(new String[] {
                    r.getString("id"),
                    r.getString("name"),
                    r.getString("phone"),
                    r.getString("category")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Add search history
    public static void addHistory(
            String phone, String result, String details) {

        String sql =
            "INSERT INTO history(phone,result,details) VALUES(?,?,?)";

        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {

            s.setString(1, normalize(phone));
            s.setString(2, result);
            s.setString(3, details);

            s.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get search history
    public static List<String[]> history() {

        List<String[]> list = new ArrayList<>();

        String sql =
            "SELECT phone,result,details,created_at " +
            "FROM history ORDER BY id DESC";

        try (Connection c = open();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {

                list.add(new String[] {
                    r.getString("phone"),
                    r.getString("result"),
                    r.getString("details"),
                    r.getString("created_at")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Clear search history
    public static void clearHistory() {

        try (Connection c = open();
             Statement s = c.createStatement()) {

            s.executeUpdate("DELETE FROM history");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Insert caller directory numbers
    private static void seedCallerDirectory() {

        String[][] data = {

            {"Maisha", "+8801610641448"},
            {"faiyaj", "+8801891945609"},
            {"Faiyaz", "+8801797778421"},
            {"Hasan", "+8801978427556"},
            {"Itkan Hanif", "+8801721619595"},
            {"Lahib", "+8801677201404"},
            {"Mahmud", "+8801706439683"},
            {"Numan", "+8801601682480"},
            {"Ohi", "+8801741743854"},
            {"RASHIDUR RAH...", "+8801885059350"},
            {"Ronnie", "+8801705672738"},
            {"Sadik", "+8801903987710"},
            {"Shahriar", "+8801600592285"},
            {"Sumita", "+8801614571416"},
            {"Syeba", "+8801306748157"},
            {"Tahiya Sultana", "+8801708530918"},
            {"Md.Abid Ullah Muhib", "+8801859172800"},
            {"Esrat jahan", "+8801610625327"},
            {"Tarmin Akther", "+8801776226670"},
            {"Mayesha", "+8801310319141"},
            {"Masuma", "+8801947998739"},
        };

        String sql =
            "INSERT OR IGNORE INTO caller_directory(phone,name) VALUES(?,?)";

        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {

            for (String[] row : data) {

                s.setString(1, normalize(row[1]));
                s.setString(2, row[0]);

                s.addBatch();
            }

            s.executeBatch();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
