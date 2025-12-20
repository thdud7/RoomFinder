package pages;

import components.ResizeImage;
import components.RoundButton;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LandingFrame extends JFrame {
    private JDialog loginDialog;

    public LandingFrame() {
        setTitle("RoomFinder");
        setSize(960, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel();
        content.setBackground(new Color(0, 102, 179));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Box.createVerticalGlue());

        JLabel logoLabel = new JLabel(createLogoIcon(260));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("RoomFinder");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 48));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundButton loginButton = new RoundButton("Log In", null, Color.WHITE, new Color(0xFFFFFF), 30);
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        loginButton.setForeground(new Color(0x0066B3));
        loginButton.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        loginButton.addActionListener(e -> showLoginDialog());

        content.add(logoLabel);
        content.add(title);
        content.add(Box.createVerticalStrut(40));
        content.add(loginButton);
        content.add(Box.createVerticalGlue());
        add(content);

        setVisible(true);
    }

    private void showLoginDialog() {
        if (loginDialog != null && loginDialog.isShowing()) {
            loginDialog.toFront();
            return;
        }
        LoginPanel panel = new LoginPanel(user -> {
            loginDialog.dispose();
            handleLoginSuccess(user);
        });
        loginDialog = new JDialog();
        loginDialog.setContentPane(panel);
        loginDialog.pack();
        loginDialog.setLocationRelativeTo(this);
        loginDialog.setVisible(true);
    }

    private void handleLoginSuccess(User user) {
        dispose();
        SwingUtilities.invokeLater(HomeFrame::new);
    }

    private ImageIcon createLogoIcon(int size) {
        ImageIcon icon = new ImageIcon(LandingFrame.class.getResource("/assets/homeIcon.png"));
        return new ImageIcon(ResizeImage.scaleImage(icon.getImage(), size, size));
    }
}
