import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Simple chat panel with text area and input field.
 */
public class ChatPanel extends JPanel {
    private JTextArea chatArea;
    private JTextField input;
    private ChatListener listener;

    public ChatPanel() {
        setLayout(new BorderLayout());
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        input = new JTextField();
        input.addActionListener(e -> {
            String text = input.getText().trim();
            if (!text.isEmpty() && listener != null) {
                listener.onSend(text);
                input.setText("");
            }
        });
        add(input, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(250, 0));
    }

    public void append(String s) {
        chatArea.append(s + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    public void setChatListener(ChatListener l) { this.listener = l; }

    public interface ChatListener {
        void onSend(String text);
    }
}
