package com.callidentifybd;
import javax.swing.*;
public class Main {
 public static void main(String[] args) {
  SwingUtilities.invokeLater(() -> { Database.init(); new MainFrame(); });
 }
}