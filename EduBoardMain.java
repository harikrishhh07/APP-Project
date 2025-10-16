import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class EduBoardMain {
    private JFrame frame;
    private WhiteboardPanel board;
    private ToolPanel toolPanel;
    private ChatPanel chatPanel;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;

    public EduBoardMain(String host, int port, String username) {
        this.username = username;
        initGui();
        connect(host, port);
        setupNetworkingCallbacks();
    }

    private void initGui() {
        frame = new JFrame("EduBoard - Collaborative Whiteboard (" + username + ")");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        board = new WhiteboardPanel(900, 600);
        toolPanel = new ToolPanel(board);
        chatPanel = new ChatPanel();

        // Layout
        JPanel left = new JPanel(new BorderLayout());
        left.add(toolPanel, BorderLayout.NORTH);
        left.add(board, BorderLayout.CENTER);

        frame.getContentPane().setLayout(new BorderLayout());
        frame.getContentPane().add(left, BorderLayout.CENTER);
        frame.getContentPane().add(chatPanel, BorderLayout.EAST);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            // Start listener thread
            new Thread(this::listenLoop).start();
            // Optionally announce join
            sendChat("[" + username + "] joined the session.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Unable to connect to server: " + e.getMessage());
        }
    }

    private void setupNetworkingCallbacks() {
        // When local user draws, send DrawAction
        board.setDrawListener(da -> {
            try {
                Message m = new Message("DRAW", da);
                out.writeObject(m);
                out.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        // Clear handling: override ToolPanel's clear button action is not tied to sending.
        // We will provide a menu item to send CLEAR to others:
        JMenuBar mb = new JMenuBar();
        JMenu menu = new JMenu("Session");
        JMenuItem clearAll = new JMenuItem("Clear Board (Send)");
        clearAll.addActionListener(e -> {
            board.clearCanvas();
            try {
                out.writeObject(new Message("CLEAR", null));
                out.flush();
            } catch (IOException ex) { ex.printStackTrace(); }
        });
        menu.add(clearAll);

        JMenuItem leave = new JMenuItem("Leave");
        leave.addActionListener(e -> {
            try { sendChat("[" + username + "] left the session."); } catch (Exception ignored) {}
            System.exit(0);
        });
        menu.add(leave);

        mb.add(menu);
        frame.setJMenuBar(mb);

        // Chat listener
        chatPanel.setChatListener(text -> {
            sendChat("[" + username + "]: " + text);
        });
    }

    private void sendChat(String text) {
        try {
            Message m = new Message("CHAT", text);
            out.writeObject(m);
            out.flush();
            // also locally append (server will broadcast to others)
            chatPanel.append(text);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void listenLoop() {
        try {
            Object obj;
            while ((obj = in.readObject()) != null) {
                if (!(obj instanceof Message)) continue;
                Message msg = (Message) obj;
                switch (msg.type) {
                    case "DRAW":
                        if (msg.data instanceof DrawAction) {
                            DrawAction da = (DrawAction) msg.data;
                            SwingUtilities.invokeLater(() -> board.applyDraw(da));
                        }
                        break;
                    case "CHAT":
                        if (msg.data instanceof String) {
                            String s = (String) msg.data;
                            SwingUtilities.invokeLater(() -> chatPanel.append(s));
                        }
                        break;
                    case "CLEAR":
                        SwingUtilities.invokeLater(() -> board.clearCanvas());
                        break;
                    default:
                        System.out.println("Unknown msg type: " + msg.type);
                }
            }
        } catch (Exception e) {
            System.out.println("Disconnected from server.");
            e.printStackTrace();
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage: java EduBoardMain <server-host> <port> <username>");
            System.exit(0);
        }
        String host = args[0];
        int port = Integer.parseInt(args[1]);
        String username = args[2];
        SwingUtilities.invokeLater(() -> new EduBoardMain(host, port, username));
    }
}
