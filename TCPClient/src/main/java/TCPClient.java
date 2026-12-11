import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/** Setup check only: opens an empty window. Replaced in later steps. */
public class TCPClient {
    public static class Probe extends Application {
        @Override public void start(Stage stage) {
            stage.setScene(new Scene(new Label("TCPClient setup OK"), 300, 100));
            stage.show();
        }
    }
    public static void main(String[] args) { Application.launch(Probe.class, args); }
}
