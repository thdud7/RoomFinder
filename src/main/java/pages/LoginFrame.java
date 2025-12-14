package pages;

import context.AppContext;
import context.SessionContext;
import model.User;
import service.UserService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final UserService userService = AppContext.userService();

    private final JTextField userIdField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel statusLabel = new JLabel(" ");

    public LoginFrame() {
        SessionContext.clear();
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        setTitle("RoomMap 로그인");
        setSize(420, 260);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("RoomMap 계정으로 로그인하세요", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        content.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Dimension fieldSize = new Dimension(220, 32);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 16);
        userIdField.setPreferredSize(fieldSize);
        userIdField.setFont(fieldFont);
        passwordField.setPreferredSize(fieldSize);
        passwordField.setFont(fieldFont);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("아이디"), gbc);
        gbc.gridx = 1;
        formPanel.add(userIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("비밀번호"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        content.add(formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        JButton loginButton = new JButton("로그인");
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        userIdField.addActionListener(e -> attemptLogin());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(loginButton);

        statusLabel.setForeground(Color.RED.darker());
        statusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel guideLabel = new JLabel("예시 계정 1: 8347 / pass8347    예시 계정 2: 1290 / catlover");
        guideLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        bottomPanel.add(guideLabel);
        bottomPanel.add(Box.createVerticalStrut(8));
        bottomPanel.add(buttonPanel);
        bottomPanel.add(statusLabel);

        content.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void attemptLogin() {
        String userId = userIdField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (userId.isBlank() || password.isBlank()) {
            showError("아이디와 비밀번호를 모두 입력하세요.");
            return;
        }

        userService.authenticate(userId, password)
                .ifPresentOrElse(this::onLoginSuccess, () -> showError("아이디 또는 비밀번호가 올바르지 않습니다."));
    }

    private void onLoginSuccess(User user) {
        SessionContext.setCurrentUser(user);
        dispose();
        SwingUtilities.invokeLater(HomeFrame::new);
    }

    private void showError(String message) {
        statusLabel.setText(message);
    }
}
