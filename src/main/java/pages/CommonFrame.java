package pages;

import app.AppState;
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
        Image scaledPing = pingIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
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
        Image image = icon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }

    private static class RoundButton extends JButton {
        private final Color fill;
        private final Color stroke;
        private final int radius;

        RoundButton(String text, Icon icon, Color fill, Color stroke, int radius) {
            super(text, icon);
            this.fill = fill;
            this.stroke = stroke;
            this.radius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(HAND_CURSOR);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(stroke);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
