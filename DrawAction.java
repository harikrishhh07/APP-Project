import java.io.Serializable;

/**
 * Serializable representation of a drawing action.
 * We'll send these over the network and replay them on other clients.
 */
public class DrawAction implements Serializable {
    private static final long serialVersionUID = 1L;

    public int x1, y1, x2, y2;
    public int colorRGB;
    public float stroke;
    public String tool; // "PEN", "ERASER", "LINE", "RECT", "OVAL"

    public DrawAction(int x1, int y1, int x2, int y2, int colorRGB, float stroke, String tool) {
        this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
        this.colorRGB = colorRGB; this.stroke = stroke; this.tool = tool;
    }
}

