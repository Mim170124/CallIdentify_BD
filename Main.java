package com.callidentifybd;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Database database = new Database();
                new MainFrame(database, new PhoneApiService()).setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null,
                        "Database could not be opened:\n" + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

class MainFrame extends JFrame {
    private final Database database;
    private final PhoneApiService api;
    private final JTextField phoneField = new JTextField(22);
    private final JTextArea resultArea = new JTextArea(10, 42);
    private final DefaultTableModel historyModel =
            new DefaultTableModel(new String[]{"Phone Number", "Result", "Date"}, 0);
    private final DefaultTableModel contactModel =
            new DefaultTableModel(new String[]{"Phone Number", "Contact Name"}, 0);

    MainFrame(Database database, PhoneApiService api) {
        this.database = database;
        this.api = api;

        setTitle("CallIdentify BD - Smart Caller ID");
        setSize(850, 600);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Number Search", createSearchPanel());
        tabs.addTab("Contacts", createContactsPanel());
        tabs.addTab("Search History", createHistoryPanel());
        add(tabs);

        refreshContacts();
        refreshHistory();
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("CallIdentify BD");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        JLabel subtitle = new JLabel("Smart Caller ID and Unknown Number Identification System");

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);
        top.add(subtitle, BorderLayout.SOUTH);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Phone number:"));
        searchRow.add(phoneField);

        JButton searchButton = new JButton("Search Number");
        JButton spamButton = new JButton("Report as Spam");
        JButton simulateButton = new JButton("Simulate Incoming Call");
        searchRow.add(searchButton);
        searchRow.add(spamButton);
        searchRow.add(simulateButton);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Caller Information"));

        searchButton.addActionListener(e -> searchNumber(false));
        simulateButton.addActionListener(e -> searchNumber(true));
        spamButton.addActionListener(e -> reportSpam());

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(searchRow, BorderLayout.NORTH);
        center.add(resultScroll, BorderLayout.CENTER);

        JLabel note = new JLabel(
                "Desktop demo: incoming-call detection is simulated. Enter international numbers with country code, e.g. +8801XXXXXXXXX.");
        note.setFont(new Font("Arial", Font.ITALIC, 11));

        panel.add(top, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createContactsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JTextField number = new JTextField(16);
        JTextField name = new JTextField(16);
        JButton save = new JButton("Save Contact");

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Phone:"));
        form.add(number);
        form.add(new JLabel("Name:"));
        form.add(name);
        form.add(save);

        JTable table = new JTable(contactModel);
        save.addActionListener(e -> {
            try {
                String clean = normalize(number.getText());
                String person = name.getText().trim();
                if (clean.isEmpty() || person.isEmpty()) {
                    showMessage("Enter both phone number and contact name.");
                    return;
                }
                database.saveContact(clean, person);
                number.setText("");
                name.setText("");
                refreshContacts();
                showMessage("Contact saved successfully.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JTable table = new JTable(historyModel);
        JButton refresh = new JButton("Refresh History");
        refresh.addActionListener(e -> refreshHistory());
        panel.add(refresh, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void searchNumber(boolean incomingDemo) {
        final String phone;
        try {
            phone = normalize(phoneField.getText());
            if (!isValidInput(phone)) {
                showMessage("Enter a valid phone number. Use country code, for example +8801XXXXXXXXX.");
                return;
            }
        } catch (Exception ex) {
            showError(ex);
            return;
        }

        resultArea.setText("Searching...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String name = database.findContact(phone);
                boolean spam = database.isSpam(phone);

                StringBuilder result = new StringBuilder();
                if (incomingDemo) {
                    result.append("INCOMING CALL DEMO\n");
                    result.append("------------------\n");
                }
                result.append("Phone: ").append(phone).append("\n");
                result.append("Caller name: ")
                        .append(name == null ? "Unknown (not in saved contacts)" : name)
                        .append("\n");
                result.append("Local spam report: ")
                        .append(spam ? "Potential spam (reported locally)" : "No local report")
                        .append("\n\n");

                String apiResult = api.lookup(phone);
                result.append("ONLINE LOOKUP\n-------------\n").append(apiResult);

                String historyResult = (name == null ? "Unknown caller" : name)
                        + (spam ? " | Potential spam" : " | No local spam report");
                database.saveHistory(phone, historyResult);
                return result.toString();
            }

            @Override
            protected void done() {
                try {
                    resultArea.setText(get());
                    refreshHistory();
                } catch (Exception ex) {
                    resultArea.setText("Search could not be completed.\n" + ex.getMessage());
                }
            }
        }.execute();
    }

    private void reportSpam() {
        try {
            String phone = normalize(phoneField.getText());
            if (!isValidInput(phone)) {
                showMessage("Enter a valid phone number first.");
                return;
            }
            String note = JOptionPane.showInputDialog(this,
                    "Why are you reporting this number? (Optional)");
            if (note == null) return;
            database.reportSpam(phone, note.trim());
            showMessage("Number added to your local potential-spam list.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private String normalize(String input) {
        if (input == null) return "";
        return input.trim().replaceAll("[\\s()\\-]", "");
    }

    private boolean isValidInput(String phone) {
        return phone.matches("\\+?[0-9]{7,15}");
    }

    private void refreshContacts() {
        try {
            contactModel.setRowCount(0);
            List<String[]> rows = database.getContacts();
            for (String[] row : rows) contactModel.addRow(row);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void refreshHistory() {
        try {
            historyModel.setRowCount(0);
            List<String[]> rows = database.getHistory();
            for (String[] row : rows) historyModel.addRow(row);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
