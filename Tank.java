import javafx.animation.AnimationTimer;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;

import java.util.*;

// Abstract class for Enemy and Player tanks
public abstract class Tank {

    public Tank(){}

    private double  x, y;
    private double  speed;
    private ImageView image;
    private Image image1, image2;

    public abstract void move(Pane root, Scene scene, List<ImageView> walls);
    public abstract void shoot(Scene scene, Pane root);


    public void setSpeed(double speed) {
        this.speed = speed;
    }
    public void setImage1(Image image1) {
        this.image1 = image1;
    }
    public void setImage2(Image image2) {
        this.image2 = image2;
    }
    public Image getImage1() {
        return image1;
    }
    public Image getImage2() {
        return image2;
    }
    public void setX(double x) {
        this.x = x;
    }
    public  void setY(double y) {
        this.y = y;
    }
    public double getSpeed() {
        return speed;
    }
    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }
    public ImageView getImage() {
        return image;
    }
    public void setImage(ImageView image) {
        this.image = image;
    }
}

/**
 *  Represents a player tank in the game.
 *  Controls its movement, shooting behaviour, and collision handling.
 */

class Player extends Tank {
    public Player() {}

    private GameManager gameManager;
    private boolean usingFirstImage = true;
    private AnimationTimer movementTimer;
    private double speed = 3.0;
    private final Set<KeyCode> keysPressed = new HashSet<>();
    private boolean controlsInitialized = false;
    private int currentDirection = 270;

    public Player(Image image1, Image image2, Scene scene) {
        this.setImage1(image1);
        this.setImage2(image2);
        this.setImage(new ImageView(image1));
        initializeControls(scene);
    }

    public AnimationTimer getAnimationTimer() {
        return movementTimer;
    }
    public void setAnimationTimer(AnimationTimer movementTimer) {
        this.movementTimer = movementTimer;
    }

    // Prevents adding duplicate event listeners
    public void initializeControls(Scene scene) {
        if (controlsInitialized) return;

        scene.addEventHandler(KeyEvent.KEY_PRESSED, event -> keysPressed.add(event.getCode()));
        scene.addEventHandler(KeyEvent.KEY_RELEASED, event -> keysPressed.remove(event.getCode()));

        controlsInitialized = true;
    }

