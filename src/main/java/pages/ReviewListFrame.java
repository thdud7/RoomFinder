package pages;

import app.AppState;
import model.Review;
import model.Zone;
import model.User;
import service.ReviewService;
import service.ZoneService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.util.Optional;

public class ReviewListFrame extends CommonFrame {
    private final ZoneService zoneService;
    private final ReviewService reviewService;
    private final int zoneId;

    private final JLabel zoneNameLabel = new JLabel();
    private final JLabel zoneDescLabel = new JLabel();
    private final JLabel zoneStatsLabel = new JLabel();

    private final DefaultListModel<Review> reviewListModel = new DefaultListModel<>();
    private final JList<Review> reviewList = new JList<>(reviewListModel);
    private final JTextArea reviewDetailArea = new JTextArea();
    private final JPanel imagePreviewPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    private final JScrollPane imageScrollPane = new JScrollPane(imagePreviewPanel);
    private final JTextArea reviewContentArea = new JTextArea();
    private final JButton deleteButton = new JButton("Delete");
    private Review selectedReview;

    public ReviewListFrame(int zoneId) {
        this.zoneService = AppState.zones();
        this.reviewService = AppState.reviews();
        this.zoneId = zoneId;
        deleteButton.setCursor(HAND_CURSOR);

        Zone zone = zoneService.getZoneById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("Zone does not exist: " + zoneId));

