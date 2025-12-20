package pages;

import app.AppState;
import components.ResizeImage;
import components.RoundButton;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.Objects;

public class CommonFrame extends JFrame {
    public static final Cursor HAND_CURSOR = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);

    public CommonFrame() {
        setTitle("Room Finder");
        setSize(1200,800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);
        add(commonNavBar(), BorderLayout.NORTH);
    }

    private JComponent commonNavBar(){
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(new Color(0,102,179));
        nav.setPreferredSize(new Dimension(0, 80));

        ImageIcon pingIcon = new ImageIcon(Objects.requireNonNull(
                CommonFrame.class.getResource("/assets/Ping.png"),
                "assets/Ping.png"));
        Image scaledPing = ResizeImage.scaleImage(pingIcon.getImage(), 32, 32);
        RoundButton homeButton = new RoundButton("Back to Map", new ImageIcon(scaledPing),
                Color.WHITE, new Color(0, 102, 179), 26);
        homeButton.setHorizontalTextPosition(SwingConstants.RIGHT);
        homeButton.setForeground(new Color(0, 102, 179));
        homeButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        homeButton.setPreferredSize(new Dimension(220, 45));
        homeButton.addActionListener(e -> navigateHome());
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        leftPanel.setOpaque(false);
        leftPanel.add(homeButton);


        JLabel user = new JLabel(getCurrentUserLabel());
        user.setForeground(Color.WHITE);
        user.setFont(new Font("SansSerif", Font.PLAIN, 16));
        user.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        RoundButton logoutButton = new RoundButton("Log Out", null,
                Color.red, new Color(220, 53, 69), 24);
        logoutButton.setForeground(new Color(255, 255, 255));
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoutButton.setPreferredSize(new Dimension(170, 45));
        logoutButton.addActionListener(e -> logout());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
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
        ImageIcon icon = new ImageIcon(resource);
        return new ImageIcon(ResizeImage.scaleImage(icon.getImage(), 32, 32));
    }

}
