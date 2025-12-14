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
    private final JCheckBox maintenanceCheck = new JCheckBox("관리비 포함");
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
                .orElseThrow(() -> new IllegalStateException("로그인이 필요합니다."));

        Zone zone = zoneService.getZoneById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 구역입니다: " + zoneId));
        authorLabel.setText(currentUser.getNickname() + " (" + currentUser.getId() + ")");
        buildUI(zone);
        setVisible(true);
    }

    private void buildUI(Zone zone) {
        setTitle(zone.getName() + " - 후기 작성");
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(createZoneInfoPanel(zone), BorderLayout.NORTH);
        contentPanel.add(createFormPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createZoneInfoPanel(Zone zone) {
        JLabel zoneLabel = new JLabel("작성 구역: " + zone.getName());
        zoneLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel descLabel = new JLabel(
                zone.getDescription() == null ? "구역 설명 없음" : zone.getDescription());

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

        addRow(formPanel, gbc, "작성자", authorLabel);
        addRow(formPanel, gbc, "제목", titleField);
        addRow(formPanel, gbc, "평점 (1~5)", ratingSpinner);
        addRow(formPanel, gbc, "보증금(만원)", depositField);
        addRow(formPanel, gbc, "월세(만원)", monthlyField);
        addRow(formPanel, gbc, "", maintenanceCheck);
        addRow(formPanel, gbc, "작성일(YYYY-MM-DD)", dateField);
        addRow(formPanel, gbc, "사진 파일", createImagePickerRow());

        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setPreferredSize(new Dimension(300, 150));
        addRow(formPanel, gbc, "후기 내용", contentScroll);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton submitButton = new JButton("등록");
        JButton cancelButton = new JButton("취소");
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
            JOptionPane.showMessageDialog(this, "후기가 등록되었습니다.", "완료", JOptionPane.INFORMATION_MESSAGE);
            if (onCreated != null) {
                onCreated.accept(created);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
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
        JButton pickerButton = new JButton("파일 선택");
        pickerButton.addActionListener(e -> chooseImageFiles());
        panel.add(imagePathsField, BorderLayout.CENTER);
        panel.add(pickerButton, BorderLayout.EAST);
        return panel;
    }

    private void chooseImageFiles() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("사진 파일 선택");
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
                        "파일을 저장하는 중 오류가 발생했습니다: " + ex.getMessage(),
                        "파일 저장 오류",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateImagePathPreview() {
        if (selectedImagePaths.isEmpty()) {
            imagePathsField.setText("선택된 파일 없음");
        } else {
            imagePathsField.setText(String.join(", ", selectedImagePaths));
        }
    }

    private String storeImageFile(File source) throws IOException {
        if (source == null || !source.exists()) {
            throw new IOException("존재하지 않는 파일입니다.");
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
