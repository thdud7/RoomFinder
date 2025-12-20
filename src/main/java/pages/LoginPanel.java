package pages;

import app.AppState;
import model.User;
import service.UserService;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {
    private final UserService userService = AppState.users();
    private final JTextField userIdField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel statusLabel = new JLabel(" ");
    private final Consumer<User> onSuccess;

    public LoginPanel(Consumer<User> onSuccess) {
        this.onSuccess = onSuccess;
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Login", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());

        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.insets = new Insets(8, 8, 8, 8);
        labelConstraints.anchor = GridBagConstraints.EAST;
        labelConstraints.fill = GridBagConstraints.NONE;
        labelConstraints.weightx = 0;

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.insets = new Insets(8, 8, 8, 8);
        fieldConstraints.anchor = GridBagConstraints.WEST;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.ipady = 10;

        Font fieldFont = new Font("SansSerif", Font.PLAIN, 16);
        userIdField.setFont(fieldFont);
        userIdField.setForeground(Color.BLACK);
        userIdField.setBackground(Color.WHITE);
        userIdField.setCaretColor(Color.BLACK);

        passwordField.setFont(fieldFont);
        passwordField.setForeground(Color.BLACK);
        passwordField.setBackground(Color.WHITE);
        passwordField.setCaretColor(Color.BLACK);

        userIdField.setColumns(20);
        passwordField.setColumns(20);

        labelConstraints.gridx = 0;
        labelConstraints.gridy = 0;
        formPanel.add(new JLabel("ID"), labelConstraints);
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = 0;
        formPanel.add(userIdField, fieldConstraints);

        labelConstraints.gridx = 0;
        labelConstraints.gridy = 1;
        formPanel.add(new JLabel("PWD"), labelConstraints);
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = 1;
        formPanel.add(passwordField, fieldConstraints);

        add(formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        JButton loginButton = new JButton("Log In");
        loginButton.setCursor(CommonFrame.HAND_CURSOR);
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        userIdField.addActionListener(e -> attemptLogin());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(loginButton);

        statusLabel.setForeground(Color.RED.darker());
        statusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel guideLabel = new JLabel("test id: 1234 / pwd: 1234");
        guideLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        bottomPanel.add(guideLabel);
        bottomPanel.add(Box.createVerticalStrut(8));
        bottomPanel.add(buttonPanel);
        bottomPanel.add(statusLabel);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void resetFields() {
        userIdField.setText("");
        passwordField.setText("");
        statusLabel.setText(" ");
        SwingUtilities.invokeLater(userIdField::requestFocusInWindow);
    }

    private void attemptLogin() {
        String userId = userIdField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (userId.isBlank() || password.isBlank()) {
            showError("Enter ID and password.");
            return;
        }

        userService.authenticate(userId, password)
                .ifPresentOrElse(this::onLoginSuccess, () -> showError("Wrong ID or password"));
    }

    private void onLoginSuccess(User user) {
        AppState.signIn(user);
        statusLabel.setText(" ");
        if (onSuccess != null) {
            onSuccess.accept(user);
        }
    }

    private void showError(String message) {
        statusLabel.setText(message);
    }
}
