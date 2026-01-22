import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

// Initializes the game stage, loads assets, and starts the game logic.
public class Main extends Application {
    // JavaFX application start method.
    // Sets up the scene, map, player, and enemy spawning logic.
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Tank 2025");

        // Load tank and wall images
        Image wallImage = new Image("assets/wall.png");
        Image playerImage = new Image("assets/yellowTank1.png");
        Image enemyImage = new Image("assets/whiteTank1.png");
        Image playerImage1 = new Image("assets/yellowTank2.png");
        Image enemyImage1 = new Image("assets/whiteTank2.png");

        // Dimensions for wall tiles and tanks
        final int WALLS_TILE_WIDTH = 16;
        final int WALLS_TILE_HEIGHT = 14;
        final int TANKS_WIDTH = 32;
        final int TANKS_HEIGHT = 32;

        GameMap map = new GameMap();

        Scene scene = new Scene(map.getRoot(), 1000, 600);
        scene.setFill(Color.BLACK);

        // Load the game map and labels
        map.loadMap(wallImage, WALLS_TILE_WIDTH, WALLS_TILE_HEIGHT);
        map.loadLabels();

        // Create and position the player
        Tank player = new Player(playerImage, playerImage1, scene);
        map.playerStartingPoint(player, playerImage, TANKS_WIDTH, TANKS_HEIGHT);
        player.move(map.getRoot(), scene, map.getWalls());

        // Initialize game manager and link it with the player
        GameManager gameManager = new GameManager(map.getRoot(), scene, map.getWalls(), map, TANKS_WIDTH, TANKS_HEIGHT, (Player) player);
        ((Player)player).setGameManager(gameManager);
        // Start enemy spawning based on map's starting points
        gameManager.startEnemySpawing(map.enemyStartingPoint(), scene, TANKS_WIDTH, enemyImage, enemyImage1, TANKS_HEIGHT, map.getRoot(), map.getWalls());

        // Finalize and show the primary stage
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    // Launches the JavaFX application.
    public static void main(String[] args) {
        launch(args);
    }
}
