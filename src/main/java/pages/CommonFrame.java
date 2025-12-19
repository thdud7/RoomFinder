package pages;

import app.AppState;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.Objects;

public class CommonFrame extends JFrame {
    private static final ImageIcon PING_ICON = loadPingIcon();

    public CommonFrame() {
        setTitle("Room Finder");
        setSize(1200,800);
        //setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(commonNavBar(), BorderLayout.NORTH);
    }

    private JComponent commonNavBar(){
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(new Color(0,102,179));
        nav.setPreferredSize(new Dimension(0, 80));

        JButton homeButton = new JButton("Back to Map", PING_ICON);
        homeButton.setHorizontalTextPosition(SwingConstants.RIGHT);
        homeButton.setFocusPainted(false);
        homeButton.setBackground(Color.WHITE);
        homeButton.setForeground(new Color(0, 102, 179));
        homeButton.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        homeButton.setOpaque(true);
        homeButton.addActionListener(e -> navigateHome());
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        leftPanel.setOpaque(false);
        leftPanel.add(homeButton);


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
        nav.add(rightPanel, BorderLayout.EAST);

        return nav;
    }

    protected void navigateHome() {
        dispose();
        SwingUtilities.invokeLater(HomeFrame::new);
    }

    protected String getCurrentUserLabel() {
        return AppState.currentUser()
                .map(user -> user.getNickname() + " (" + user.getId() + ")")
                .orElse("Guest");
    }

    protected User getCurrentUser() {
        return AppState.currentUser().orElse(null);
    }

    protected void logout() {
        AppState.signOut();
        SwingUtilities.invokeLater(() -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JFrame) {
                    window.dispose();
                }
            }
            new LandingFrame();
        });
    }

    private static ImageIcon loadPingIcon() {
        URL resource = Objects.requireNonNull(
                CommonFrame.class.getResource("/assets/Ping.png"),
                "assets/Ping.png");
        return new ImageIcon(resource);
    }
}
