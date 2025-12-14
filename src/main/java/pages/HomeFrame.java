package pages;

import context.AppContext;
import model.Zone;
import service.ZoneService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFrame extends CommonFrame {
    private static final Dimension MAP_SIZE = new Dimension(1000, 600);

    private final ZoneService zoneService;

    private final Map<Integer, Polygon> zonePolygons = new HashMap<>();
    private final List<Zone> zones;
    private final Image mapImage;

    public HomeFrame() {
        this.zoneService = AppContext.zoneService();
        this.zones = zoneService.getAllZones();
        initZoneAreas();
        this.mapImage = loadMapImage();
        buildUI();
        setVisible(true);
    }

    private void initZoneAreas() {
        // 임의 구역 좌표/크기 정의 (map.png 기준)
        zonePolygons.put(1, polygon(
                120, 120,
                280, 110,
                320, 200,
                300, 300,
                150, 320,
                100, 220
        ));
        zonePolygons.put(2, polygon(
                420, 210,
                620, 200,
                650, 260,
                610, 360,
                430, 330,
                380, 250
        ));
        zonePolygons.put(3, polygon(
                690, 230,
                910, 230,
                940, 310,
                900, 380,
                720, 360,
                660, 280
        ));
    }

    private void buildUI() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.add(createMapPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JComponent createMapPanel() {
        MapPanel mapPanel = new MapPanel();
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(new TitledBorder("지도 보기"));
        wrapper.add(mapPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private void openReviewListPage(Zone zone) {
        dispose();
        new ReviewListFrame(zone.getId());
    }

    private Image loadMapImage() {
        ImageIcon icon = new ImageIcon("src/main/java/assets/map.png");
        return icon.getImage()
                .getScaledInstance(MAP_SIZE.width, MAP_SIZE.height, Image.SCALE_SMOOTH);
    }

    private Polygon polygon(int... coordinates) {
        if (coordinates.length < 6 || coordinates.length % 2 != 0) {
            throw new IllegalArgumentException("다각형 좌표는 (x,y) 쌍으로 3개 이상 필요합니다.");
        }
        int points = coordinates.length / 2;
        int[] x = new int[points];
        int[] y = new int[points];
        for (int i = 0; i < coordinates.length; i += 2) {
            x[i / 2] = coordinates[i];
            y[i / 2] = coordinates[i + 1];
        }
        return new Polygon(x, y, points);
    }

    private Polygon getPolygonForZone(int zoneId) {
        return zonePolygons.getOrDefault(zoneId, defaultPolygonFor(zoneId));
    }

    private Polygon defaultPolygonFor(int zoneId) {
        int column = (zoneId - 1) % 4;
        int row = (zoneId - 1) / 4;
        int x = 40 + column * 180;
        int y = 420 + row * 110;
        Rectangle fallback = new Rectangle(x, y, 150, 80);
        return polygon(
                fallback.x, fallback.y,
                fallback.x + fallback.width, fallback.y,
                fallback.x + fallback.width, fallback.y + fallback.height,
                fallback.x, fallback.y + fallback.height
        );
    }

    private class MapPanel extends JPanel {
        private final Font titleFont = new Font("SansSerif", Font.BOLD, 15);
        private final Font subtitleFont = new Font("SansSerif", Font.PLAIN, 12);

        MapPanel() {
            setPreferredSize(MAP_SIZE);
            setOpaque(true);
            setBackground(Color.WHITE);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleZoneClick(e.getPoint());
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (mapImage != null) {
                g.drawImage(mapImage, 0, 0, MAP_SIZE.width, MAP_SIZE.height, null);
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (Zone zone : zones) {
                Polygon polygon = getPolygonForZone(zone.getId());
                g2.setColor(new Color(0, 102, 179, 70));
                g2.fillPolygon(polygon);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(new Color(0, 102, 179));
                g2.drawPolygon(polygon);

                Rectangle bounds = polygon.getBounds();
                int centerX = bounds.x + bounds.width / 2;
                int centerY = bounds.y + bounds.height / 2;

                drawLabel(g2, zone.getName(), centerX, centerY - 8, titleFont);
                drawLabel(g2,
                        String.format("%.1f점 / %d개", zone.getAverageRating(), zone.getReviewCount()),
                        centerX, centerY + 16, subtitleFont);
            }

            g2.dispose();
        }

        private void handleZoneClick(Point point) {
            for (Zone zone : zones) {
                Polygon polygon = getPolygonForZone(zone.getId());
                if (polygon.contains(point)) {
                    openReviewListPage(zone);
                    return;
                }
            }
        }

        private void drawLabel(Graphics2D g2, String text, int centerX, int baselineY, Font font) {
            g2.setFont(font);
            FontMetrics metrics = g2.getFontMetrics(font);
            int textWidth = metrics.stringWidth(text);
            int textHeight = metrics.getAscent();
            int x = centerX - textWidth / 2;
            int y = baselineY;

            g2.setColor(new Color(255, 255, 255, 210));
            g2.fillRoundRect(x - 6, y - textHeight, textWidth + 12, textHeight + 6, 10, 10);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(text, x, y);
        }
    }
}
