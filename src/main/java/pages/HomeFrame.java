package pages;

import app.AppState;
import model.Zone;
import service.ZoneService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class HomeFrame extends CommonFrame {
    private static final Dimension MAP_SIZE = new Dimension(1000, 600);

    private final ZoneService zoneService;

    private final Map<Integer, Polygon> zonePolygons = new LinkedHashMap<>();
    private final List<Zone> zones;
    private final Map<Integer, Zone> zonesById;
    private final Image mapImage;
    private final Image originalMapImage;
    private final int originalMapWidth;
    private final int originalMapHeight;

    public HomeFrame() {
        this.zoneService = AppState.zones();
        MapImageResource mapImageResource = loadMapImage();
        this.originalMapImage = mapImageResource.original;
        this.mapImage = mapImageResource.scaled;
        this.originalMapWidth = mapImageResource.originalWidth;
        this.originalMapHeight = mapImageResource.originalHeight;
        this.zones = zoneService.getAllZones();
        this.zonesById = zones.stream()
                .collect(Collectors.toMap(Zone::getId, zone -> zone));
        initZoneAreas();
        //ensureDefaultPolygons();
        buildUI();
        setVisible(true);
    }

    private void initZoneAreas() {
        zonePolygons.put(1, polygon(
                1168, 332,
                1436, 440,
                1484, 296,
                1548, 260,
                1536, 220
        ));
        zonePolygons.put(2, polygon(
                1450, 440,
                1840, 568,
                1904, 380,
                1758, 216,
                1496, 294
        ));
        zonePolygons.put(3, polygon(
                1916, 384,
                1854, 578,
                2274, 718,
                2334,552
        ));
        zonePolygons.put(4, polygon(
                1862, 792,
                2066, 864,
                2266, 864,
                2450,882,
                2460,756,
                2296,740,
                1918,620
        ));
        zonePolygons.put(5, polygon(
                496, 908,
                858, 818,
                1692,1234,
                1588,1434
        ));
    }

    private void buildUI() {
        setBackground(Color.WHITE);
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        contentPanel.add(createMapPanel(), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

//    private void ensureDefaultPolygons() {
//        for (Zone zone : zones) {
//            zonePolygons.putIfAbsent(zone.getId(), defaultPolygonFor(zone.getId()));
//        }
//    }

    private JComponent createMapPanel() {
        MapPanel mapPanel = new MapPanel();
        JPanel container = new JPanel(new GridBagLayout());
        container.setOpaque(false);
        container.add(mapPanel);
        return container;
    }

    private void openReviewListPage(Zone zone) {
        dispose();
        new ReviewListFrame(zone.getId());
    }

    private MapImageResource loadMapImage() {
        URL resource = Objects.requireNonNull(HomeFrame.class.getResource("/assets/map.png"), "assets/map.png");
        ImageIcon icon = new ImageIcon(resource);

        BufferedImage original = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D gOriginal = original.createGraphics();
        gOriginal.drawImage(icon.getImage(), 0, 0, null);
        gOriginal.dispose();

        BufferedImage scaled = new BufferedImage(MAP_SIZE.width, MAP_SIZE.height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gScaled = scaled.createGraphics();
        gScaled.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        gScaled.drawImage(original, 0, 0, MAP_SIZE.width, MAP_SIZE.height, null);
        gScaled.dispose();

        return new MapImageResource(original, scaled, icon.getIconWidth(), icon.getIconHeight());
    }

    private Polygon polygon(int... coordinates) {
        if (originalMapWidth <= 0 || originalMapHeight <= 0) {
            throw new IllegalStateException("Unable to load the original map dimensions.");
        }
        double scaleX = MAP_SIZE.width / (double) originalMapWidth;
        double scaleY = MAP_SIZE.height / (double) originalMapHeight;
        int[] scaled = new int[coordinates.length];
        for (int i = 0; i < coordinates.length; i += 2) {
            scaled[i] = (int) Math.round(coordinates[i] * scaleX);
            scaled[i + 1] = (int) Math.round(coordinates[i + 1] * scaleY);
        }
        coordinates = scaled;
//        if (coordinates.length < 6 || coordinates.length % 2 != 0) {
//            throw new IllegalArgumentException("Polygon coordinates require at least three (x,y) pairs.");
//        }
        int points = coordinates.length / 2;
        int[] x = new int[points];
        int[] y = new int[points];
        for (int i = 0; i < coordinates.length; i += 2) {
            x[i / 2] = coordinates[i];
            y[i / 2] = coordinates[i + 1];
        }
        return new Polygon(x, y, points);
    }

//    private Polygon defaultPolygonFor(int zoneId) {
//        int column = (zoneId - 1) % 4;
//        int row = (zoneId - 1) / 4;
//        int x = 40 + column * 180;
//        int y = 420 + row * 110;
//        Rectangle fallback = new Rectangle(x, y, 150, 80);
//        double scaleX = originalMapWidth / (double) MAP_SIZE.width;
//        double scaleY = originalMapHeight / (double) MAP_SIZE.height;
//        return polygon(
//                (int) Math.round(fallback.x * scaleX), (int) Math.round(fallback.y * scaleY),
//                (int) Math.round((fallback.x + fallback.width) * scaleX), (int) Math.round(fallback.y * scaleY),
//                (int) Math.round((fallback.x + fallback.width) * scaleX), (int) Math.round((fallback.y + fallback.height) * scaleY),
//                (int) Math.round(fallback.x * scaleX), (int) Math.round((fallback.y + fallback.height) * scaleY)
//        );
//    }

    private class MapPanel extends JPanel {
        private final Font titleFont = new Font("SansSerif", Font.BOLD, 15);
        private final Font subtitleFont = new Font("SansSerif", Font.PLAIN, 12);
        //private final Image originalImage;
        private Integer hoveredZoneId = null;

        MapPanel() {
            setPreferredSize(MAP_SIZE);
            setOpaque(true);
            setBackground(Color.WHITE);
            //this.originalImage = originalMapImage;
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    Point scaledPoint = e.getPoint();
                    handleZoneClick(scaledPoint);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredZoneId != null) {
                        hoveredZoneId = null;
                        setCursor(Cursor.getDefaultCursor());
                        repaint();
                    }
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    updateHoverState(e.getPoint());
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

            zonePolygons.forEach((zoneId, polygon) -> {
                Zone zone = zonesById.get(zoneId);
                boolean isHovered = hoveredZoneId != null && hoveredZoneId.equals(zoneId);
                Color fillColor = isHovered ? new Color(0, 102, 179, 120) : new Color(0, 102, 179, 70);
                Color strokeColor = isHovered ? new Color(0, 72, 149) : new Color(0, 102, 179);
                g2.setColor(fillColor);
                g2.fillPolygon(polygon);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(strokeColor);
                g2.drawPolygon(polygon);

                Rectangle bounds = polygon.getBounds();
                int centerX = bounds.x + bounds.width / 2;
                int centerY = bounds.y + bounds.height / 2;

                String zoneName = zone.getName();
                String stats = String.format("%d reviews", zone.getReviewCount());
                //String stats = String.format("%.1f pts / %d reviews", zone.getAverageRating(), zone.getReviewCount());

                drawLabel(g2, zoneName, centerX, centerY - 8, titleFont);
                drawLabel(g2, stats, centerX, centerY + 16, subtitleFont);
            });

            g2.dispose();
        }

//        private Point scaleToOriginalCoordinates(Point point) {
//            int drawW = getWidth();
//            int drawH = getHeight();
//            int originalW = originalImage.getWidth(null);
//            int originalH = originalImage.getHeight(null);
//            if (originalW <= 0 || originalH <= 0 || drawW <= 0 || drawH <= 0) {
//                return new Point(point);
//            }
//            int xOriginal = point.x * originalW / drawW;
//            int yOriginal = point.y * originalH / drawH;
//            return new Point(xOriginal, yOriginal);
//        }

        private void handleZoneClick(Point point) {
            for (Map.Entry<Integer, Polygon> entry : zonePolygons.entrySet()) {
                int zoneId = entry.getKey();
                Polygon polygon = entry.getValue();
                if (polygon.contains(point)) {
                    Zone zone = zonesById.get(zoneId);
                    openReviewListPage(zone);
//                    if (zone != null) {
//                        openReviewListPage(zone);
//                    } else {
//                        JOptionPane.showMessageDialog(MapPanel.this,
//                                "This zone has not been registered yet. Please contact an administrator.",
//                                "Unregistered Zone", JOptionPane.INFORMATION_MESSAGE);
//                    }
                    return;
                }
            }
        }

        private void updateHoverState(Point point) {
            Integer newHover = null;
            for (Map.Entry<Integer, Polygon> entry : zonePolygons.entrySet()) {
                if (entry.getValue().contains(point)) {
                    newHover = entry.getKey();
                    break;
                }
            }
            if (!Objects.equals(newHover, hoveredZoneId)) {
                hoveredZoneId = newHover;
                setCursor(hoveredZoneId != null ? HAND_CURSOR : Cursor.getDefaultCursor());
                repaint();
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

    private static class MapImageResource {
        private final Image original;
        private final Image scaled;
        private final int originalWidth;
        private final int originalHeight;

        private MapImageResource(Image original, Image scaled, int originalWidth, int originalHeight) {
            this.original = original;
            this.scaled = scaled;
            this.originalWidth = originalWidth;
            this.originalHeight = originalHeight;
        }
    }
}
