package pages;

import context.AppContext;
import model.Review;
import model.Zone;
import service.ReviewService;
import service.ZoneService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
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

    public ReviewListFrame(int zoneId) {
        this.zoneService = AppContext.zoneService();
        this.reviewService = AppContext.reviewService();
        this.zoneId = zoneId;

        Zone zone = zoneService.getZoneById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 구역입니다: " + zoneId));

        buildUI(zone);
        loadReviews();
        setVisible(true);
    }

    private void buildUI(Zone zone) {
        setTitle(zone.getName() + " - 후기 목록");
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(createZoneInfoPanel(zone), BorderLayout.NORTH);
        contentPanel.add(createBodyPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createZoneInfoPanel(Zone zone) {
        zoneNameLabel.setText(zone.getName());
        zoneNameLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        zoneDescLabel.setText(Optional.ofNullable(zone.getDescription()).orElse("구역 설명 없음"));
        zoneStatsLabel.setText(String.format("평균 %.1f점 · 후기 %d개", zone.getAverageRating(), zone.getReviewCount()));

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
        listScroll.setBorder(new TitledBorder("후기 목록"));

        JButton writeButton = new JButton("✏️ 글 쓰기");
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
        reviewDetailArea.setText("후기를 선택하세요.");

        JScrollPane scrollPane = new JScrollPane(reviewDetailArea);
        scrollPane.setBorder(new TitledBorder("후기 상세"));
        return scrollPane;
    }

    private void loadReviews() {
        reviewListModel.clear();
        reviewService.getReviewsByZone(zoneId).forEach(reviewListModel::addElement);
        if (!reviewListModel.isEmpty()) {
            reviewList.setSelectedIndex(0);
        } else {
            reviewDetailArea.setText("등록된 후기가 없습니다. 하단의 '글 쓰기' 버튼으로 새로운 후기를 작성해보세요.");
        }
        refreshZoneStats();
    }

    private void refreshZoneStats() {
        zoneService.getZoneById(zoneId).ifPresent(zone -> {
            zoneStatsLabel.setText(String.format("평균 %.1f점 · 후기 %d개", zone.getAverageRating(), zone.getReviewCount()));
        });
    }

    private void showReviewDetails(Review review) {
        if (review == null) {
            reviewDetailArea.setText("후기를 선택하세요.");
            return;
        }
        String images = review.getImagePaths().isEmpty()
                ? "없음"
                : String.join(", ", review.getImagePaths());
        String detail = String.format(
                "[%s]%n평점: %d점%n보증금: %s%n월세: %s%n관리비 포함: %s%n작성일: %s%n작성자: %s (%s)%n사진: %s%n%n%s",
                zoneNameLabel.getText(),
                review.getRating(),
                formatMoney(review.getDeposit()),
                formatMoney(review.getMonthly()),
                review.isMaintenanceIncluded() ? "예" : "아니오",
                review.getDate(),
                review.getNickname(),
                review.getUserId(),
                images,
                review.getContent()
        );
        reviewDetailArea.setText(detail);
        reviewDetailArea.setCaretPosition(0);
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
        return value > 0 ? value + "만원" : "정보 없음";
    }

    private static class ReviewSummaryRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            Component comp = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Review review) {
                ((JLabel) comp).setText(String.format("%s · %d점 (%s)", review.getNickname(), review.getRating(), review.getDate()));
            }
            return comp;
        }
    }
}
