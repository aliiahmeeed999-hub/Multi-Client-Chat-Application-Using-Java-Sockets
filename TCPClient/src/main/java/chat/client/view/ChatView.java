package chat.client.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.shape.Circle;

import java.util.List;
import java.util.function.Consumer;

/**
 * The chat screen: message history, text area, SEND and LEAVE buttons, an Online status with a
 * circle, and a READ-ONLY MODE banner. It contains no network code: it only calls the two handlers it was given.
 */
public class ChatView extends GridPane {
    /** One line of the history. The kind only decides how it is styled. */
    public record ChatLine(Kind kind, String text) {
        public enum Kind { OWN, OTHER, SYSTEM }
    }

    private final String username;
    private final boolean readOnly;
    private final Consumer<String> onSend;

    private final Circle statusCircle = new Circle(7);
    private final Label statusLabel = new Label("Online");
    private final ListView<ChatLine> history = new ListView<>();
    private final TextArea inputArea = new TextArea();
    private final Button sendButton = new Button("SEND");
    private final Button leaveButton = new Button("LEAVE");

    public ChatView(String serverText, String username, boolean readOnly, Consumer<String> onSend, Runnable onLeave) {
        this.username = username;
        this.readOnly = readOnly;
        this.onSend = onSend;
        getStyleClass().add("chat-view");
        setPadding(new Insets(14));
        setHgap(10);
        setVgap(10);
        buildLayout(serverText);
        wireActions(onLeave);

        if (readOnly) {
            inputArea.setDisable(true);
            sendButton.setDisable(true);
        }
    }

    /** Creates the controls and places them on the grid. */
    private void buildLayout(String serverText) {
        Label title = new Label(readOnly ? "Chat (read-only)" : "Chat as " + username);
        title.getStyleClass().add("title");
        statusCircle.setId("statusCircle");
        statusCircle.getStyleClass().addAll("status-circle", "online");
        statusLabel.setId("statusLabel");
        HBox status = new HBox(6, statusCircle, statusLabel);
        status.getStyleClass().add("status-box");
        Label server = new Label(serverText);
        server.getStyleClass().add("muted");

        Label banner = new Label("READ-ONLY MODE: you can read messages but you cannot send any.");
        banner.setId("readOnlyBanner");
        banner.getStyleClass().add("banner");
        banner.setWrapText(true);
        banner.setMaxWidth(Double.MAX_VALUE);
        banner.setVisible(readOnly);
        banner.setManaged(readOnly);

        history.setId("historyList");
        history.setFocusTraversable(false);
        history.setCellFactory(list -> new HistoryCell(history));

        inputArea.setId("inputArea");
        inputArea.setPrefRowCount(3);
        inputArea.setWrapText(true);
        inputArea.setPromptText(readOnly ? "Read-only mode: sending is disabled"
                : "Type a message. Enter sends, Shift+Enter adds a line. Type allUsers to list users, bye to leave.");
        sendButton.setId("sendButton");
        sendButton.getStyleClass().add("send");
        leaveButton.setId("leaveButton");
        leaveButton.getStyleClass().add("leave");
        sendButton.setMaxWidth(Double.MAX_VALUE);
        leaveButton.setMaxWidth(Double.MAX_VALUE);

        add(title, 0, 0);
        add(status, 1, 0, 2, 1);
        add(server, 0, 1, 3, 1);
        add(banner, 0, 2, 3, 1);
        add(history, 0, 3, 3, 1);
        add(inputArea, 0, 4, 1, 2);
        add(sendButton, 1, 4);
        add(leaveButton, 2, 4);

        ColumnConstraints main = new ColumnConstraints();
        main.setHgrow(Priority.ALWAYS);
        ColumnConstraints button = new ColumnConstraints(90);
        getColumnConstraints().addAll(main, button, button);
        RowConstraints fixed = new RowConstraints();
        RowConstraints grow = new RowConstraints();
        grow.setVgrow(Priority.ALWAYS);
        getRowConstraints().addAll(fixed, fixed, fixed, grow, fixed, fixed);
    }

    /** Connects the buttons and the Enter key to the handlers. */
    private void wireActions(Runnable onLeave) {
        sendButton.setOnAction(event -> sendTyped());
        leaveButton.setOnAction(event -> onLeave.run());
        inputArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                if (event.isShiftDown()) {
                    inputArea.insertText(inputArea.getCaretPosition(), "\n");
                } else {
                    sendTyped();
                }
                event.consume();
            }
        });
    }

    private void sendTyped() {
        if (readOnly) {
            return;
        }
        String text = inputArea.getText();
        inputArea.clear();
        if (!text.isBlank()) {
            onSend.accept(text);
        }
    }

    /** Adds a chat line already formatted by the server: "[time] sender: text". */
    public void addChatMessage(String formatted) {
        boolean own = !readOnly && formatted.contains("] " + username + ": ");
        add(new ChatLine(own ? ChatLine.Kind.OWN : ChatLine.Kind.OTHER, formatted));
    }

    public void addSystemMessage(String text) {
        add(new ChatLine(ChatLine.Kind.SYSTEM, text));
    }

    public void showUserList(List<String> usernames) {
        addSystemMessage("Active users: " + String.join(", ", usernames));
    }

    private void add(ChatLine line) {
        history.getItems().add(line);
        history.scrollTo(history.getItems().size() - 1);
    }

    /** Switches the indicator and the controls to the offline state after the connection ended. */
    public void showOffline(String reason) {
        statusCircle.getStyleClass().setAll("status-circle", "offline");
        statusLabel.setText("Offline");
        inputArea.setDisable(true);
        sendButton.setDisable(true);
        leaveButton.setDisable(true);
        addSystemMessage(reason);
    }

    public void focusInput() {
        if (!readOnly) {
            Platform.runLater(inputArea::requestFocus);
        }
    }

    /** A history row: a wrapping label styled by the kind of line. */
    private static class HistoryCell extends ListCell<ChatLine> {
        private final Label label = new Label();

        HistoryCell(ListView<ChatLine> owner) {
            label.setWrapText(true);
            label.maxWidthProperty().bind(owner.widthProperty().subtract(36));
            setPrefWidth(0);
        }

        @Override
        protected void updateItem(ChatLine item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }
            label.setText(item.text());
            label.getStyleClass().setAll("line", item.kind().name().toLowerCase());
            setGraphic(label);
        }
    }
}
