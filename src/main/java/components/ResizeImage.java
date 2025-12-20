package components;

import javax.swing.*;
import java.awt.*;

public final class ResizeImage {
    private ResizeImage() {
    }

    public static Image scaleImage(Image image, int width, int height) {
        int currentWidth = image.getWidth(null);
        int currentHeight = image.getHeight(null);
//        if (currentWidth == width && currentHeight == height) {
//            return image;
//        }
        return image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
    }
}
