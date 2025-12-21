package pages;

import app.AppConfig;
import components.ResizeImage;
import components.RoundButton;
import model.Review;
import model.Zone;
import model.User;
import service.ReviewService;
import service.ZoneService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Objects;

public class ReviewFrame extends CommonFrame {
    private static final Dimension LIST_THUMB_SIZE = new Dimension(80, 60);
    private static final Image DEFAULT_IMAGE = loadImage("/assets/defaultImage.png");
    private static final ImageIcon DEFAULT_THUMB_ICON = new ImageIcon(
            ResizeImage.scaleImage(DEFAULT_IMAGE, LIST_THUMB_SIZE.width, LIST_THUMB_SIZE.height));
    private static final ImageIcon DEFAULT_ATTACHMENT_ICON = new ImageIcon(
            ResizeImage.scaleImage(DEFAULT_IMAGE, 220, 160));
    private static final ImageIcon FILLED_STAR_ICON = createIcon("/assets/filledStar.png", 20, 20);
    private static final ImageIcon EMPTY_STAR_ICON = createIcon("/assets/emptyStar.png", 20, 20);
    private static final ImageIcon PENCIL_ICON = createIcon("/assets/pencil.png", 18, 18);
    private final ZoneService zoneService;
    private final ReviewService reviewService;
    private final int zoneId;

    private final JLabel zoneNameLabel = new JLabel();
    private final JLabel zoneDescLabel = new JLabel();
    private final JLabel zoneStatsLabel = new JLabel();

    private final DefaultListModel<Review> reviewListModel = new DefaultListModel<>();
    private final JList<Review> reviewList = new JList<>(reviewListModel);
    private final JLabel detailTitleLabel = new JLabel("Select a review.");
    private final JPanel detailStarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
    private final JLabel detailDepositLabel = new JLabel("N/A");
    private final JLabel detailMonthlyLabel = new JLabel("N/A");
    private final JCheckBox detailMaintenanceCheck = new JCheckBox("Maintenance included");
    private final JLabel detailMetaLabel = new JLabel("Date · Author");
    private final JTextArea detailContentArea = new JTextArea();
    private final JPanel attachmentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    private final JScrollPane attachmentScroll = new JScrollPane(attachmentPanel);
    private final RoundButton deleteButton = new RoundButton(
            "Delete",
            null,
            new Color(0x959595),
            new Color(0x959595),
            26
    );
    private Review selectedReview;

    public ReviewFrame(int zoneId) {
        this.zoneService = AppConfig.zones();
        this.reviewService = AppConfig.reviews();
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
        getContentPane().setBackground(Color.WHITE);
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(createZoneInfoPanel(zone), BorderLayout.NORTH);
        contentPanel.add(createBodyPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createZoneInfoPanel(Zone zone) {
        zoneNameLabel.setText(zone.getName());
        zoneNameLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        zoneStatsLabel.setText(String.format("Average %.1f stars · %d reviews", zone.getAverageRating(), zone.getReviewCount()));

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
        JPanel container = new JPanel(new GridLayout(1, 2, 10, 0));
        container.setOpaque(false);
        container.add(wrapSection("Reviews", createReviewListPanel()));
        container.add(wrapSection(null, createReviewDetailPanel()));
        return container;
    }

    private JComponent createReviewListPanel() {
        reviewList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reviewList.setCellRenderer(new ReviewSummaryRenderer());
        reviewList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showReviewDetails(reviewList.getSelectedValue());
            }
        });
        reviewList.setBackground(new Color(0xEBEFF5));
        reviewList.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JScrollPane listScroll = new JScrollPane(reviewList);
        listScroll.setBorder(BorderFactory.createEmptyBorder());
        listScroll.setOpaque(false);
        listScroll.getViewport().setOpaque(false);
        listScroll.getViewport().setBackground(new Color(0xEBEFF5));

