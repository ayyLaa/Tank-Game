import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.awt.*;
import java.util.*;
import java.util.List;
/**
 * Manages the core game logic, including game loop, player and enemy behavior, collision detection,
 * camera control, game state transitions (pause, resume, game over), and respawn mechanisms.
 */
public class GameManager {

    // Camera offset tracking
    private double cameraOffsetX = 0;
    private double cameraOffsetY = 0;

    // Initializes the game manager and starts the game loop.
    public GameManager(Pane root, Scene scene, List<ImageView> walls, GameMap map, int tankTileWidth, int tankTileHeight, Player player) {
        map.setScoreLabel(Integer.toString(getScore()));
        map.setLivesLabel(Integer.toString(getLives()));
        startGameLoop(root, scene,  walls, map, tankTileWidth, tankTileHeight);
        this.player = player;
        this.gameMap = map;
    }
    private String gameState = GameState.RUNNING;
    private Player player;
    private AnimationTimer gameLoop;
    private Timeline spawnTimeline;
    private List<AnimationTimer> enemyMoveAnimationTimers = new ArrayList<>();
    private List<AnimationTimer> enemyShootAnimationTimers = new ArrayList<>();
    private Timeline respawnTimer;
    private PauseScene pauseScene;
    private GameOverScene gameOverScene;
    private GameMap gameMap;
    private int score = 0;
    private int lives = 3;
    private List<Enemy> enemies = new ArrayList<>();
    private List<Bullet> bullets = new ArrayList<>();
    private EventHandler<KeyEvent> pauseEventHandler;
    private EventHandler<KeyEvent> gameOverEventHandler;
    private static final int MAX_ENEMIES = 10;


    public double getCameraOffsetX() { return cameraOffsetX; }
    public double getCameraOffsetY() { return cameraOffsetY; }

    // Convert world coordinates to screen coordinates
    public double worldToScreenX(double worldX) {
        return worldX + cameraOffsetX;
    }

    public double worldToScreenY(double worldY) {
        return worldY + cameraOffsetY;
    }

    // Convert screen coordinates to world coordinates
    public double screenToWorldX(double screenX) {
        return screenX - cameraOffsetX;
    }

    public double screenToWorldY(double screenY) {
        return screenY - cameraOffsetY;
    }

    public int getScore() {
        return score;
    }
    public void setScore(int score) {
        this.score = score;
    }
    public int getLives() {
        return lives;
    }
    public void setLives(int lives) {
        this.lives = lives;
    }
    public List<Enemy> getEnemies() {
        return enemies;
    }
    public void setEnemies(List<Enemy> enemies) {
        this.enemies = enemies;
    }
    public void setGameMap(GameMap map) {
        this.gameMap = map;
    }
    public GameMap getGameMap() {
        return gameMap;
    }
    public String getGameState() {
        return gameState;
    }
    public void setGameLoop(AnimationTimer gameLoop) {
        this.gameLoop = gameLoop;
    }
    public void setSpawnTimeline(Timeline spawnTimeline) {
        this.spawnTimeline = spawnTimeline;
    }
    public void setEnemyMoveAnimationTimers(List<AnimationTimer> enemyMoveAnimationTimers){
        this.enemyMoveAnimationTimers = enemyMoveAnimationTimers;
    }
    public void setEnemyShootAnimationTimers(List<AnimationTimer> enemyShootAnimationTimers){
        this.enemyShootAnimationTimers = enemyShootAnimationTimers;
    }
    public AnimationTimer getGameLoop() {
        return gameLoop;
    }
    public Timeline getSpawnTimeline() {
        return spawnTimeline;
    }
    public List<AnimationTimer> getEnemyMoveAnimationTimers(){
        return enemyMoveAnimationTimers;
    }
    public List<AnimationTimer> getEnemyShootAnimationTimers(){
        return enemyShootAnimationTimers;
    }
    public void setPlayer(Player player) {
        this.player = player;
    }
    public Player getPlayer() {
        return player;
    }

