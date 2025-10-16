import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Small helpers, e.g., saving images.
 */
public class Utils {
    public static void saveImage(BufferedImage img) throws Exception {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File f = new File("edu_board_" + ts + ".png");
        ImageIO.write(img, "PNG", f);
    }
}