        RoundButton writeButton = new RoundButton(" Write Review", PENCIL_ICON,
                new Color(0xFFFFFF), new Color(0x000000), 26);
        writeButton.setForeground(Color.black);
        writeButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        writeButton.addActionListener(e -> openReviewForm());

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.add(listScroll, BorderLayout.CENTER);
        panel.add(writeButton, BorderLayout.SOUTH);
        return panel;
    }

    private JComponent createReviewDetailPanel() {
        detailTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        detailTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        detailTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        detailStarPanel.setOpaque(false);
        detailStarPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 0));
        detailStarPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        detailDepositLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        detailDepositLabel.setHorizontalAlignment(SwingConstants.CENTER);
        detailMonthlyLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        detailMonthlyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        detailMaintenanceCheck.setEnabled(false);
        detailMaintenanceCheck.setOpaque(false);
        detailMaintenanceCheck.setText("Maintenance included");
        detailMaintenanceCheck.setFont(new Font("SansSerif", Font.PLAIN, 14));
        detailMetaLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        detailContentArea.setEditable(false);
        detailContentArea.setLineWrap(true);
        detailContentArea.setWrapStyleWord(true);
        detailContentArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        attachmentPanel.setOpaque(false);
        attachmentScroll.setBorder(BorderFactory.createEmptyBorder());
        attachmentScroll.setPreferredSize(new Dimension(0, 220));
        attachmentScroll.setVisible(false);
        attachmentScroll.setOpaque(false);
        attachmentScroll.getViewport().setOpaque(false);

        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> deleteSelectedReview());

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.add(detailTitleLabel);
        infoPanel.add(Box.createVerticalStrut(8));
        infoPanel.add(detailStarPanel);
        infoPanel.add(Box.createVerticalStrut(10));
        JPanel costSection = new JPanel(new GridLayout(1, 2, 12, 0));
        costSection.setOpaque(false);
        costSection.add(createInfoBox("Deposit", detailDepositLabel));
        costSection.add(createInfoBox("Monthly", detailMonthlyLabel));
        infoPanel.add(costSection);
        infoPanel.add(Box.createVerticalStrut(8));
        JPanel maintenanceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        maintenanceRow.setOpaque(false);
        maintenanceRow.add(detailMaintenanceCheck);
        infoPanel.add(maintenanceRow);

        detailMetaLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        JScrollPane detailScroll = new JScrollPane(detailContentArea);
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        detailScroll.setOpaque(false);
        detailScroll.getViewport().setOpaque(false);
        JPanel detailsBox = createSectionBox("Details", detailScroll, detailMetaLabel);

        JPanel photosBox = createSectionBox("Photos", attachmentScroll, null);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.add(infoPanel, BorderLayout.NORTH);
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(detailsBox);
        stack.add(Box.createVerticalStrut(12));
        stack.add(photosBox);
        stack.add(Box.createVerticalStrut(12));
        JPanel deleteWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        deleteWrapper.setOpaque(false);
        deleteWrapper.add(deleteButton);
        stack.add(deleteWrapper);
        panel.add(stack, BorderLayout.CENTER);
        return panel;
    }

    private JPanel wrapSection(String title, JComponent content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(0xEBEFF5));
        wrapper.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        if (title != null) {
            JLabel header = new JLabel(title);
            header.setFont(new Font("SansSerif", Font.BOLD, 18));
            wrapper.add(header, BorderLayout.NORTH);
        }
        content.setOpaque(false);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createInfoBox(String labelText, JComponent content) {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);

        JLabel header = new JLabel(labelText);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        container.add(header, BorderLayout.NORTH);

        RoundedPanel body = new RoundedPanel(20);
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        body.setLayout(new BorderLayout());
        if (content instanceof JLabel lbl) {
            lbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        }
        body.add(content, BorderLayout.CENTER);
        container.add(body, BorderLayout.CENTER);
        return container;
    }

    private JPanel createSectionBox(String labelText, JComponent content, JComponent trailingHeaderComponent) {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(label, BorderLayout.WEST);
        if (trailingHeaderComponent != null) {
            header.add(trailingHeaderComponent, BorderLayout.EAST);
        }
        container.add(header, BorderLayout.NORTH);

        RoundedPanel body = new RoundedPanel(20);
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        body.setLayout(new BorderLayout());
        body.add(content, BorderLayout.CENTER);
        container.add(body, BorderLayout.CENTER);
        return container;
    }

    private void loadReviews() {
        reviewListModel.clear();
        reviewService.getReviewsByZone(zoneId).forEach(reviewListModel::addElement);
        if (!reviewListModel.isEmpty()) {
            reviewList.setSelectedIndex(0);
        } else {
            showReviewDetails(null);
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
            detailTitleLabel.setText("Select a review.");
            updateStarDisplay(0);
            //detailDepositLabel.setText("N/A");
            //detailMonthlyLabel.setText("N/A");
            detailMaintenanceCheck.setSelected(false);
            detailMaintenanceCheck.setText("Maintenance included");
            detailMetaLabel.setText("Date · Author");
            detailContentArea.setText("Select a review to see its content here.");
            updateAttachmentGallery(null);
            deleteButton.setEnabled(false);
            return;
        }

        detailTitleLabel.setText(formattedTitle(review));
        updateStarDisplay(review.getRating());
        detailDepositLabel.setText(formatMoney(review.getDeposit()));
        detailMonthlyLabel.setText(formatMoney(review.getMonthly()));
        detailMaintenanceCheck.setSelected(review.isMaintenanceIncluded());
        detailMetaLabel.setText(String.format("Date: %s    Author: %s", review.getDate(), review.getNickname()));
        updateContentArea(review);
        updateAttachmentGallery(review);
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
        return value > 0 ? value + ",0000" : "N/A";
    }

    private String formattedTitle(Review review) {
        if (review.getTitle() == null || review.getTitle().isBlank()) {
            return "No title";
        }
        return review.getTitle();
    }

    private void updateStarDisplay(int rating) {
        detailStarPanel.removeAll();
        for (int i = 1; i <= 5; i++) {
            JLabel star = new JLabel(i <= rating ? FILLED_STAR_ICON : EMPTY_STAR_ICON);
            detailStarPanel.add(star);
        }
        detailStarPanel.revalidate();
        detailStarPanel.repaint();
    }

    private void updateContentArea(Review review) {
        String content = review.getContent() == null || review.getContent().isBlank()
                ? "No content has been provided."
                : review.getContent();
        detailContentArea.setText(content);
        detailContentArea.setCaretPosition(0);
    }

    private void updateAttachmentGallery(Review review) {
        attachmentPanel.removeAll();
        java.util.List<String> paths = review == null ? java.util.List.of() : review.getImagePaths();
        if (paths.isEmpty()) {
            attachmentScroll.setVisible(false);
        } else {
            for (String path : paths) {
                attachmentPanel.add(new JLabel(imageIconFromPath(path, 220, 160)));
            }
            attachmentScroll.setVisible(true);
        }
        attachmentPanel.revalidate();
        attachmentPanel.repaint();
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

    private ImageIcon imageIconFromPath(String path, int width, int height) {
        File file = resolveImageFile(path);
        if (file != null && file.exists()) {
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image scaled = ResizeImage.scaleImage(icon.getImage(), width, height);
            return new ImageIcon(scaled);
        }
        Image scaled = ResizeImage.scaleImage(DEFAULT_IMAGE, width, height);
        return new ImageIcon(scaled);
    }

    private static Image loadImage(String path) {
        return new ImageIcon(Objects.requireNonNull(
                ReviewFrame.class.getResource(path),
                path)).getImage();
    }

    private static ImageIcon createIcon(String path, int width, int height) {
        Image image = loadImage(path);
        return new ImageIcon(ResizeImage.scaleImage(image, width, height));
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

    private static class ReviewSummaryRenderer extends JPanel implements ListCellRenderer<Review> {
        private final JLabel thumbnailLabel = new JLabel();
        private final JLabel titleLabel = new JLabel();
        private final JLabel priceLabel = new JLabel();
        private boolean selected;

        ReviewSummaryRenderer() {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(6, 12, 16, 12));

            thumbnailLabel.setPreferredSize(LIST_THUMB_SIZE);
            thumbnailLabel.setHorizontalAlignment(SwingConstants.CENTER);
            thumbnailLabel.setVerticalAlignment(SwingConstants.CENTER);

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);

            titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
            titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

            priceLabel.setForeground(Color.DARK_GRAY);
            priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            textPanel.add(titleLabel);
            textPanel.add(priceLabel);

            JPanel inner = new JPanel(new BorderLayout(10, 0));
            inner.setOpaque(false);
            inner.add(thumbnailLabel, BorderLayout.WEST);
            inner.add(textPanel, BorderLayout.CENTER);

            add(inner, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Review> list, Review review, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            this.selected = isSelected;
            if (review != null) {
                thumbnailLabel.setIcon(loadThumbnail(review));
                titleLabel.setText(String.format("%s · %d stars", titleOrDefault(review), review.getRating()));
                priceLabel.setText(String.format("Deposit %s / Monthly %s",
                        formatMoneyStatic(review.getDeposit()), formatMoneyStatic(review.getMonthly())));
            } else {
                thumbnailLabel.setIcon(null);
                titleLabel.setText("No reviews");
                priceLabel.setText("");
            }
            setPreferredSize(new Dimension(0, 110));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(selected ? new Color(0xDDE6F7) : Color.WHITE);
            g2.fillRoundRect(8, 0, getWidth() - 16, getHeight() - 8, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }

        private ImageIcon loadThumbnail(Review review) {
            File file = resolveImageFileStatic(review.getImagePaths().stream().findFirst().orElse(null));
            if (file == null || !file.exists()) {
                return DEFAULT_THUMB_ICON;
            }
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image scaled = ResizeImage.scaleImage(icon.getImage(), LIST_THUMB_SIZE.width, LIST_THUMB_SIZE.height);
            return new ImageIcon(scaled);
        }

        private static String formatMoneyStatic(int value) {
            return value > 0 ? value + ",0000" : "N/A";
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
