import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;

public class Visualizer extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Árvore Morse");
        Morse morseModel = new Morse();
        int height = morseModel.getHeight();
        double canvasHeight = 80 + height * 72.0;
        double canvasWidth  = Math.max(900, Math.min(1600, Math.pow(2, Math.min(height, 6)) * 80));
        Arvore canvas = new Arvore(morseModel, canvasWidth, canvasHeight);
        ScrollPane scroll = new ScrollPane(canvas);
        scroll.setFitToWidth(false);
        scroll.setFitToHeight(false);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefViewportWidth(640);
        scroll.setPrefViewportHeight(520);
        TextField input = new TextField();
        input.setPromptText("Digite TEXTO ou CÓDIGO MORSE. Use '/' entre palavras no Morse.");
        Button btnEncode = new Button("Codificar");
        Button btnDecode = new Button("Decodificar");
        TextArea output = new TextArea();
        output.setEditable(false);
        output.setPrefRowCount(6);
        HBox topBar = new HBox(10, new Label("Entrada:"), input, btnEncode, btnDecode);
        topBar.setPadding(new Insets(10));
        HBox.setHgrow(input, Priority.ALWAYS);
        VBox rightPane = new VBox(10, new Label("Saída:"), output);
        rightPane.setPadding(new Insets(10));
        VBox.setVgrow(output, Priority.ALWAYS);
        rightPane.setPrefWidth(320);
        btnEncode.setOnAction(e -> {
            String text = input.getText() != null ? input.getText() : "";
            String morse = morseModel.encode(text);
            output.setText(morse);
            canvas.clearHighlight();
            Character last = null;
            for (int i = text.length() - 1; i >= 0; i--) {
                if (text.charAt(i) != ' ') { last = text.charAt(i); break; }
            }
            if (last != null) {
                List<Node> path = morseModel.pathForChar(last);
                canvas.setHighlightPath(path);
            }
        });
        btnDecode.setOnAction(e -> {
            String morse = input.getText() != null ? input.getText().trim() : "";
            String text = morseModel.decode(morse);
            output.setText(text);
            canvas.clearHighlight();
            if (!morse.isEmpty()) {
                String[] tokens = morse.split("\\s+");
                String lastToken = null;
                for (int i = tokens.length - 1; i >= 0; i--) {
                    if (!tokens[i].equals("/") && !tokens[i].isEmpty()) { lastToken = tokens[i]; break; }
                }
                if (lastToken != null) {
                    List<Node> path = morseModel.pathForToken(lastToken);
                    canvas.setHighlightPath(path);
                }
            }
        });
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(scroll);
        root.setRight(rightPane);
        Scene scene = new Scene(root, 980, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) { launch(args); }
}