        buildUI(zone);
        loadReviews();
        setVisible(true);
    }

    private void buildUI(Zone zone) {
        setTitle(zone.getName() + " - Review List");
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(createZoneInfoPanel(zone), BorderLayout.NORTH);
        contentPanel.add(createBodyPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createZoneInfoPanel(Zone zone) {
        zoneNameLabel.setText(zone.getName());
        zoneNameLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        zoneDescLabel.setText(Optional.ofNullable(zone.getDescription()).orElse("No zone description"));
        zoneStatsLabel.setText(String.format("Average %.1f pts · %d reviews", zone.getAverageRating(), zone.getReviewCount()));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(zoneNameLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(zoneDescLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(zoneStatsLabel);
        return panel;
    }

    private JComponent createBodyPanel() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createReviewListPanel(),
                createReviewDetailPanel());
        splitPane.setResizeWeight(0.45);
        splitPane.setBorder(null);
        return splitPane;
    }

    private JComponent createReviewListPanel() {
        reviewList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reviewList.setCellRenderer(new ReviewSummaryRenderer());
        reviewList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showReviewDetails(reviewList.getSelectedValue());
            }
        });

        JScrollPane listScroll = new JScrollPane(reviewList);
        listScroll.setBorder(new TitledBorder("Reviews"));

        JButton writeButton = new JButton("✏️ Write Review");
        writeButton.setCursor(HAND_CURSOR);
        writeButton.addActionListener(e -> openReviewForm());

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(listScroll, BorderLayout.CENTER);
        panel.add(writeButton, BorderLayout.SOUTH);
        return panel;
    }

    private JComponent createReviewDetailPanel() {
        reviewDetailArea.setEditable(false);
        reviewDetailArea.setLineWrap(true);
        reviewDetailArea.setWrapStyleWord(true);
        reviewDetailArea.setText("Select a review.");

        reviewContentArea.setEditable(false);
        reviewContentArea.setLineWrap(true);
        reviewContentArea.setWrapStyleWord(true);
        reviewContentArea.setText("Select a review to see its content here.");

        JScrollPane detailScroll = new JScrollPane(reviewDetailArea);
        detailScroll.setBorder(new TitledBorder("Review Info"));

        JScrollPane contentScroll = new JScrollPane(reviewContentArea);
        contentScroll.setBorder(new TitledBorder("Review Content"));
        contentScroll.setPreferredSize(new Dimension(0, 160));

        imagePreviewPanel.setBorder(null);
        imageScrollPane.setBorder(BorderFactory.createEmptyBorder());
        imageScrollPane.setPreferredSize(new Dimension(0, 220));
        imageScrollPane.setVisible(false);

        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> deleteSelectedReview());
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        actionPanel.add(deleteButton);

        JPanel imageWrapper = new JPanel(new BorderLayout());
        imageWrapper.setOpaque(false);
        imageWrapper.add(imageScrollPane, BorderLayout.CENTER);
        imageWrapper.add(actionPanel, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(detailScroll, BorderLayout.NORTH);
        panel.add(contentScroll, BorderLayout.CENTER);
        panel.add(imageWrapper, BorderLayout.SOUTH);
        return panel;
    }

    private void loadReviews() {
        reviewListModel.clear();
        reviewService.getReviewsByZone(zoneId).forEach(reviewListModel::addElement);
        if (!reviewListModel.isEmpty()) {
            reviewList.setSelectedIndex(0);
        } else {
            reviewDetailArea.setText("No reviews available. Use the 'Write Review' button below to add one.");
            reviewContentArea.setText("No reviews available.");
            imageScrollPane.setVisible(false);
            deleteButton.setEnabled(false);
            selectedReview = null;
        }
        refreshZoneStats();
    }

    private void refreshZoneStats() {
        zoneService.getZoneById(zoneId).ifPresent(zone -> {
            zoneStatsLabel.setText(String.format("Average %.1f pts · %d reviews", zone.getAverageRating(), zone.getReviewCount()));
        });
    }

    private void showReviewDetails(Review review) {
        selectedReview = review;
        if (review == null) {
            reviewDetailArea.setText("Select a review.");
            imagePreviewPanel.removeAll();
            imagePreviewPanel.revalidate();
            imagePreviewPanel.repaint();
            imageScrollPane.setVisible(false);
            reviewContentArea.setText("Select a review.");
            deleteButton.setEnabled(false);
            return;
        }
        String detail = String.format(
                "[%s]%nTitle: %s%nRating: %d pts%nDeposit: %s%nMonthly: %s%nMaintenance Included: %s%nDate: %s%nAuthor: %s",
                zoneNameLabel.getText(),
                formattedTitle(review),
                review.getRating(),
                formatMoney(review.getDeposit()),
                formatMoney(review.getMonthly()),
                review.isMaintenanceIncluded() ? "Yes" : "No",
                review.getDate(),
                review.getNickname()
        );
        reviewDetailArea.setText(detail);
        reviewDetailArea.setCaretPosition(0);
        updateImagePreview(review);
        updateReviewContentBox(review);
        updateDeleteButtonState(review);
    }

    private void openReviewForm() {
        new ReviewFormFrame(zoneId, createdReview -> {
            loadReviews();
            selectReview(createdReview.getId());
        });
    }

    private void selectReview(int reviewId) {
        for (int i = 0; i < reviewListModel.size(); i++) {
            if (reviewListModel.get(i).getId() == reviewId) {
                int index = i;
                SwingUtilities.invokeLater(() -> reviewList.setSelectedIndex(index));
                return;
            }
        }
    }

    private String formatMoney(int value) {
        return value > 0 ? value + " x10k KRW" : "N/A";
    }

    private String formattedTitle(Review review) {
        if (review.getTitle() == null || review.getTitle().isBlank()) {
            return "No title";
        }
        return review.getTitle();
    }

    private void updateImagePreview(Review review) {
        imagePreviewPanel.removeAll();
        if (review.getImagePaths().isEmpty()) {
            imageScrollPane.setVisible(false);
        } else {
            for (String path : review.getImagePaths()) {
                JLabel label = createImageLabel(path);
                imagePreviewPanel.add(label);
            }
            imageScrollPane.setVisible(true);
        }
        imagePreviewPanel.revalidate();
        imagePreviewPanel.repaint();
    }

    private void updateReviewContentBox(Review review) {
        if (review == null) {
            reviewContentArea.setText("Select a review.");
            return;
        }
        String content = review.getContent() == null || review.getContent().isBlank()
                ? "No content has been provided."
                : review.getContent();
        reviewContentArea.setText(content);
        reviewContentArea.setCaretPosition(0);
    }

    private void updateDeleteButtonState(Review review) {
        if (review == null) {
            deleteButton.setEnabled(false);
            deleteButton.setToolTipText(null);
            return;
        }
        User currentUser = getCurrentUser();
        boolean canDelete = currentUser != null && currentUser.getId().equals(review.getUserId());
        deleteButton.setEnabled(true);
        deleteButton.setToolTipText(canDelete ? null : "You can only remove reviews you created.");
    }

    private void deleteSelectedReview() {
        if (selectedReview == null) {
            return;
        }
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.getId().equals(selectedReview.getUserId())) {
            JOptionPane.showMessageDialog(this, "Only the author can delete this review.", "Deletion Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete the selected review?",
                "Delete Review",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        reviewService.deleteReview(selectedReview.getId());
        JOptionPane.showMessageDialog(this, "The review has been deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        loadReviews();
    }

    private JLabel createImageLabel(String path) {
        File file = resolveImageFile(path);
        if (file == null || !file.exists()) {
            return new JLabel("File not found: " + path);
        }
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        Image scaled = icon.getImage().getScaledInstance(220, 160, Image.SCALE_SMOOTH);
        JLabel label = new JLabel(new ImageIcon(scaled));
        label.setToolTipText(file.getAbsolutePath());
        label.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        return label;
    }

    private File resolveImageFile(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        File file = new File(path);
        if (file.isAbsolute()) {
            return file;
        }
        return new File(System.getProperty("user.dir"), path);
    }

    private static class ReviewSummaryRenderer extends JPanel implements ListCellRenderer<Review> {
        private static final Dimension THUMB_SIZE = new Dimension(80, 60);
        private final JLabel thumbnailLabel = new JLabel();
        private final JLabel titleLabel = new JLabel();
        private final JLabel priceLabel = new JLabel();

        ReviewSummaryRenderer() {
            setLayout(new BorderLayout(10, 0));
            thumbnailLabel.setPreferredSize(THUMB_SIZE);
            thumbnailLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            thumbnailLabel.setHorizontalAlignment(SwingConstants.CENTER);
            thumbnailLabel.setVerticalAlignment(SwingConstants.CENTER);

            JPanel textPanel = new JPanel(new GridLayout(2, 1));
            titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
            priceLabel.setForeground(Color.DARK_GRAY);
            textPanel.add(titleLabel);
            textPanel.add(priceLabel);

            add(thumbnailLabel, BorderLayout.WEST);
            add(textPanel, BorderLayout.CENTER);
            setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Review> list, Review review, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            if (review != null) {
                thumbnailLabel.setIcon(new ImageIcon(loadThumbnail(review)));
                titleLabel.setText(String.format("%s · %d pts", titleOrDefault(review), review.getRating()));
                priceLabel.setText(String.format("Deposit %s / Monthly %s", formatMoneyStatic(review.getDeposit()), formatMoneyStatic(review.getMonthly())));
            } else {
                thumbnailLabel.setIcon(null);
                titleLabel.setText("No reviews");
                priceLabel.setText("");
            }

            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                setForeground(list.getForeground());
            }
            setOpaque(true);
            return this;
        }

        private Image loadThumbnail(Review review) {
            File file = resolveImageFileStatic(review.getImagePaths().stream().findFirst().orElse(null));
            if (file == null || !file.exists()) {
                file = new File("assets/images/default.png"); // TODO: replace with actual default image
            }
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            return icon.getImage().getScaledInstance(THUMB_SIZE.width, THUMB_SIZE.height, Image.SCALE_SMOOTH);
        }

        private static String formatMoneyStatic(int value) {
            return value > 0 ? value + " x10k KRW" : "N/A";
        }

        private static String titleOrDefault(Review review) {
            if (review.getTitle() == null || review.getTitle().isBlank()) {
                return "No title";
            }
            return review.getTitle();
        }

        private static File resolveImageFileStatic(String path) {
            if (path == null || path.isBlank()) {
                return null;
            }
            File file = new File(path);
            if (file.isAbsolute()) {
                return file;
            }
            return new File(System.getProperty("user.dir"), path);
        }
    }
}
