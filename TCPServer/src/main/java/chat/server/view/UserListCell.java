package chat.server.view;

import javafx.scene.control.ListCell;
import javafx.scene.paint.Color;

import java.util.function.Function;

/** One row of the connected-users list: the username on the background color of that user (S3, S4). */
public class UserListCell extends ListCell<ServerApp.UserEntry> {
    private final Function<Long, Color> colorOf;

    public UserListCell(Function<Long, Color> colorOf) {
        this.colorOf = colorOf;
    }

    @Override
    protected void updateItem(ServerApp.UserEntry item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setText(null);
            setStyle("");
            return;
        }
        setText(item.name());
        setStyle("-fx-background-color: " + toCss(colorOf.apply(item.id())) + ";");
    }

    private static String toCss(Color c) {
        return String.format("rgb(%d,%d,%d)", Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }
}
