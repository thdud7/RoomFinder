package pages;

import context.SessionContext;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        SessionContext.clear();
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        setTitle("RoomMap Login");
        setSize(420, 260);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        LoginPanel loginPanel = new LoginPanel(user -> {
            dispose();
            SwingUtilities.invokeLater(HomeFrame::new);
        });
        setContentPane(loginPanel);
        loginPanel.resetFields();
    }
}
