package chat.client.model;

/**
 * Decides what the user typed: a chat message, the allUsers command, or a disconnect command.
 * Commands are recognised only when they are the whole text (after trimming, ignoring case):
 * "bye" disconnects, but "bye everyone" is an ordinary message.
 */
public final class CommandParser {
    private CommandParser() { }

    public enum Kind { EMPTY, MESSAGE, ALL_USERS, DISCONNECT }

    public record Command(Kind kind, String text) { }

    public static Command parse(String input) {
        String text = input == null ? "" : input.trim();
        if (text.isEmpty()) {
            return new Command(Kind.EMPTY, "");
        }
        if (text.equalsIgnoreCase("allUsers")) {
            return new Command(Kind.ALL_USERS, text);
        }
        if (text.equalsIgnoreCase("end") || text.equalsIgnoreCase("bye")) {
            return new Command(Kind.DISCONNECT, text);
        }
        return new Command(Kind.MESSAGE, text);
    }
}
