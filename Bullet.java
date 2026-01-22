import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// Represents a bullet in the game and handles its movement, visual representation and state
public class Bullet {
    public Bullet() {}

    private double x, y;
    private int direction;
    private static final double BULLET_SPEED = 4.0;
    private Image image = new Image("assets/bullet.png");
    private ImageView bulletView;
    private String owner;
    private boolean active = true;

    public Bullet(double x, double y, int direction, String owner) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.owner = owner;
        this.bulletView = new ImageView(image);
        this.bulletView.setX(x);
        this.bulletView.setY(y);
        this.bulletView.setRotate(direction);
    }

    //  Updates the bullet's position based on its direction and speed.
    public void updatePosition() {
        if (!active) return; // Only processes movement if the bullet is marked active.

        double newX = 0, newY = 0;

        if(direction == 270) {
            newX = 0;
            newY = -BULLET_SPEED;
        } else if(direction == 90) {
            newX = 0;
            newY = BULLET_SPEED;
        } else if(direction == 180) {
            newX = -BULLET_SPEED;
            newY = 0;
        }else if(direction == 0){
            newX = BULLET_SPEED;
            newY = 0;
        }
        x += newX;
        y += newY;

        bulletView.setX(x);
        bulletView.setY(y);
    }

    public Image getImage() {
        return image;
    }
    public void setImage(Image image) {
        this.image = image;
    }
    public double getX() {
        return x;
    }
    public void setX(double x) {
        this.x = x;
    }
    public double getY() {
        return y;
    }
    public void setY(double y) {
        this.y = y;
    }
    public int getDirection() {
        return direction;
    }
    public void setDirection(int direction) {
        this.direction = direction;
    }
    public ImageView getBulletView() {
        return bulletView;
    }
    public String getOwner() {
        return owner;
    }
    public void setOwner(String owner) {
        this.owner = owner;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
}
