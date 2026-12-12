package chat.client.model;

/** Message words and helpers of the line protocol described in docs/protocol.md (client side). */
public final class Protocol {
    private Protocol() { }

    // client -> server
    public static final String JOIN = "JOIN";
    public static final String MSG = "MSG";
    public static final String USERS = "USERS";
    public static final String BYE = "BYE";
    // server -> client (USERS and BYE are reused)
    public static final String WELCOME = "WELCOME";
    public static final String READONLY = "READONLY";
    public static final String CHAT = "CHAT";
    public static final String ERROR = "ERROR";

    /** Longest chat message the client sends; the server refuses lines of more than 2000 characters. */
    public static final int MAX_MESSAGE_LENGTH = 1000;

    /** A parsed protocol line: the first word and the rest of the line. */
    public record Line(String command, String argument) { }

    public static Line parse(String raw) {
        int space = raw.indexOf(' ');
        if (space < 0) {
            return new Line(raw, "");
        }
        return new Line(raw.substring(0, space), raw.substring(space + 1));
    }

    /** Builds "COMMAND argument", or just "COMMAND" when there is no argument. */
    public static String build(String command, String argument) {
        return argument.isEmpty() ? command : command + " " + argument;
    }
}
