package chat.server.view;

import chat.server.config.ServerConfig;
import chat.server.model.ChatServer;
import chat.server.model.ServerListener;
import chat.server.model.ServerMessages;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * The server window: an activity log and a live list of the connected users, each on a random
 * background color. It listens to the server model and only updates controls on the JavaFX thread.
 */
public class ServerApp extends Application implements ServerListener {
    /** A connected user as shown in the list. The id keeps two users with the same name apart. */
    public record UserEntry(long id, String name) { }

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static ServerConfig pendingConfig;

    private final ObservableList<UserEntry> users = FXCollections.observableArrayList();
    private final Map<Long, Color> colors = new HashMap<>();   // touched only on the JavaFX thread
    private final Random random = new Random();
    private double lastHue = random.nextDouble() * 360;

    private ChatServer server;
    private TextArea log;
    private Label status;

    /** JavaFX creates the Application object itself, so the settings are handed over through a static field. */
    public static void launchWith(ServerConfig config) {
        pendingConfig = config;
        launch(ServerApp.class);
    }

    public static void configure(ServerConfig config) {
        pendingConfig = config;
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(buildLayout(), 780, 460);
        scene.getStylesheets().add(getClass().getResource("/server.css").toExternalForm());
        stage.setTitle("Chat Server");
        stage.setScene(scene);
        stage.setMinWidth(560);
        stage.setMinHeight(320);
        stage.setOnCloseRequest(event -> shutdown());
        stage.show();

        server = new ChatServer(pendingConfig.host(), pendingConfig.port(), this);
        try {
            server.start();
        } catch (IOException e) {
            status.setText("Not running");
            appendLog("ERROR: " + e.getMessage());
        }
    }

    /** Builds the window content: title and status on top, the user list on the left, the log on the right. */
    private GridPane buildLayout() {
        Label title = new Label("Chat Server");
        title.getStyleClass().add("title");
        status = new Label("Starting...");
        status.getStyleClass().add("status");

        Label usersTitle = new Label("Connected users");
        usersTitle.getStyleClass().add("section");
        ListView<UserEntry> userList = new ListView<>(users);
        userList.setId("userList");
        userList.setCellFactory(list -> new UserListCell(id -> colors.getOrDefault(id, Color.LIGHTGRAY)));

        Label logTitle = new Label("Activity log");
        logTitle.getStyleClass().add("section");
        log = new TextArea();
        log.setId("activityLog");
        log.setEditable(false);
        log.setWrapText(true);

        GridPane root = new GridPane();
        root.getStyleClass().add("root-grid");
        root.setPadding(new Insets(14));
        root.setHgap(14);
        root.setVgap(8);
        root.add(title, 0, 0);
        root.add(status, 1, 0);
        root.add(usersTitle, 0, 1);
        root.add(logTitle, 1, 1);
        root.add(userList, 0, 2);
        root.add(log, 1, 2);

        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(34);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(66);
        root.getColumnConstraints().addAll(left, right);
        RowConstraints grow = new RowConstraints();
        grow.setVgrow(Priority.ALWAYS);
        root.getRowConstraints().addAll(new RowConstraints(), new RowConstraints(), grow);
        return root;
    }

    @Override
    public void stop() {
        shutdown();
    }

    private void shutdown() {
        if (server != null) {
            server.stop();
        }
    }

    private void appendLog(String text) {
        log.appendText("[" + LocalTime.now().format(TIME) + "] " + text + "\n");
    }

    /** A chat line already starts with its own time, so it is logged as it is. */
    private void appendChatLine(String formattedMessage) {
        log.appendText(formattedMessage + "\n");
    }

    /** Random-looking but clearly different colors: the hue advances by about the golden angle plus a random jitter. */
    private Color nextColor() {
        lastHue = (lastHue + 137.5 + (random.nextDouble() * 30 - 15)) % 360;
        return Color.hsb(lastHue, 0.35 + random.nextDouble() * 0.25, 0.95);
    }

    // ---- ServerListener: called from server threads, so every UI change goes through Platform.runLater ----

    @Override public void serverStarted(String host, int port) {
        Platform.runLater(() -> {
            status.setText("Listening on " + host + ":" + port);
            appendLog(ServerMessages.started(host, port));
        });
    }

    @Override public void waitingForClient() {
        Platform.runLater(() -> appendLog(ServerMessages.waiting()));
    }

    @Override public void userJoined(long id, String username) {
        Platform.runLater(() -> {
            colors.put(id, nextColor());
            users.add(new UserEntry(id, username));
            appendLog(ServerMessages.welcome(username));
        });
    }

    @Override public void readOnlyClientJoined(long id) {
        Platform.runLater(() -> appendLog(ServerMessages.readOnlyJoined()));
    }

    @Override public void userLeft(long id, String username) {
        Platform.runLater(() -> {
            users.removeIf(u -> u.id() == id);
            colors.remove(id);
            appendLog(ServerMessages.left(username));
        });
    }

    @Override public void readOnlyClientLeft(long id) {
        Platform.runLater(() -> appendLog(ServerMessages.readOnlyLeft()));
    }

    @Override public void messageDistributed(String formattedMessage) {
        Platform.runLater(() -> appendChatLine(formattedMessage));
    }

    @Override public void error(String message) {
        Platform.runLater(() -> appendLog("ERROR: " + message));
    }

    @Override public void serverStopped() {
        Platform.runLater(() -> appendLog(ServerMessages.stopped()));
    }
}
