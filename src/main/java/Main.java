import pages.HomeFrame;
import pages.LandingFrame;

public class Main {
    public static void main(String[] args) {
        //new HomeFrame();
        javax.swing.SwingUtilities.invokeLater(LandingFrame::new);
    }
}
