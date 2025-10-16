import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

/**
 * Main drawing canvas. Keeps a BufferedImage as the backing store.
 * Supports pen, eraser, line, rect, oval.
 */
public class WhiteboardPanel extends JPanel {
    private BufferedImage canvas;
    private Color currentColor = Color.BLACK;
    private float stroke = 3.0f;
    private String tool = "PEN"; // PEN, ERASER, LINE, RECT, OVAL

    private int startX, startY; // for shapes
    private DrawListener drawListener;

    public WhiteboardPanel(int w, int h) {
        setPreferredSize(new Dimension(w, h));
        canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        clearCanvas();

        MouseAdapter ma = new MouseAdapter() {
            private int lastX, lastY;
            public void mousePressed(MouseEvent e) {
                startX = lastX = e.getX();
                startY = lastY = e.getY();
            }
            public void mouseDragged(MouseEvent e) {
                int x = e.getX(), y = e.getY();
                Graphics2D g2 = canvas.createGraphics();
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (tool.equals("PEN")) {
                    g2.setColor(currentColor);
                    g2.drawLine(lastX, lastY, x, y);
                    sendDraw(lastX, lastY, x, y);
                } else if (tool.equals("ERASER")) {
                    g2.setComposite(AlphaComposite.Clear);
                    g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(lastX, lastY, x, y);
                    sendDraw(lastX, lastY, x, y);
                    g2.setComposite(AlphaComposite.SrcOver);
                }
                g2.dispose();
                lastX = x; lastY = y;
                repaint();
            }
            public void mouseReleased(MouseEvent e) {
                int endX = e.getX(), endY = e.getY();
                if (tool.equals("LINE") || tool.equals("RECT") || tool.equals("OVAL")) {
                    Graphics2D g2 = canvas.createGraphics();
                    g2.setStroke(new BasicStroke(stroke));
                    g2.setColor(currentColor);
                    if (tool.equals("LINE")) g2.drawLine(startX, startY, endX, endY);
                    else if (tool.equals("RECT")) g2.drawRect(Math.min(startX,endX), Math.min(startY,endY),
                            Math.abs(endX-startX), Math.abs(endY-startY));
                    else if (tool.equals("OVAL")) g2.drawOval(Math.min(startX,endX), Math.min(startY,endY),
                            Math.abs(endX-startX), Math.abs(endY-startY));
                    g2.dispose();
                    sendDraw(startX, startY, endX, endY);
                    repaint();
                }
            }
        };

        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private void sendDraw(int x1, int y1, int x2, int y2) {
        if (drawListener != null) {
            DrawAction da = new DrawAction(x1, y1, x2, y2, currentColor.getRGB(), stroke, tool);
            drawListener.onDraw(da);
        }
    }

    public void applyDraw(DrawAction da) {
        Graphics2D g2 = canvas.createGraphics();
        if ("ERASER".equals(da.tool)) {
            g2.setComposite(AlphaComposite.Clear);
            g2.setStroke(new BasicStroke(da.stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(da.x1, da.y1, da.x2, da.y2);
            g2.setComposite(AlphaComposite.SrcOver);
        } else {
            g2.setColor(new Color(da.colorRGB, true));
            g2.setStroke(new BasicStroke(da.stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if ("PEN".equals(da.tool) || "ERASER".equals(da.tool)) {
                g2.drawLine(da.x1, da.y1, da.x2, da.y2);
            } else if ("LINE".equals(da.tool)) {
                g2.drawLine(da.x1, da.y1, da.x2, da.y2);
            } else if ("RECT".equals(da.tool)) {
                g2.drawRect(Math.min(da.x1,da.x2), Math.min(da.y1,da.y2), Math.abs(da.x2-da.x1), Math.abs(da.y2-da.y1));
            } else if ("OVAL".equals(da.tool)) {
                g2.drawOval(Math.min(da.x1,da.x2), Math.min(da.y1,da.y2), Math.abs(da.x2-da.x1), Math.abs(da.y2-da.y1));
            }
        }
        g2.dispose();
        repaint();
    }

    public void setCurrentColor(Color c) { this.currentColor = c; }
    public void setStroke(float s) { this.stroke = s; }
    public void setTool(String t) { this.tool = t; }
    public void clearCanvas() {
        Graphics2D g2 = canvas.createGraphics();
        g2.setComposite(AlphaComposite.Src);
        g2.setColor(Color.WHITE);
        g2.fillRect(0,0,canvas.getWidth(), canvas.getHeight());
        g2.dispose();
        repaint();
    }
    public BufferedImage getImage() { return canvas; }
    public void setDrawListener(DrawListener l) { this.drawListener = l; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(canvas, 0, 0, null);
    }

    public interface DrawListener {
        void onDraw(DrawAction da);
    }
}