    // Handles player movement with collision detection.
    // Prevents movement through walls, enemies, and boundaries.
    public void move(Pane root, Scene scene, List<ImageView> walls) {
        // Prevent multiple timers
        if (movementTimer != null) {
            movementTimer.stop();
            movementTimer = null;
        }
        // Movement and animation logic
            movementTimer = new AnimationTimer() {
            private long lastMoveTime = 0;
            private final long MOVE_INTERVAL = 10_000_000;
            private long lastShotTime = 0;
            private static final long SHOOT_INTERVAL = 400_000_000;
            private long lastFrameSwitchTime = 0;
            private static final long FRAME_SWITCH_INTERVAL = 200_000_000L;

            @Override
            public void handle(long now) {
                // Don't move if game is paused or game over
                if (!gameManager.getGameState().equals(GameState.RUNNING)) {
                    return;
                }
                if (now - lastMoveTime < MOVE_INTERVAL) return;

                double newX = getX();
                double newY = getY();
                boolean moved = false;

                // Handle movement keys and direction
                if (keysPressed.contains(KeyCode.UP)) {
                    newY -= getSpeed();
                    getImage().setRotate(0);
                    setCurrentDirection(270);
                    moved = true;
                } else if (keysPressed.contains(KeyCode.DOWN)) {
                    newY += getSpeed();
                    getImage().setRotate(180);
                    setCurrentDirection(90);
                    moved = true;
                } else if (keysPressed.contains(KeyCode.LEFT)) {
                    newX -= getSpeed();
                    getImage().setRotate(270);
                    setCurrentDirection(180);
                    moved = true;
                } else if (keysPressed.contains(KeyCode.RIGHT)) {
                    newX += getSpeed();
                    getImage().setRotate(90);
                    setCurrentDirection(0);
                    moved = true;
                }

                if (moved) {
                    // Switch tank image every 200ms
                    if (now - lastFrameSwitchTime > FRAME_SWITCH_INTERVAL) {
                        usingFirstImage = !usingFirstImage;
                        getImage().setImage(usingFirstImage ? getImage1() : getImage2());
                        lastFrameSwitchTime = now;
                    }
                    double width = getImage().getBoundsInLocal().getWidth();
                    double height = getImage().getBoundsInLocal().getHeight();

                    // Map boundaries
                    final double WORLD_WIDTH = 1200;
                    final double WORLD_HEIGHT = 800;

                    // Keep player within bounds
                    if (newX < 0) newX = 0;
                    if (newY < 0) newY = 0;
                    if (newX + width > WORLD_WIDTH) newX = WORLD_WIDTH - width;
                    if (newY + height > WORLD_HEIGHT) newY = WORLD_HEIGHT - height;

                    Bounds bounds = new BoundingBox(newX, newY,  width, height);
                    boolean collision = false;

                    // Check for wall collisions
                    for (ImageView wall : walls) {
                        if (bounds.intersects(wall.getBoundsInParent())) {
                            collision = true;
                            break;
                        }
                    }

                    // Check for enemy collisions
                    for (Enemy enemy : gameManager.getEnemies()) {
                        if (bounds.intersects(enemy.getImage().getBoundsInParent())) {
                            collision = true;
                            break;
                        }
                    }

                    // Move if no collisions
                    if (!collision) {
                        setX(newX);
                        setY(newY);
                        getImage().setX(newX);
                        getImage().setY(newY);
                    }
                    lastMoveTime = now;
                }
                if (getImage().isVisible() && keysPressed.contains(KeyCode.X)  && now - lastShotTime >= SHOOT_INTERVAL) {
                    shoot(scene, root);
                    lastShotTime = now;
                }
            }
        };
        movementTimer.start();
    }
/**
   * Fires a bullet in the current facing direction.
   * Bullet is positioned at the center of the tank.
 */
    public void shoot(Scene scene, Pane root){
        double bulletX = getX() + (getImage().getBoundsInLocal().getWidth() / 2);
        double bulletY = getY() + (getImage().getBoundsInLocal().getHeight() / 2);

        // Create bullet with player as owner
        Bullet bullet = new Bullet(bulletX, bulletY, currentDirection, "player");


        if (gameManager != null) {
            gameManager.addBullet(bullet, root);
        }
    }
    public int getCurrentDirection() {
        return currentDirection;
    }

    public void setCurrentDirection(int currentDirection) {
        this.currentDirection = currentDirection;
    }

    public void setGameManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public void setSpeed(double speed) {
        this.speed = speed;
    }
}

// Represents an enemy tank in the game.
// Controls its movement, shooting behaviour, and collision handling.
class Enemy extends Tank {
    public Enemy(){}
    public Enemy(Image image1, Image image2) {
        this.setImage1(image1);
        this.setImage2(image2);
        this.setImage(new ImageView(image1));
    }
    private double speed = 2.0;
    private long now;
    private boolean usingFirstImage = true;


    private long lastDirectionChange = 0;
    private final long DIRECTION_CHANGE_INTERVAL = 3_000_000_000L;

    private AnimationTimer MoveTimer;
    private long lastMoveTime = 0;
    private static final long MOVE_INTERVAL = 4_000_000_000L;

    private AnimationTimer shootTimer;
    private long lastShotTime = 0;
    private static final long SHOOT_INTERVAL = 2_000_000_000L;

    private long lastFrameSwitchTime = 0;
    private static final long FRAME_SWITCH_INTERVAL = 200_000_000L;


    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public void setNow(long now) {
        this.now = now;
    }
    public long getNow() {
        return now;
    }
    // Direction of movement
    enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private Direction currentDirection = Direction.values()[new Random().nextInt(Direction.values().length)];

    public AnimationTimer getMoveTimer() {return MoveTimer;}
    public AnimationTimer getShootTimer(){return shootTimer;}

