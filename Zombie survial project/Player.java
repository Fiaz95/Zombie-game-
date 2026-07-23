import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;

public class Player {

    private final int startingX;
    private final int startingY;

    private int x;
    private int y;

    private final int width = 40;
    private final int height = 40;

    private final int speed = 4;

    private final KeyHandler keyHandler;

    private final int maximumHealth = 100;
    private int health = maximumHealth;

    private boolean invincible = false;

    private long invincibilityStartTime;

    private final long invincibilityDuration =
            1_000_000_000L;

    public Player(
            int startingX,
            int startingY,
            KeyHandler keyHandler) {

        this.startingX = startingX;
        this.startingY = startingY;

        this.x = startingX;
        this.y = startingY;

        this.keyHandler = keyHandler;
    }

    public void update() {

        int movementX = 0;
        int movementY = 0;

        if (keyHandler.upPressed) {
            movementY -= speed;
        }

        if (keyHandler.downPressed) {
            movementY += speed;
        }

        if (keyHandler.leftPressed) {
            movementX -= speed;
        }

        if (keyHandler.rightPressed) {
            movementX += speed;
        }

        x += movementX;
        y += movementY;

        keepInsideScreen();
        updateInvincibility();
    }

    private void keepInsideScreen() {

        int border = 12;

        if (x < border) {
            x = border;
        }

        if (y < border) {
            y = border;
        }

        if (x + width > GamePanel.SCREEN_WIDTH - border) {
            x = GamePanel.SCREEN_WIDTH - width - border;
        }

        if (y + height > GamePanel.SCREEN_HEIGHT - border) {
            y = GamePanel.SCREEN_HEIGHT - height - border;
        }
    }

    private void updateInvincibility() {

        if (!invincible) {
            return;
        }

        if (System.nanoTime() - invincibilityStartTime
                >= invincibilityDuration) {

            invincible = false;
        }
    }

    public void takeDamage(int damage) {

        if (invincible || health <= 0) {
            return;
        }

        health -= damage;

        if (health < 0) {
            health = 0;
        }

        invincible = true;
        invincibilityStartTime =
                System.nanoTime();
    }

    public void reset() {

        x = startingX;
        y = startingY;

        health = maximumHealth;

        invincible = false;
    }

    public void draw(
            Graphics g,
            int mouseX,
            int mouseY) {

        Graphics2D g2 =
                (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int centreX = getCentreX();
        int centreY = getCentreY();

        double angle = Math.atan2(
                mouseY - centreY,
                mouseX - centreX);

        AffineTransform old =
                g2.getTransform();

        g2.translate(centreX, centreY);
        g2.rotate(angle);

        drawShadow(g2);
        drawPlayer(g2);

        g2.setTransform(old);

        g2.dispose();
    }

    private void drawShadow(Graphics2D g2) {

        g2.setColor(
                new Color(0, 0, 0, 80));

        g2.fillOval(
                -18,
                10,
                38,
                18);
    }

    private void drawPlayer(Graphics2D g2) {

        boolean flash =
                invincible &&
                (System.nanoTime() / 100000000L) % 2 == 0;

        Color jacket;

        if (flash) {
            jacket = new Color(220, 70, 70);
        } else {
            jacket = new Color(55, 95, 130);
        }

        g2.setColor(new Color(50,50,55));

        g2.fillRoundRect(
                -13,
                7,
                10,
                18,
                5,
                5);

        g2.fillRoundRect(
                3,
                7,
                10,
                18,
                5,
                5);

        g2.setColor(new Color(30,30,30));

        g2.fillOval(-14,20,12,8);
        g2.fillOval(2,20,12,8);

        g2.setColor(jacket);

        g2.fillRoundRect(
                -17,
                -12,
                34,
                30,
                10,
                10);

        g2.setColor(
                new Color(75,60,45));

        g2.fillRoundRect(
                -21,
                -10,
                10,
                24,
                5,
                5);
                        // Arms
        g2.setColor(jacket);

        g2.fillRoundRect(
                -4,
                -18,
                24,
                8,
                5,
                5);

        g2.fillRoundRect(
                -4,
                6,
                24,
                8,
                5,
                5);

        // Hands
        g2.setColor(new Color(205, 170, 130));

        g2.fillOval(15, -18, 10, 10);
        g2.fillOval(15, 5, 10, 10);

        // Head
        g2.setColor(new Color(210, 175, 135));

        g2.fillOval(
                -12,
                -24,
                24,
                24);

        // Hair
        g2.setColor(new Color(45, 35, 25));

        g2.fillArc(
                -12,
                -24,
                24,
                18,
                0,
                180);

        // Gun stock
        g2.setColor(new Color(90, 60, 35));

        g2.fillRoundRect(
                10,
                -5,
                15,
                10,
                3,
                3);

        // Gun body
        g2.setColor(new Color(70, 70, 70));

        g2.fillRoundRect(
                22,
                -5,
                24,
                10,
                3,
                3);

        // Barrel
        g2.setColor(new Color(30,30,30));

        g2.fillRoundRect(
                43,
                -2,
                18,
                4,
                2,
                2);

        // Sight
        g2.fillRect(
                30,
                -9,
                4,
                4);

        // Outline
        g2.setColor(Color.BLACK);

        g2.setStroke(new BasicStroke(2));

        g2.drawRoundRect(
                -17,
                -12,
                34,
                30,
                10,
                10);

        g2.drawOval(
                -12,
                -24,
                24,
                24);
    }

    public Rectangle getBounds() {

        return new Rectangle(
                x,
                y,
                width,
                height);
    }

    public int getCentreX() {
        return x + width / 2;
    }

    public int getCentreY() {
        return y + height / 2;
    }

    public int getHealth() {
        return health;
    }

    public int getMaximumHealth() {
        return maximumHealth;
    }

    public boolean isAlive() {
        return health > 0;
    }
}