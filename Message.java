import java.io.Serializable;

/**
 * Generic wrapper for network messages
 * type: "DRAW", "CHAT", "CLEAR", "FULL_IMAGE" (not used here), etc.
 * data: payload (DrawAction, String, etc.)
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    public String type;
    public Object data;

    public Message(String type, Object data) {
        this.type = type;
        this.data = data;
    }
}
