package pages;

import context.AppContext;
import model.Zone;
import service.ZoneService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class HomeFrame extends CommonFrame {
    private static final Dimension MAP_SIZE = new Dimension(1000, 600);

    private final ZoneService zoneService;

    private final Map<Integer, Rectangle> zoneAreas = new HashMap<>();
    private final Map<Integer, JButton> zoneButtons = new HashMap<>();

    public HomeFrame() {
        this.zoneService = AppContext.zoneService();
        initZoneAreas();
        buildUI();
        setVisible(true);
    }

    private void initZoneAreas() {
        // 임의 구역 좌표/크기 정의 (map.png 기준)
        zoneAreas.put(1, new Rectangle(150, 140, 170, 110));
        zoneAreas.put(2, new Rectangle(430, 220, 170, 120));
        zoneAreas.put(3, new Rectangle(720, 260, 170, 110)); // 추후 확장용
    }

    private void buildUI() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(createMapPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createMapPanel() {
        ImageIcon mapIcon = new ImageIcon("src/main/java/assets/map.png");
        Image scaled = mapIcon.getImage()
                .getScaledInstance(MAP_SIZE.width, MAP_SIZE.height, Image.SCALE_SMOOTH);
        JLabel mapLabel = new JLabel(new ImageIcon(scaled));
        mapLabel.setLayout(null);
        mapLabel.setPreferredSize(MAP_SIZE);

        for (Zone zone : zoneService.getAllZones()) {
            Rectangle bounds = zoneAreas.getOrDefault(zone.getId(), new Rectangle(40, 40, 140, 90));
            JButton zoneButton = createZoneButton(zone);
            zoneButton.setBounds(bounds);
            mapLabel.add(zoneButton);
            zoneButtons.put(zone.getId(), zoneButton);
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(new TitledBorder("지도 보기"));
        wrapper.add(mapLabel, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createZoneButton(Zone zone) {
        JButton button = new JButton("<html><center>" + zone.getName() + "<br/>"
                + String.format("%.1f점 / %d개", zone.getAverageRating(), zone.getReviewCount())
                + "</center></html>");
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBackground(new Color(255, 255, 255, 210));
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 179), 2));
        button.addActionListener(e -> openReviewListPage(zone));
        return button;
    }

    private void openReviewListPage(Zone zone) {
        dispose();
        new ReviewListFrame(zone.getId());
    }
}
