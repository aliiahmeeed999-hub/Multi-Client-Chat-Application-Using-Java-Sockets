package chat.client.view;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.function.Consumer;

/** The first screen: choose a username and join. An empty username joins in READ-ONLY MODE (C1, C2). */
public class LoginView extends GridPane {
    private final TextField usernameField = new TextField();
    private final Button joinButton = new Button("Join");
    private final Label errorLabel = new Label();

    public LoginView(String serverText, Consumer<String> onJoin) {
        getStyleClass().add("login-view");
        setPadding(new Insets(24));
        setHgap(10);
        setVgap(10);

        Label title = new Label("Join the chat");
        title.getStyleClass().add("title");
        Label server = new Label("Server: " + serverText);
        server.getStyleClass().add("muted");

        Label usernameLabel = new Label("Username");
        usernameField.setId("usernameField");
        usernameField.setPromptText("Your name");
        joinButton.setId("joinButton");
        joinButton.setDefaultButton(true);
        joinButton.setMaxWidth(Double.MAX_VALUE);
        Label hint = new Label("Leave the username empty to join in READ-ONLY MODE: you can read the chat but not write.");
        hint.getStyleClass().add("muted");
        hint.setWrapText(true);
        errorLabel.setId("loginError");
        errorLabel.getStyleClass().add("error");
        errorLabel.setWrapText(true);

        add(title, 0, 0, 2, 1);
        add(server, 0, 1, 2, 1);
        add(usernameLabel, 0, 2);
        add(usernameField, 1, 2);
        add(hint, 0, 3, 2, 1);
        add(joinButton, 0, 4, 2, 1);
        add(errorLabel, 0, 5, 2, 1);

        ColumnConstraints labels = new ColumnConstraints();
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        getColumnConstraints().addAll(labels, fields);
        setHalignment(joinButton, HPos.CENTER);

        joinButton.setOnAction(event -> onJoin.accept(usernameField.getText().trim()));
    }

    public void showError(String message) { errorLabel.setText(message); }

    /** Disables the form while a connection attempt is running. */
    public void setBusy(boolean busy) {
        joinButton.setDisable(busy);
        usernameField.setDisable(busy);
        joinButton.setText(busy ? "Connecting..." : "Join");
        if (busy) {
            errorLabel.setText("");
        }
    }
}
