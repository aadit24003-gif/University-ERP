package com.universityerp;
// Custom implementation for my ERP project (Parth)


import com.formdev.flatlaf.FlatLightLaf; 
import com.universityerp.ui.LoginFrame;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // 1. Setup the Theme
        try {
            
            UIManager.setLookAndFeel(new FlatLightLaf());
            
            // Make buttons rounded and text clearer
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("ScrollBar.width", 12);
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf");
        }

        // 2. Launch the App
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}