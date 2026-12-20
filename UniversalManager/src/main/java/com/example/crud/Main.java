package com.example.crud;

import com.example.crud.controller.EntityController;
import com.example.crud.dao.EntityDAOImpl;
import com.example.crud.database.DatabaseConnection;
import com.example.crud.service.EntityService;
import com.example.crud.view.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection.initializeDatabase();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Используем стандартное оформление Swing, если системное недоступно.
            }

            EntityService service = new EntityService(new EntityDAOImpl());
            EntityController controller = new EntityController(service);
            new MainFrame(controller).setVisible(true);
        });
    }
}
