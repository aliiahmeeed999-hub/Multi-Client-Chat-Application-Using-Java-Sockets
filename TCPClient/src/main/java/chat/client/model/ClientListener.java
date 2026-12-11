package chat.client.model;

import java.util.List;

/**
 * Events reported by the client model. Methods are called from the receiving thread, so a graphical
 * listener must switch to its own UI thread.
 */
public interface ClientListener {
    /** A chat line already formatted by the server: time, sender and text. */
    void chatMessage(String formattedMessage);

    /** The answer to the allUsers command. */
    void userList(List<String> usernames);

    /** A notice or refusal sent by the server. */
    void serverNotice(String text);

    /** The connection ended, whether by the user or because it was lost. Reported once. */
    void disconnected(String reason);
}
