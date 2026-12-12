package chat.server.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/** Message words and helpers of the line protocol described in docs/protocol.md. */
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

    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MAX_LINE_LENGTH = 2000;

    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * A username has 1 to 20 characters and contains no comma (the USERS answer is comma-separated),
     * no colon (chat lines are "time sender: text") and no control character.
     */
    public static boolean isValidUsername(String name) {
        if (name.isEmpty() || name.length() > MAX_USERNAME_LENGTH) {
            return false;
        }
        for (char c : name.toCharArray()) {
            if (c == ',' || c == ':' || Character.isISOControl(c)) {
                return false;
            }
        }
        return true;
    }

    /** Thrown when a client sends a line longer than {@link #MAX_LINE_LENGTH}. */
    public static class LineTooLongException extends IOException {
        public LineTooLongException() {
            super("Line longer than " + MAX_LINE_LENGTH + " characters");
        }
    }

    /**
     * Reads one line ending in a line feed (a carriage return before it is dropped). Unlike
     * BufferedReader.readLine it refuses lines longer than the limit, so a client cannot exhaust the memory
     * of the server with an endless line. Returns null at the end of the stream.
     */
    public static String readLine(BufferedReader in) throws IOException {
        StringBuilder line = new StringBuilder();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') {
                int n = line.length();
                if (n > 0 && line.charAt(n - 1) == '\r') {
                    line.setLength(n - 1);
                }
                return line.toString();
            }
            if (line.length() >= MAX_LINE_LENGTH) {
                throw new LineTooLongException();
            }
            line.append((char) c);
        }
        return line.length() == 0 ? null : line.toString();
    }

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
