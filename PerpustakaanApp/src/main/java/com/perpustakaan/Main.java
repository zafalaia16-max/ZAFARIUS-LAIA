package com.perpustakaan;

import com.formdev.flatlaf.FlatLightLaf;
import com.perpustakaan.database.DatabaseManager;
import com.perpustakaan.view.LoginFrame;
import javax.swing.*;

/**
 * Main entry point untuk Aplikasi Perpustakaan
 * @author Zafarius Laia
 */
public class Main {
    public static void main(String[] args) {
        // Set FlatLaf Look and Feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf");
        }

        // Initialize database
        DatabaseManager.getInstance().initializeDatabase();

        // Launch login frame
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
