import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Bullet {

    private double x;
    private double y;
    private final double velocityX;
    private final double velocityY;

    private final int size = 8;
    private final double speed = 10;

    private boolean active = true;

    public Bullet(int startX, int startY, int targetX, int targetY) {

        x = startX;
        y = startY;

        double differenceX = targetX - startX;
        double differenceY = targetY - startY;

        double distance = Math.sqrt(
            differenceX * differenceX +
            differenceY * differenceY
        );

        if (distance == 0) {
            distance = 1;
        }

        velocityX = differenceX / distance * speed;
        velocityY = differenceY / distance * speed;
    }

    public void update() {
        x += velocityX;
        y += velocityY;

        if (
            x < -size ||
            x > GamePanel.SCREEN_WIDTH ||
            y < -size ||
            y > GamePanel.SCREEN_HEIGHT
        ) {
            active = false;
        }
    }

    public void draw(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillOval((int) x, (int) y, size, size);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }
}