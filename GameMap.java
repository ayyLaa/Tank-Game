import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
/**
* Represents the game map, including layout, walls, and UI elements.
* Handles initialization of the scene, player/enemy spawn points, and map design.
 */
public class GameMap {
    final int SCENE_WIDTH = 1200;
    final int SCENE_HEIGHT = 800;
    private Label scoreLabel = new Label();
    private Label livesLabel = new Label();

    public Label getScoreLabel() {
        return scoreLabel;
    }
    public Label getLivesLabel() {
        return livesLabel;
    }
    public void setScoreLabel(String score) {
        scoreLabel.setText("Score: " + score);
    }
    public void setLivesLabel(String lives) {
        livesLabel.setText("Lives: " + lives);
    }
    private Pane root = new Pane();
    private List<ImageView> walls = new ArrayList<>();

    // Adds styled score and lives labels to the game UI.
    public void loadLabels(){
        scoreLabel.setLayoutX(20);
        scoreLabel.setLayoutY(15);
        scoreLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 20");
        livesLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 20");
        livesLabel.setLayoutX(20);
        livesLabel.setLayoutY(40);
        root.getChildren().addAll(scoreLabel, livesLabel);
    }

    // Creates a vertical wall column and optionally mirrors it on the right.
    private void createVerticalWallColumn(int col, int startRow, int length, Image wallImage,
                                          int wallTileWidth, int wallTileHeight, boolean mirror) {
        final int TOTAL_COLS = SCENE_WIDTH / wallTileWidth;

        for (int i = 0; i < length; i++) {
            int row = startRow + i;

            // Left side wall
            ImageView leftWall = new ImageView(wallImage);
            leftWall.setX(col * wallTileWidth);
            leftWall.setY(row * wallTileHeight);
            root.getChildren().add(leftWall);
            walls.add(leftWall);

            // Mirror on right side
            if (mirror) {
                int mirrorCol = TOTAL_COLS - col - 1;
                ImageView rightWall = new ImageView(wallImage);
                rightWall.setX(mirrorCol * wallTileWidth);
                rightWall.setY(row * wallTileHeight);
                root.getChildren().add(rightWall);
                walls.add(rightWall);
            }
        }
    }

    // Creates a horizontal wall row and optionally mirrors it far down the screen.
    private void createHorizontalWallRow(int startCol, int endCol, int row, Image wallImage,
                                         int wallTileWidth, int wallTileHeight, boolean mirror) {
        for (int col = startCol; col <= endCol; col++) {
            ImageView wall = new ImageView(wallImage);
            wall.setX(col * wallTileWidth);
            wall.setY(row * wallTileHeight);
            root.getChildren().add(wall);
            walls.add(wall);
            if (mirror) {
                ImageView mirrorWall = new ImageView(wallImage);
                mirrorWall.setX(col * wallTileWidth);
                mirrorWall.setY((row + 30) * wallTileHeight);
                root.getChildren().add(mirrorWall);
                walls.add(mirrorWall);

            }
        }
    }

    // Builds the map layout using specified wall image and dimensions.
    // Includes outer walls, mid-level symmetry, and special patterns.
    public void loadMap(Image wallImage, int wallTileWidth, int wallTileHeight){

        createVerticalWallColumn(5, 18, 25, wallImage, wallTileWidth, wallTileHeight, true);
        createVerticalWallColumn(15, 23, 16, wallImage, wallTileWidth, wallTileHeight, true);
        createVerticalWallColumn(6, 18, 25, wallImage, wallTileWidth, wallTileHeight, true);
        createHorizontalWallRow(18, 55, 15, wallImage, wallTileWidth, wallTileHeight, true);
        createHorizontalWallRow(30, 45, 30, wallImage, wallTileWidth, wallTileHeight,false);

        // Border walls
        for(int x = 0; x < SCENE_WIDTH; x += wallTileWidth) {
            // Top wall
            ImageView topWall = new ImageView(wallImage);
            topWall.setX(x);
            topWall.setY(0);
            root.getChildren().add(topWall);
            walls.add(topWall);

            // Bottom wall
            ImageView bottomWall = new ImageView(wallImage);
            bottomWall.setX(x);
            bottomWall.setY(SCENE_HEIGHT - wallTileHeight);
            root.getChildren().add(bottomWall);
            walls.add(bottomWall);
        }

        for (int y = 0; y < SCENE_HEIGHT; y += wallTileHeight) {
            // Left wall
            ImageView leftWall = new ImageView(wallImage);
            leftWall.setX(0);
            leftWall.setY(y);
            root.getChildren().add(leftWall);
            walls.add(leftWall);

            // Right wall
            ImageView rightWall = new ImageView(wallImage);
            rightWall.setX(SCENE_WIDTH - wallTileHeight);
            rightWall.setY(y);
            root.getChildren().add(rightWall);
            walls.add(rightWall);
        }
        root.setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));
    }

    // Places player tank on its initial position on the map
    public void playerStartingPoint(Tank tank, Image playerImage, int tankTileWidth, int tankTileHeight) {
        ImageView player = new ImageView(playerImage);
        tank.setImage(player);
        tank.setX(20 * tankTileWidth);
        tank.setY(22 * tankTileHeight);
        player.setX(20 * tankTileWidth);
        player.setY(22 * tankTileHeight);
        root.getChildren().add(player);
    }

    // Player's starting coordinates
    public Point playerStartingPoints(){
        return new Point(20, 22);
    }
    // Enemy spawn point
    public Point enemyStartingPoint(){
        return new Point(1,1);
    }
    public Pane getRoot() {
        return root;
    }
    public List<ImageView> getWalls() {
        return walls;
    }
    public void setWalls(List<ImageView> walls) {
        this.walls = walls;
    }
    public void setRoot(Pane root) {
        this.root = root;
    }
}
