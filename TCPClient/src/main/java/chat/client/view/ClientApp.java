package chat.client.view;

import chat.client.config.ClientConfig;
import chat.client.model.ChatClient;
import chat.client.model.ClientListener;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/**
 * The client window. It shows the login screen, then the chat screen, and turns the events of the
 * client model into screen updates on the JavaFX thread. All networking stays in {@link ChatClient}.
 */
public class ClientApp extends Application implements ClientListener {
    private static ClientConfig pendingConfig;

    private Stage stage;
    private ChatClient client;
    private LoginView login;
    private ChatView chat;

    /** JavaFX creates the Application object itself, so the settings are handed over through a static field. */
    public static void launchWith(ClientConfig config) {
        pendingConfig = config;
        launch(ClientApp.class);
    }

    public static void configure(ClientConfig config) {
        pendingConfig = config;
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Chat Client");
        stage.setOnCloseRequest(event -> {
            if (client != null) {
                client.disconnect();
            }
        });
        showLogin();
        stage.show();
    }

    private String serverText() {
        return pendingConfig.host() + ":" + pendingConfig.port();
    }

    private void show(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(getClass().getResource("/client.css").toExternalForm());
        stage.setScene(scene);
        stage.setMinWidth(420);
        stage.setMinHeight(width < 500 ? 300 : 420);
    }

    private void showLogin() {
        login = new LoginView(serverText(), this::join);
        show(login, 440, 320);
    }

    /** Connects on a background thread so the window never freezes, then shows the chat or the error. */
    private void join(String username) {
        login.setBusy(true);
        Thread.startVirtualThread(() -> {
            ChatClient candidate = new ChatClient(pendingConfig.host(), pendingConfig.port(), this);
            try {
                candidate.connect(username);
                Platform.runLater(() -> showChat(candidate, username));
            } catch (IOException e) {
                Platform.runLater(() -> {
                    login.setBusy(false);
                    login.showError("Could not join: " + e.getMessage());
                });
            }
        });
    }

    private void showChat(ChatClient connected, String username) {
        client = connected;
        chat = new ChatView(serverText(), username, client.isReadOnly(), client::send, client::disconnect);
        show(chat, 580, 640);
        chat.focusInput();
        client.startListening();   // only now, so no event can arrive before the chat screen exists
    }

    // ---- ClientListener: called from the receiving thread, so every UI change goes through Platform.runLater ----

    @Override public void chatMessage(String formattedMessage) {
        Platform.runLater(() -> { if (chat != null) chat.addChatMessage(formattedMessage); });
    }

    @Override public void userList(List<String> usernames) {
        Platform.runLater(() -> { if (chat != null) chat.showUserList(usernames); });
    }

    @Override public void serverNotice(String text) {
        Platform.runLater(() -> { if (chat != null) chat.addSystemMessage(text); });
    }

    @Override public void disconnected(String reason) {
        Platform.runLater(() -> { if (chat != null) chat.showOffline(reason); });
    }
}
