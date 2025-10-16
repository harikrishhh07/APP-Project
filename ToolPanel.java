import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Panel with buttons/controls for tools, colors, stroke size, save, clear.
 */
public class ToolPanel extends JPanel {
    private final WhiteboardPanel board;

    public ToolPanel(WhiteboardPanel board) {
        this.board = board;
        setLayout(new FlowLayout(FlowLayout.LEFT));
        setPreferredSize(new Dimension(0, 60));

        JButton penBtn = new JButton("Pen");
        JButton eraserBtn = new JButton("Eraser");
        JButton lineBtn = new JButton("Line");
        JButton rectBtn = new JButton("Rect");
        JButton ovalBtn = new JButton("Oval");
        JButton clearBtn = new JButton("Clear");
        JButton saveBtn = new JButton("Save");

        add(penBtn); add(eraserBtn); add(lineBtn); add(rectBtn); add(ovalBtn);
        add(new JLabel("Brush:"));
        JSlider slider = new JSlider(1, 30, 3);
        slider.setPreferredSize(new Dimension(100, 30));
        add(slider);

        add(new JLabel("Color:"));
        JButton colorBtn = new JButton();
        colorBtn.setBackground(Color.BLACK);
        colorBtn.setPreferredSize(new Dimension(36, 24));
        add(colorBtn);

        add(clearBtn);
        add(saveBtn);

        // Actions
        penBtn.addActionListener(e -> board.setTool("PEN"));
        eraserBtn.addActionListener(e -> board.setTool("ERASER"));
        lineBtn.addActionListener(e -> board.setTool("LINE"));
        rectBtn.addActionListener(e -> board.setTool("RECT"));
        ovalBtn.addActionListener(e -> board.setTool("OVAL"));

        slider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                board.setStroke(slider.getValue());
            }
        });

        colorBtn.addActionListener(e -> {
            Color c = JColorChooser.showDialog(ToolPanel.this, "Choose Color", colorBtn.getBackground());
            if (c != null) {
                colorBtn.setBackground(c);
                board.setCurrentColor(c);
            }
        });

        clearBtn.addActionListener(e -> {
            board.clearCanvas();
            // also broadcast clear via listener
            board.setDrawListener(da -> {}); // no op to avoid null; we'll send clear via separate callback in main client
            // We'll let the outer client handle sending a CLEAR message when user presses clear - see EduBoardMain
        });

        saveBtn.addActionListener(e -> {
            try {
                Utils.saveImage(board.getImage());
                JOptionPane.showMessageDialog(this, "Saved image to current directory (edu_board_<timestamp>.png)");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage());
            }
        });
    }
}
