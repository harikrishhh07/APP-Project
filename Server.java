import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Simple broadcast server:
 * - Accepts client connections
 * - Forwards received Message objects to all other connected clients
 */
public class Server {
    private ServerSocket serverSocket;
    private final List<ClientConnection> clients = Collections.synchronizedList(new ArrayList<>());

    public Server(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("EduBoard Server started on port " + port);
        new Thread(this::acceptLoop).start();
    }

    private void acceptLoop() {
        try {
            while (true) {
                Socket s = serverSocket.accept();
                System.out.println("Client connected: " + s.getRemoteSocketAddress());
                ClientConnection cc = new ClientConnection(s);
                clients.add(cc);
                new Thread(cc::listen).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void broadcast(Message msg, ClientConnection exclude) {
        synchronized (clients) {
            Iterator<ClientConnection> it = clients.iterator();
            while (it.hasNext()) {
                ClientConnection c = it.next();
                if (c == exclude) continue;
                try {
                    c.out.writeObject(msg);
                    c.out.flush();
                } catch (IOException e) {
                    System.out.println("Error broadcasting to client, removing: " + c.socket.getRemoteSocketAddress());
                    try { c.socket.close(); } catch (IOException ex) {}
                    it.remove();
                }
            }
        }
    }

    private class ClientConnection {
        Socket socket;
        ObjectOutputStream out;
        ObjectInputStream in;

        ClientConnection(Socket s) throws IOException {
            this.socket = s;
            this.out = new ObjectOutputStream(s.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(s.getInputStream());
        }

        void listen() {
            try {
                Object obj;
                while ((obj = in.readObject()) != null) {
                    if (!(obj instanceof Message)) continue;
                    Message msg = (Message) obj;
                    // simple logging
                    System.out.println("Received: " + msg.type + " from " + socket.getRemoteSocketAddress());
                    // Broadcast to others
                    broadcast(msg, this);
                }
            } catch (Exception e) {
                System.out.println("Client disconnected: " + socket.getRemoteSocketAddress());
            } finally {
                try { socket.close(); } catch (IOException e) {}
                clients.remove(this);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        int port = 5000;
        if (args.length > 0) port = Integer.parseInt(args[0]);
        new Server(port);
    }
}
