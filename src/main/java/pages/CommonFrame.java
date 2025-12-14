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

        JLabel title = new JLabel("🏠  어디에 살지?");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 0));

        JButton homeButton = new JButton("메인 지도");
        homeButton.setFocusPainted(false);
        homeButton.setBackground(Color.WHITE);
        homeButton.setForeground(new Color(0, 102, 179));
        homeButton.addActionListener(e -> navigateHome());
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        centerPanel.setOpaque(false);
        centerPanel.add(homeButton);

        JLabel user = new JLabel(getCurrentUserLabel());
        user.setForeground(Color.WHITE);
        user.setFont(new Font("SansSerif", Font.PLAIN, 16));
        user.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 20));

        nav.add(title, BorderLayout.WEST);
        nav.add(centerPanel, BorderLayout.CENTER);
        nav.add(user, BorderLayout.EAST);

        return nav;
    }

    protected void navigateHome() {
        dispose();
        SwingUtilities.invokeLater(HomeFrame::new);
    }

    protected String getCurrentUserLabel() {
        return SessionContext.getCurrentUser()
                .map(user -> user.getNickname() + " (" + user.getId() + ") 님")
                .orElse("Guest");
    }

    protected User getCurrentUser() {
        return SessionContext.getCurrentUser().orElse(null);
    }
}
