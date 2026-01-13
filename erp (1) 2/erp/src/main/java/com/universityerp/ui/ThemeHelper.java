package com.universityerp.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class ThemeHelper {
    public static void toggleTheme(JFrame frame) {
        try {
            if (FlatLaf.isLafDark()) {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } else {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            }
            FlatLaf.updateUI(); // Apply changes
            SwingUtilities.updateComponentTreeUI(frame); // Refresh window
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static JButton createThemeButton(JFrame frame) {
        JButton btn = new JButton("🌗 Theme");
        btn.setFocusPainted(false);
        btn.addActionListener(e -> toggleTheme(frame));
        return btn;
    }
}