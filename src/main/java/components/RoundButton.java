package components;

import javax.swing.*;
import java.awt.*;

public class RoundButton extends JButton {
    private Color fill;
    private Color stroke;
    private int radius;

    public RoundButton(String text, Icon icon, Color fill, Color stroke, int radius) {
        super(text, icon);
        this.fill = fill;
        this.stroke = stroke;
        this.radius = radius;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

//    public RoundButton(String text, Color fill, Color stroke, int radius) {
//        this(text, null, fill, stroke, radius);
//    }
//
//    public void setFill(Color fill) {
//        this.fill = fill;
//        repaint();
//    }
//
//    public void setStroke(Color stroke) {
//        this.stroke = stroke;
//        repaint();
//    }
//
//    public void setRadius(int radius) {
//        this.radius = radius;
//        repaint();
//    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() , getHeight() , radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}
