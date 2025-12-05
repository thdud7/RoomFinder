package pages;

import javax.swing.*;
import java.awt.*;

public class HomeFrame extends CommonFrame {
    public HomeFrame() {
        new CommonFrame();

        add(mapArea(),BorderLayout.CENTER);

        setVisible(true);
    }

    private JComponent mapArea(){
        ImageIcon mapIcon = new ImageIcon("src/main/java/assets/map.png");

        Image img = mapIcon.getImage();
        Image changeImg = img.getScaledInstance(1000, 600, Image.SCALE_SMOOTH);
        ImageIcon changeIcon = new ImageIcon(changeImg);

        JLabel mapLabel;
        mapLabel = new JLabel(changeIcon);

        return mapLabel;
    }
}
