import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
/**
* Represents the screen shown when the game is ended
* Displays game over message and options
 */
public class GameOverScene {
        private Label gameOverLabel;
        private Label restartLabel;
        private Label exitLabel;
        private Label scoreLabel;
        private Pane root;
        private String score;

        // Constructs a GameOverScene object and initializes all UI components
        public GameOverScene(Pane root, String score) {
            this.root = root;
            this.score = score;

            gameOverLabel = new Label("GAME OVER!");
            gameOverLabel.setStyle("-fx-font-size: 48px; -fx-text-fill: #8c0505;");
            gameOverLabel.setLayoutX(450);
            gameOverLabel.setLayoutY(250);
            gameOverLabel.setAlignment(Pos.CENTER);

            scoreLabel = new Label("Your Score: " + score);
            scoreLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #8c0505;");
            scoreLabel.setLayoutX(500);
            scoreLabel.setLayoutY(320);
            scoreLabel.setAlignment(Pos.CENTER);

            restartLabel = new Label("Press R to restart!");
            restartLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #8c0505;");
            restartLabel.setLayoutX(500);
            restartLabel.setLayoutY(350);
            restartLabel.setAlignment(Pos.CENTER);

            exitLabel = new Label("Press ESC to exit!");
            exitLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #8c0505;");
            exitLabel.setLayoutX(500);
            exitLabel.setLayoutY(380);
            exitLabel.setAlignment(Pos.CENTER);

            gameOverLabel.setVisible(false);
            restartLabel.setVisible(false);
            exitLabel.setVisible(false);
            scoreLabel.setVisible(false);

            root.getChildren().addAll(gameOverLabel, restartLabel, exitLabel, scoreLabel);
        }

        // Shows the game over labels
        public void show() {
            gameOverLabel.setVisible(true);
            restartLabel.setVisible(true);
            exitLabel.setVisible(true);
            scoreLabel.setVisible(true);
        }

        // Hides the game over labels
        public void hide() {
            gameOverLabel.setVisible(false);
            restartLabel.setVisible(false);
            exitLabel.setVisible(false);
            scoreLabel.setVisible(false);
        }
    }

