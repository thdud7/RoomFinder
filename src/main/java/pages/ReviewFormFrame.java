package pages;

import context.AppContext;
import context.SessionContext;
import model.Review;
import model.User;
import model.Zone;
import service.ReviewService;
import service.ZoneService;
import service.dto.ReviewCreateRequest;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class ReviewFormFrame extends CommonFrame {
    private static final Path IMAGE_STORAGE_DIR = Paths.get("assets", "images");
    private static final Path IMAGE_STORAGE_DIR_ABSOLUTE =
            Paths.get(System.getProperty("user.dir")).resolve(IMAGE_STORAGE_DIR);
    private final int zoneId;
    private final Consumer<Review> onCreated;
    private final ZoneService zoneService;
    private final ReviewService reviewService;
    private final User currentUser;

    private final JLabel authorLabel = new JLabel();
    private final JTextField titleField = new JTextField(20);
    private final JSpinner ratingSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 5, 1));
    private final JTextField depositField = new JTextField("0", 6);
    private final JTextField monthlyField = new JTextField("0", 6);
    private final JCheckBox maintenanceCheck = new JCheckBox("Maintenance Included");
    private final JTextField dateField = new JTextField(LocalDate.now().toString());
    private final JTextField imagePathsField = new JTextField(25);
    private final JTextArea contentArea = new JTextArea(8, 20);
    private final List<String> selectedImagePaths = new ArrayList<>();

    public ReviewFormFrame(int zoneId, Consumer<Review> onCreated) {
        this.zoneId = zoneId;
        this.onCreated = onCreated;
        this.zoneService = AppContext.zoneService();
        this.reviewService = AppContext.reviewService();
        this.currentUser = SessionContext.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("Login is required."));

        Zone zone = zoneService.getZoneById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("Zone does not exist: " + zoneId));
        authorLabel.setText(currentUser.getNickname() + " (" + currentUser.getId() + ")");
        buildUI(zone);
        setVisible(true);
    }

    private void buildUI(Zone zone) {
        setTitle(zone.getName() + " - Write Review");
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(createZoneInfoPanel(zone), BorderLayout.NORTH);
        contentPanel.add(createFormPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createZoneInfoPanel(Zone zone) {
        JLabel zoneLabel = new JLabel("Selected Zone: " + zone.getName());
        zoneLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel descLabel = new JLabel(
                zone.getDescription() == null ? "No zone description" : zone.getDescription());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(zoneLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(descLabel);
        return panel;
    }

    private JComponent createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        addRow(formPanel, gbc, "Author", authorLabel);
        addRow(formPanel, gbc, "Title", titleField);
        addRow(formPanel, gbc, "Rating (1-5)", ratingSpinner);
        addRow(formPanel, gbc, "Deposit (10k KRW)", depositField);
        addRow(formPanel, gbc, "Monthly Rent (10k KRW)", monthlyField);
        addRow(formPanel, gbc, "", maintenanceCheck);
        addRow(formPanel, gbc, "Date (YYYY-MM-DD)", dateField);
        addRow(formPanel, gbc, "Image Files", createImagePickerRow());

        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(300, 150));
        addRow(formPanel, gbc, "Review Content", contentScroll);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton submitButton = new JButton("Submit");
        JButton cancelButton = new JButton("Cancel");
        submitButton.addActionListener(e -> submitReview());
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        buttonPanel.add(submitButton);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        return new JScrollPane(formPanel);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent component) {
        JLabel label = new JLabel(labelText);
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(component, gbc);

        gbc.gridy++;
        gbc.weightx = 0;
    }

    private void submitReview() {
        try {
            int deposit = parseIntOrZero(depositField.getText());
            int monthly = parseIntOrZero(monthlyField.getText());
            String date = dateField.getText().isBlank() ? LocalDate.now().toString() : dateField.getText().trim();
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
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parseIntOrZero(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private JComponent createImagePickerRow() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        imagePathsField.setEditable(false);
        updateImagePathPreview();
        JButton pickerButton = new JButton("Select Files");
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
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            if (files == null || files.length == 0) {
                File single = chooser.getSelectedFile();
                files = single == null ? new File[0] : new File[]{single};
            }
            try {
                selectedImagePaths.clear();
                for (File file : files) {
                    if (file != null) {
                        selectedImagePaths.add(storeImageFile(file));
                    }
                }
                updateImagePathPreview();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "An error occurred while saving files: " + ex.getMessage(),
                        "Image Save Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateImagePathPreview() {
        if (selectedImagePaths.isEmpty()) {
            imagePathsField.setText("No files selected");
        } else {
            imagePathsField.setText(String.join(", ", selectedImagePaths));
        }
    }

    private String storeImageFile(File source) throws IOException {
        if (source == null || !source.exists()) {
            throw new IOException("File does not exist.");
        }
        Files.createDirectories(IMAGE_STORAGE_DIR_ABSOLUTE);
        String extension = getFileExtension(source.getName());
        String uniqueName = "img_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
        if (!extension.isBlank()) {
            uniqueName += "." + extension;
        }
        Path target = IMAGE_STORAGE_DIR_ABSOLUTE.resolve(uniqueName);
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return IMAGE_STORAGE_DIR.resolve(uniqueName).toString().replace("\\", "/");
    }

    private String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int idx = filename.lastIndexOf('.');
        if (idx == -1 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1);
    }
}