    // Starts the game loop using AnimationTimer.
    // Handles bullet updates, collisions, and camera logic each frame.
    private void startGameLoop(Pane root, Scene scene, List<ImageView> walls, GameMap map, int tankTileWidth, int tankTileHeight) {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateBullets();
                checkCollision(root, walls, scene, map, tankTileWidth, tankTileHeight);
                cleanBullets(root);
                updateCamera(root, scene);
                pause(scene, root, tankTileWidth, tankTileHeight);
            }
        };
        gameLoop.start();
    }

    // Updates the camera position to follow the player, while clamping it within map bounds.
    private void updateCamera(Pane worldPane, Scene scene) {
        if (player == null) return;

        // Player position
        double playerX = player.getX();
        double playerY = player.getY();

        double mapWidth = 1200;
        double mapHeight = 800;

        double screenWidth = scene.getWidth();
        double screenHeight = scene.getHeight();

        // Calculate camera position (center on the player)
        double offsetX = screenWidth / 2.0 - playerX;
        double offsetY = screenHeight / 2.0 - playerY;

        double minOffsetX = screenWidth - mapWidth;
        double maxOffsetX = 0;
        double minOffsetY = screenHeight - mapHeight;
        double maxOffsetY = 0;

        // Keep camera position within limits
        offsetX = clamp(offsetX, minOffsetX, maxOffsetX);
        offsetY = clamp(offsetY, minOffsetY, maxOffsetY);

        // Store camera offset for coordinate conversion
        cameraOffsetX = offsetX;
        cameraOffsetY = offsetY;

        worldPane.setTranslateX(offsetX);
        worldPane.setTranslateY(offsetY);

        gameMap.getScoreLabel().setTranslateX(-offsetX);
        gameMap.getScoreLabel().setTranslateY(-offsetY);
        gameMap.getLivesLabel().setTranslateX(-offsetX);
        gameMap.getLivesLabel().setTranslateY(-offsetY);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    // Handles pause functionality based on current game state
    private void pause(Scene scene, Pane root, int tankTileWidth, int tankTileHeight) {
        if (pauseEventHandler != null) {
            scene.removeEventHandler(KeyEvent.KEY_PRESSED, pauseEventHandler);
        }
        pauseScene = new PauseScene(root);
       pauseEventHandler =  event -> {
            if (event.getCode() == KeyCode.P &&  !gameState.equals(GameState.GAME_OVER)) {
                if (gameState.equals(GameState.RUNNING)) {
                    pauseGame(pauseScene);
                } else if (gameState.equals(GameState.PAUSED)){
                    resumeGame(pauseScene);
                }
            }
            if (event.getCode() == KeyCode.ESCAPE && gameState.equals(GameState.PAUSED)) {
                System.exit(0);
            }
            if (event.getCode() == KeyCode.R && gameState.equals(GameState.PAUSED)) {
                restartGame(scene, root, tankTileWidth, tankTileHeight);
            }
        };
        scene.addEventHandler(KeyEvent.KEY_PRESSED, pauseEventHandler);
    }

    // Stops all active timers, displays game over screen, and sets up
    // event handling for restart (R) and exit (ESC) commands.
    public void gameOver(Scene scene, Pane root, String score, int tankTileWidth, int tankTileHeight) {
        if(gameOverEventHandler != null) {
            scene.removeEventHandler(KeyEvent.KEY_PRESSED, gameOverEventHandler);
        }
        gameOverScene = new GameOverScene(root, score);
        if(gameState.equals(GameState.RUNNING)) {
            gameState = GameState.GAME_OVER;
            gameLoop.stop();
            if (spawnTimeline != null) spawnTimeline.pause();
            for (AnimationTimer mt : enemyMoveAnimationTimers) {
                if (mt != null) mt.stop();
            }
            for (AnimationTimer st : enemyShootAnimationTimers){
                if(st != null) st.stop();
            }
            gameOverScene.show();
            gameOverEventHandler = event -> {
                if(event.getCode() == KeyCode.ESCAPE && gameState.equals(GameState.GAME_OVER)) {
                    System.exit(0);
                }
                if (event.getCode() == KeyCode.R){
                    restartGame(scene, root, tankTileWidth, tankTileHeight);
                }
            };
        }
        scene.addEventHandler(KeyEvent.KEY_PRESSED, gameOverEventHandler);
    }

    // Completely resets the game to the initial state
    public void restartGame(Scene scene, Pane root, int tankTileWidth, int tankTileHeight) {
        if (gameState.equals(GameState.GAME_OVER) || gameState.equals(GameState.PAUSED)) {
            gameState = GameState.RUNNING;
            // Stop all existing timers first
            if (gameLoop != null) gameLoop.stop();
            if (spawnTimeline != null) spawnTimeline.stop();

            // Clear and stop all enemy timers
            for (AnimationTimer timer : enemyMoveAnimationTimers) {
                if (timer != null) timer.stop();
            }
            for (AnimationTimer timer : enemyShootAnimationTimers) {
                if (timer != null) timer.stop();
            }
            if(player.getAnimationTimer() != null) {
                player.getAnimationTimer().stop();
                player.setAnimationTimer(null);
            }
            // Remove all visual elements and clear collections
            for (Bullet b : bullets) {
                root.getChildren().remove(b.getBulletView());
            }
            for (Enemy e : enemies) {
                root.getChildren().remove(e.getImage());
            }
            enemies.clear();
            bullets.clear();
            // Reset player to starting position
            Point start = gameMap.playerStartingPoints();
            double startX = start.x * tankTileWidth;
            double startY = start.y * tankTileHeight;
            player.setX(startX);
            player.setY(startY);
            player.getImage().setX(startX);
            player.getImage().setY(startY);
            player.getImage().setVisible(true);
            player.getImage().setRotate(0);
            player.setCurrentDirection(270);
            player.move(root, scene, gameMap.getWalls());

            enemyMoveAnimationTimers.clear();
            enemyShootAnimationTimers.clear();
            startEnemySpawing(gameMap.enemyStartingPoint(), scene, tankTileWidth, new Image("assets/whiteTank1.png"), new Image("assets/whiteTank2.png"), tankTileHeight, root, gameMap.getWalls());
            score = 0;
            lives = 3;
            gameMap.setScoreLabel("0");
            gameMap.setLivesLabel("3");
            if (gameOverScene != null) gameOverScene.hide();
            if (pauseScene != null) pauseScene.hide();
            gameLoop.start();
        }
    }

    // Pauses all game systems
    public void pauseGame(PauseScene pauseScene) {
        if (gameState.equals(GameState.RUNNING)) {
            gameState = GameState.PAUSED;
            gameLoop.stop();
            if (spawnTimeline != null) spawnTimeline.pause();
            for (AnimationTimer mt : enemyMoveAnimationTimers) {
                if (mt != null) mt.stop();
            }
            for (AnimationTimer st : enemyShootAnimationTimers){
                if(st != null) st.stop();
            }
            pauseScene.show(); // Display pause screen
        }
    }

    // Resumes all paused game systems
    public void resumeGame(PauseScene pauseScene) {
        if (gameState.equals(GameState.PAUSED)) {
            gameState = GameState.RUNNING;
            gameLoop.start();
            if (spawnTimeline != null) spawnTimeline.play();
            for (AnimationTimer mt : enemyMoveAnimationTimers){
                if(mt != null) mt.start();
            }
            for (AnimationTimer st : enemyShootAnimationTimers) {
                if(st != null) st.start();
            }
            pauseScene.hide();
        }
    }

    // Adds a bullet to the game and active bullet lists.
    public void addBullet(Bullet bullet, Pane root){
        bullets.add(bullet);
        root.getChildren().add(bullet.getBulletView());
    }

    // Removes inactive bullets from the game.
    private void cleanBullets(Pane root) {
        Iterator<Bullet> it = bullets.iterator();
        while(it.hasNext()) {
            Bullet bullet = it.next();
            if(!bullet.isActive()) {
                root.getChildren().remove(bullet.getBulletView());
                it.remove();
            }
        }
    }

    // Updates all active bullet positions.
    private void updateBullets() {
        for (Bullet bullet : bullets) {
            bullet.updatePosition();
        }
    }

    // Creates a small explosion visual effect used for bullet destruction
    private void smallExplosionEffect(Pane root, double x, double y) {
        Image smallExplosionImage = new Image("assets/smallExplosion.png");
        ImageView smallExplosion = new ImageView(smallExplosionImage);
        smallExplosion.setX(x);
        smallExplosion.setY(y);
        root.getChildren().add(smallExplosion);
        Timeline explosionTimeline = new Timeline(
                new KeyFrame(Duration.millis(500), e ->
                        root.getChildren().remove(smallExplosion))
        );
        explosionTimeline.play();
    }

    // Creates a large explosion visual effect for tank destruction.
    private void explosionEffect(Pane root, double x, double y) {
        Image explosionImage = new Image("assets/explosion.png");
        ImageView explosion = new ImageView(explosionImage);
        explosion.setX(x);
        explosion.setY(y);
        root.getChildren().add(explosion);
        Timeline explosionTimeline = new Timeline(
                new KeyFrame(Duration.millis(500), e ->
                        root.getChildren().remove(explosion))
        );
        explosionTimeline.play();
    }

    // Checks collision between bullets and walls.
    private void bulletWallCollision(Bullet bullet, Pane root, List<ImageView> walls) {
        for(ImageView wall : walls) {
            if(bullet.getBulletView().getBoundsInParent().intersects(wall.getBoundsInParent())) {
                bullet.setActive(false);
                smallExplosionEffect(root, bullet.getX(), bullet.getY());
            }
        }
    }

    // Checks collision between player bullets and enemies.
    private void playerBulletEnemyCollision(Bullet bullet, Pane root, GameMap map){
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while(enemyIterator.hasNext()) {
            Enemy enemy = enemyIterator.next();

            // Prevent multiple hits on dead enemy
            if(!enemy.getImage().isVisible()){
                continue;
            }

            if(bullet.getBulletView().getBoundsInParent().intersects(enemy.getImage().getBoundsInParent())) {
                bullet.setActive(false);

                // Stop enemy timers
                if (enemy.getMoveTimer() != null) {
                    enemy.getMoveTimer().stop();
                }
                if (enemy.getShootTimer() != null) {
                    enemy.getShootTimer().stop();
                }
                explosionEffect(root, enemy.getX(), enemy.getY());
                root.getChildren().remove(enemy.getImage());
                enemyIterator.remove(); // Remove dead enemy from the game
                setScore(getScore() + 1); // Update score
                map.setScoreLabel(Integer.toString(getScore()));
                break;
            }
        }
    }

    // Checks collision between enemy bullets and playe.
    private void enemyBulletPlayerCollision(Bullet bullet, Pane root, GameMap map, int tankTileWidth, int tankTileHeight, Scene scene){
        // Prevent multiple hits on dead player
        if(!player.getImage().isVisible()){
            return;
        }
        if(bullet.getBulletView().getBoundsInParent().intersects(
                player.getImage().getBoundsInParent()
        )){
            bullet.setActive(false);
            setLives(getLives() - 1);
            explosionEffect(root, player.getX(), player.getY());
            map.setLivesLabel(Integer.toString(getLives()));
            if(getLives() > 0) {
                respawnPlayer(map, tankTileWidth, tankTileHeight, scene);
            } else{
                gameOver(scene, root, Integer.toString(getScore()), tankTileWidth, tankTileHeight);
            }
        }
    }

    // Handles player respawn after being hit
    private void respawnPlayer(GameMap map, int tankTileWidth, int tankTileHeight, Scene scene){
        if(respawnTimer != null) {
            respawnTimer.stop();
        }
        if(player.getAnimationTimer() != null) {
            player.getAnimationTimer().stop();
            player.setAnimationTimer(null);
        }
        player.getImage().setVisible(false);

        // Wait 2 seconds to reposition the player
        respawnTimer = new Timeline(
                new KeyFrame(Duration.seconds(2), e -> {
                    // Reset player to starting position
                    Point start = map.playerStartingPoints();
                    double startX = start.x * tankTileWidth;
                    double startY = start.y * tankTileHeight;
                    player.setX(startX);
                    player.setY(startY);
                    player.getImage().setX(startX);
                    player.getImage().setY(startY);
                    player.getImage().setRotate(0);
                    player.getImage().setVisible(true);
                    player.move(map.getRoot(), scene, gameMap.getWalls());
                })
        );
        respawnTimer.setCycleCount(1);
        respawnTimer.play();
    }


    // Check all collision types
    private void checkCollision( Pane root, List<ImageView> walls, Scene scene, GameMap map, int tankTileWidth, int tankTileHeight) {

        final double WORLD_WIDTH = 1200;
        final double WORLD_HEIGHT = 800;

        for(Bullet b : bullets) {
            if(!b.isActive()) continue;

            bulletWallCollision(b, root, walls);
            if(b.getOwner().equals("player")) {
                playerBulletEnemyCollision(b, root, map);
            } else if (b.getOwner().equals("enemy")) {
                enemyBulletPlayerCollision(b, root, map, tankTileWidth, tankTileHeight, scene);
            }

            // Check map boundaries
            if (b.getX() < 0 || b.getX() > WORLD_WIDTH ||
                    b.getY() < 0 || b.getY() > WORLD_HEIGHT) {
                b.setActive(false);
            }
        }
    }

    // Checks if a tile position is blocked by walls, enemies, or the player
    boolean isBlocked(double x, double y, List<ImageView> walls, List<Enemy> enemies,  int tileWidth, int tileHeight){
        double newX = x * tileWidth;
        double newY = y * tileHeight;
        Bounds bounds = new BoundingBox(newX, newY, (double)tileWidth, (double)tileHeight);
        for (ImageView wall : walls) {
            if(bounds.intersects(wall.getBoundsInParent())){
                return true;
            }
        }
        for (Enemy enemy : enemies) {
            if(bounds.intersects(enemy.getImage().getBoundsInParent())){
                return true;
            }
        }
        if(bounds.intersects(player.getImage().getBoundsInParent())){
            return true;
        }
        return false;
    }

    // Spawn a new enemy at the specified location if not blocked in some intervals .
    public void startEnemySpawing(Point location, Scene scene, int tileWidth, Image image1, Image image2, int tileHeight, Pane root, List<ImageView> walls){
        spawnTimeline = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> spawnEnemy(location, scene, tileWidth, image1, image2, tileHeight, root, walls))
        );
        spawnTimeline.setCycleCount(Timeline.INDEFINITE);
        spawnTimeline.play();
    }
    public void spawnEnemy(Point location, Scene scene, int tileWidth, Image image1, Image image2, int tileHeight, Pane root, List<ImageView> walls) {

        if (enemies.size() >= MAX_ENEMIES) {
            return; // Don't spawn more than allowed
        }

        double x = location.x;
        double y = location.y;

        if(!isBlocked(x, y, walls, enemies, tileWidth, tileHeight)){
            Enemy enemy = new Enemy(image1, image2);
            double posX = x * tileWidth;
            double posY = y * tileHeight;
            enemy.setX(posX);
            enemy.setY(posY);
            enemy.getImage().setX(posX);
            enemy.getImage().setY(posY);
            root.getChildren().add(enemy.getImage());
            enemies.add(enemy);
            enemy.setGameManager(this);
            enemy.startMoving(root, scene, walls);
            enemyMoveAnimationTimers.add(enemy.getMoveTimer());
            enemy.startShooting(scene, root);
            enemyShootAnimationTimers.add(enemy.getShootTimer());
        }
    }
}
