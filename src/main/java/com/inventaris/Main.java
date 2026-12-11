package com.inventaris;

import com.inventaris.config.Database;
import com.inventaris.view.DashboardFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        Database.initializeDatabase();

        SwingUtilities.invokeLater(() -> {
            DashboardFrame dashboard =
                    new DashboardFrame();

            dashboard.setLocationRelativeTo(null);
            dashboard.setVisible(true);
        });
    }
}