    private GameManager gameManager;
    public void setGameManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    // Starts enemy movement using an AnimationTimer.
    // Movement direction and animation frame switch handled by time intervals.
    public void startMoving(Pane root, Scene scene, List<ImageView> walls){
        // Prevent multiple timers
        if (MoveTimer != null) {
            MoveTimer.stop();
        }
        MoveTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                setNow(now);
                // Don't move if game is paused or game over
                if (!gameManager.getGameState().equals(GameState.RUNNING)) return;

                if (lastDirectionChange == 0) {
                    lastDirectionChange = now;
                }

                if (now - lastMoveTime > MOVE_INTERVAL) {
                    changeDirection();
                    lastMoveTime = now;
                }
                    move(root, scene, walls);
                // Switch tank image every 200ms
                if (now - lastFrameSwitchTime > FRAME_SWITCH_INTERVAL) {
                    usingFirstImage = !usingFirstImage;
                    getImage().setImage(usingFirstImage ? getImage1() : getImage2());
                    lastFrameSwitchTime = now;
                }

            }
        };
        MoveTimer.start();
    }

    // Starts the enemy shooting logic with a time-based interval.
    public void startShooting(Scene scene, Pane root) {
        if (shootTimer != null) {
            shootTimer.stop();
        }
        shootTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!gameManager.getGameState().equals(GameState.RUNNING)) return;

                if (now - lastShotTime >= SHOOT_INTERVAL) {
                    shoot(scene, root);
                    lastShotTime = now;
                }
            }
        };
        shootTimer.start();
    }

    // Changes current direction to a different random direction.
    // Prevents getting stuck
    private void changeDirection(){
        Direction newDirection;
        do {
            newDirection = Direction.values()[new Random().nextInt(Direction.values().length)];
        } while (newDirection == currentDirection);
        currentDirection = newDirection;
        lastDirectionChange = getNow();

    }

    // Handles enemy movement with collision detection.
    // Prevents movement through walls, other enemies, and boundaries.
    public void move(Pane root, Scene scene, List<ImageView> walls) {

        if(getNow() - lastDirectionChange > DIRECTION_CHANGE_INTERVAL){
            changeDirection();
        }
        Direction chosen = currentDirection;
        double newX = this.getX();
        double newY = this.getY();
        if(chosen == Direction.LEFT){
            newX -= getSpeed();
            this.getImage().setRotate(180);
        }
        if(chosen == Direction.RIGHT){
            newX += getSpeed();
            this.getImage().setRotate(0);
        }
        if(chosen == Direction.UP){
            newY -= getSpeed();
            this.getImage().setRotate(270);
        }
        if(chosen == Direction.DOWN){
            newY += getSpeed();
            this.getImage().setRotate(90);
        }
        double width = getImage().getBoundsInParent().getWidth();
        double height = getImage().getBoundsInParent().getHeight();

        // Map boundaries
        final double WORLD_WIDTH = 1200;
        final double WORLD_HEIGHT = 800;

        if (newX < 0 || newY < 0 ||
                newX + width > WORLD_WIDTH ||
                newY + height > WORLD_HEIGHT) {
            changeDirection();
            setNow(now);
            return;
        }

        Bounds bounds = new BoundingBox(newX, newY,  width, height);
        boolean collision = false;

        // Check for wall collisions
        for (ImageView wall : walls){
            if (bounds.intersects(wall.getBoundsInParent())) {
                collision = true;
                break;
            }
        }

        // Check collisions with other enemies
        for (Enemy other : gameManager.getEnemies()) {
            if (other != this && bounds.intersects(other.getImage().getBoundsInParent())) {
                collision = true;
                break;
            }
        }

        // Check for player collisions
        if (bounds.intersects(gameManager.getPlayer().getImage().getBoundsInParent())) {
            collision = true;
        }

        // Move if no collisions
        if(!collision){
            setX(newX);
            setY(newY);
            this.getImage().setX(newX);
            this.getImage().setY(newY);
        } else{
            // Change direction if there is collision
            changeDirection();
            lastDirectionChange = getNow();
        }
    }

    // Fires a bullet in the current facing direction.
    // Bullet is positioned at the center of the tank.
    public void shoot(Scene scene, Pane root){
        double bulletX = getX() + (getImage().getBoundsInLocal().getWidth() / 2);
        double bulletY = getY() + (getImage().getBoundsInLocal().getHeight() / 2);
        int rotation = (int) getImage().getRotate();

        Bullet bullet = new Bullet(bulletX, bulletY, rotation, "enemy");

        if (gameManager != null) {
            gameManager.addBullet(bullet, root);
        }
    }

}
