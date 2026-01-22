import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
/**
* Represents the screen shown when the game is paused
* Displays pause message and options
 */
public class PauseScene {
    private Label pauseLabel;
    private Label resumeLabel;
    private Label exitLabel;
    private Label restartLabel;
    private Pane root;

    // Constructs a PauseScene object and initializes all UI components
    public PauseScene(Pane root) {
        this.root = root;

        pauseLabel = new Label("GAME PAUSED!");
        pauseLabel.setStyle("-fx-font-size: 48px; -fx-text-fill: #8c0505;");
        pauseLabel.setLayoutX(450);
        pauseLabel.setLayoutY(250);
        pauseLabel.setAlignment(Pos.CENTER);

        resumeLabel = new Label("Press P to Resume");
        resumeLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #8c0505;");
        resumeLabel.setLayoutX(520);
        resumeLabel.setLayoutY(320);
        resumeLabel.setAlignment(Pos.CENTER);

        restartLabel = new Label("Press R to Restart");
        restartLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #8c0505;");
        restartLabel.setLayoutX(520);
        restartLabel.setLayoutY(350);
        restartLabel.setAlignment(Pos.CENTER);

        exitLabel = new Label("Press ESC to Exit");
        exitLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #8c0505;");
        exitLabel.setLayoutX(520);
        exitLabel.setLayoutY(380);
        exitLabel.setAlignment(Pos.CENTER);

        pauseLabel.setVisible(false);
        resumeLabel.setVisible(false);
        exitLabel.setVisible(false);
        restartLabel.setVisible(false);

        root.getChildren().addAll(pauseLabel, resumeLabel, exitLabel, restartLabel);
    }

    // Displays the pause screen labels
    public void show() {
        pauseLabel.setVisible(true);
        resumeLabel.setVisible(true);
        exitLabel.setVisible(true);
        restartLabel.setVisible(true);
    }

    // Hides the pause screen labels
    public void hide() {
        pauseLabel.setVisible(false);
        resumeLabel.setVisible(false);
        exitLabel.setVisible(false);
        restartLabel.setVisible(false);
    }
}
