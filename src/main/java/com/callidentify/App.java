
package com.callidentify;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class App {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Create the main window
            JFrame frame = new JFrame("CallIdentify BD");

            // Set window size
            frame.setSize(500, 400);
            // Set background color
           frame.getContentPane().setBackground(
            new java.awt.Color(220, 238, 255)
             );

            // Close application when window is closed
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Add a welcome message
            JLabel label = new JLabel("Welcome to CallIdentify BD!");
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setForeground(new java.awt.Color(0, 128, 0));
            label.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 28));

            frame.add(label);

            // Show the window
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

