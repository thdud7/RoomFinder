package pages;

import context.SessionContext;
import model.User;

import javax.swing.*;
import java.awt.*;

public class CommonFrame extends JFrame {
    public CommonFrame() {
        setTitle("Where to live?");
        setSize(1200,800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(commonNavBar(), BorderLayout.NORTH);
    }

    private JComponent commonNavBar(){
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(new Color(0,102,179));
        nav.setPreferredSize(new Dimension(0, 80));

        JButton homeButton = new JButton("Back to Map");
        homeButton.setFocusPainted(false);
        homeButton.setBackground(Color.WHITE);
        homeButton.setForeground(new Color(0, 102, 179));
        homeButton.addActionListener(e -> navigateHome());
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        leftPanel.setOpaque(false);
        leftPanel.add(homeButton);

        JLabel title = new JLabel("🏠  Where should we live?");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        centerPanel.setOpaque(false);
        centerPanel.add(title);

        JLabel user = new JLabel(getCurrentUserLabel());
        user.setForeground(Color.WHITE);
        user.setFont(new Font("SansSerif", Font.PLAIN, 16));
        user.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton logoutButton = new JButton("Log Out");
        logoutButton.setFocusPainted(false);
        logoutButton.setBackground(new Color(220, 53, 69));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setOpaque(true);
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> logout());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 20));
        rightPanel.setOpaque(false);
        rightPanel.add(user);
        rightPanel.add(logoutButton);

        nav.add(leftPanel, BorderLayout.WEST);
        nav.add(centerPanel, BorderLayout.CENTER);
        nav.add(rightPanel, BorderLayout.EAST);

        return nav;
    }

    protected void navigateHome() {
        dispose();
        SwingUtilities.invokeLater(HomeFrame::new);
    }

    protected String getCurrentUserLabel() {
        return SessionContext.getCurrentUser()
                .map(user -> user.getNickname() + " (" + user.getId() + ")")
                .orElse("Guest");
    }

    protected User getCurrentUser() {
        return SessionContext.getCurrentUser().orElse(null);
    }

    protected void logout() {
        SessionContext.clear();
        SwingUtilities.invokeLater(() -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JFrame) {
                    window.dispose();
                }
            }
            new LandingFrame();
        });
    }
}
