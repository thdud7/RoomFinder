package pages;

import app.AppConfig;
import components.RoundButton;
import model.Review;
import model.User;
import model.Zone;
import service.ReviewService;
import service.ZoneService;
import service.dto.ReviewCreateRequest;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ReviewFormFrame extends JFrame {
    private final int zoneId;
    private final Consumer<Review> onCreated;
    private final ZoneService zoneService;
    private final ReviewService reviewService;
    private final User currentUser;

    private final JTextField titleField = new JTextField(25);
    private final JSpinner ratingSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 5, 1));
    private final JTextField depositField = new JTextField("0", 6);
    private final JTextField monthlyField = new JTextField("0", 6);
    private final JCheckBox maintenanceCheck = new JCheckBox("Maintenance Included");
    private final JTextField imagePathsField = new JTextField(25);
    private final JTextArea contentArea = new JTextArea(8, 20);
    private final List<String> selectedImagePaths = new ArrayList<>();

    public ReviewFormFrame(int zoneId, Consumer<Review> onCreated) {
        this.zoneId = zoneId;
        this.onCreated = onCreated;
        this.zoneService = AppConfig.zones();
        this.reviewService = AppConfig.reviews();
        this.currentUser = AppConfig.currentUser()
                .orElseThrow(() -> new IllegalStateException("Login is required."));

        Zone zone = zoneService.getZoneById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("Zone does not exist: " + zoneId));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(0xEBEFF5));
        Color fieldBackground = Color.WHITE;
        Color fieldBorderColor = new Color(0xDDE2EE);
        titleField.setBackground(fieldBackground);
        titleField.setBorder(BorderFactory.createLineBorder(fieldBorderColor));
        titleField.setColumns(28);
        titleField.setPreferredSize(new Dimension(360, 32));
        depositField.setBackground(fieldBackground);
        depositField.setBorder(BorderFactory.createLineBorder(fieldBorderColor));
        depositField.setEditable(true);
        monthlyField.setBackground(fieldBackground);
        monthlyField.setBorder(BorderFactory.createLineBorder(fieldBorderColor));
        monthlyField.setEditable(true);
        monthlyField.setEnabled(true);
        monthlyField.setFocusable(true);
        imagePathsField.setBackground(fieldBackground);
        imagePathsField.setBorder(BorderFactory.createLineBorder(fieldBorderColor));
        JSpinner.DefaultEditor spinnerEditor = (JSpinner.DefaultEditor) ratingSpinner.getEditor();
        spinnerEditor.getTextField().setBackground(fieldBackground);
        spinnerEditor.getTextField().setBorder(BorderFactory.createLineBorder(fieldBorderColor));
        ratingSpinner.setPreferredSize(new Dimension(60, 28));
        ratingSpinner.setMaximumSize(new Dimension(60, 28));
        depositField.setColumns(8);
        monthlyField.setColumns(8);
        maintenanceCheck.setOpaque(false);
        contentArea.setBorder(BorderFactory.createLineBorder(fieldBorderColor));
        buildUI(zone);
        setVisible(true);
    }

    private void buildUI(Zone zone) {
        setTitle(zone.getName() + " - Write Review");
        setSize(900, 700);
        JPanel contentPanel = new JPanel(new BorderLayout(12, 12));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contentPanel.add(createZoneInfoPanel(zone), BorderLayout.NORTH);
        contentPanel.add(createFormPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createZoneInfoPanel(Zone zone) {
        JLabel zoneLabel = new JLabel("Selected Zone: " + zone.getName());
        zoneLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.add(new JLabel("Selected Zone"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(zoneLabel);
        panel.add(Box.createVerticalStrut(4));
        return panel;
    }

    private JComponent createFormPanel() {
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        addSection(fieldsPanel, gbc, "Title", wrapField(titleField));
        addSection(fieldsPanel, gbc, "Rating", wrapField(ratingSpinner));

        JPanel costContainer = new JPanel();
        costContainer.setOpaque(false);
        costContainer.setLayout(new BoxLayout(costContainer, BoxLayout.Y_AXIS));

        JPanel moneyRow = new JPanel(new GridLayout(1, 2, 12, 0));
        moneyRow.setOpaque(false);
        moneyRow.add(createInfoCard("Deposit", depositField));
        moneyRow.add(createInfoCard("Monthly Rent", monthlyField));
        costContainer.add(moneyRow);

        JPanel maintenanceWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        maintenanceWrapper.setOpaque(false);
        maintenanceCheck.setOpaque(false);
        maintenanceWrapper.add(maintenanceCheck);
        costContainer.add(Box.createVerticalStrut(8));
        costContainer.add(wrapField(maintenanceWrapper));

        addSection(fieldsPanel, gbc, "Cost", costContainer);

        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        addSection(fieldsPanel, gbc, "Review Content", wrapInRounded(contentScroll));
        addSection(fieldsPanel, gbc, "Image Files", wrapField(createImagePickerRow()));

        JScrollPane formScroll = new JScrollPane(fieldsPanel);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);

        JPanel card = new RoundedPanel(24);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.setLayout(new BorderLayout());
        card.add(formScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        RoundButton submitButton = new RoundButton("Submit", null,
                new Color(0x0066B3), new Color(0x0066B3), 26);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        RoundButton cancelButton = new RoundButton("Cancel", null,
                new Color(0x6C757D), new Color(0x6C757D), 26);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        submitButton.addActionListener(e -> submitReview());
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        buttonPanel.add(submitButton);

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.add(card, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);
        return container;
    }

    private void addSection(JPanel panel, GridBagConstraints gbc, String title, JComponent content) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(label, gbc);
        gbc.gridy++;

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panel.add(content, gbc);
        gbc.gridy++;
        gbc.weightx = 0;
    }

    private JComponent wrapInRounded(JComponent content) {
        RoundedPanel wrapper = new RoundedPanel(20);
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        wrapper.setLayout(new BorderLayout());
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent createInfoCard(String label, JComponent field) {
        RoundedPanel card = new RoundedPanel(18);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        card.setLayout(new BorderLayout());
        if (!(field instanceof JTextField)) {
            field.setBorder(BorderFactory.createEmptyBorder());
        }
        card.add(field, BorderLayout.CENTER);

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        JLabel header = new JLabel(label);
        header.setFont(new Font("SansSerif", Font.PLAIN, 13));
        container.add(header, BorderLayout.NORTH);
        container.add(card, BorderLayout.CENTER);
        return container;
    }

    private JComponent wrapField(JComponent component) {
        RoundedPanel wrapper = new RoundedPanel(18);
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        wrapper.setLayout(new BorderLayout());
        wrapper.add(component, BorderLayout.CENTER);
        return wrapper;
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;

        RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void submitReview() {
        int deposit = Integer.parseInt(depositField.getText().trim());
        int monthly = Integer.parseInt(monthlyField.getText().trim());
        String date = LocalDate.now().toString();
        List<String> images = List.copyOf(selectedImagePaths);

        ReviewCreateRequest request = new ReviewCreateRequest(
                zoneId,
                currentUser.getId(),
                currentUser.getNickname(),
                titleField.getText(),
                (Integer) ratingSpinner.getValue(),
                deposit,
                monthly,
                maintenanceCheck.isSelected(),
                contentArea.getText(),
                date,
                images
        );

        Review created = reviewService.createReview(request);
        JOptionPane.showMessageDialog(this, "Your review has been submitted.", "Success", JOptionPane.INFORMATION_MESSAGE);
        if (onCreated != null) {
            onCreated.accept(created);
        }
        dispose();
    }

    private JComponent createImagePickerRow() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        imagePathsField.setEditable(false);
        updateImagePathPreview();
        RoundButton pickerButton = new RoundButton("Select Files", null,
                new Color(0xF0F4FA), new Color(0xF0F4FA), 20);
        pickerButton.setForeground(new Color(0x0066B3));
        pickerButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        pickerButton.addActionListener(e -> chooseImageFiles());
        panel.add(imagePathsField, BorderLayout.CENTER);
        panel.add(pickerButton, BorderLayout.EAST);
        return panel;
    }

    private void chooseImageFiles() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Image Files");
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedImagePaths.clear();
            for (File file : chooser.getSelectedFiles()) {
                selectedImagePaths.add(storeImageFile(file));
            }
            updateImagePathPreview();
        }
    }

    private void updateImagePathPreview() {
        if (selectedImagePaths.isEmpty()) {
            imagePathsField.setText("No files selected");
        } else {
            imagePathsField.setText(String.join(", ", selectedImagePaths));
        }
    }

    private String storeImageFile(File source) {
        return source.getAbsolutePath();
    }

}
