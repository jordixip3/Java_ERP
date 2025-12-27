package com.antigravity.erp;

import com.formdev.flatlaf.FlatDarkLaf;
import com.antigravity.erp.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class Main {
    public static void main(String[] args) {
        // Install FlatLaf
        FlatDarkLaf.setup();

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
