package chat.server.model;

/** The activity-log texts of the server, written once so every listener shows the same wording (S5). */
public final class ServerMessages {
    private ServerMessages() { }

    public static String started(String host, int port) { return "Server Started on " + host + ":" + port; }
    public static String waiting() { return "Waiting for Client..."; }
    public static String welcome(String username) { return "Welcome " + username; }
    public static String readOnlyJoined() { return "Anonymous read-only client connected"; }
    public static String left(String username) { return username + " left the chat"; }
    public static String readOnlyLeft() { return "Anonymous read-only client disconnected"; }
    public static String stopped() { return "Server stopped"; }
}
