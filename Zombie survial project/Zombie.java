import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;

public class Zombie {

    private double x;
    private double y;

    private final int size = 40;

    private final double speed;

    private boolean active = true;

    private double facingAngle = 0;

    private double animationTime = 0;

    public Zombie(int x, int y, double speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;
    }

    public void update(Player player) {

        double differenceX =
                player.getCentreX() - getCentreX();

        double differenceY =
                player.getCentreY() - getCentreY();

        double distance = Math.sqrt(
                differenceX * differenceX
                        + differenceY * differenceY);

        if (distance == 0) {
            distance = 1;
        }

        facingAngle = Math.atan2(
                differenceY,
                differenceX);

        x += differenceX / distance * speed;
        y += differenceY / distance * speed;

        animationTime += 0.12 * speed;
    }

    public void draw(Graphics g) {

        Graphics2D g2 =
                (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int centreX = getCentreX();
        int centreY = getCentreY();

        AffineTransform oldTransform =
                g2.getTransform();

        g2.translate(centreX, centreY);
        g2.rotate(facingAngle);

        drawShadow(g2);
        drawZombie(g2);

        g2.setTransform(oldTransform);
        g2.dispose();
    }

    private void drawShadow(Graphics2D g2) {

        g2.setColor(new Color(0, 0, 0, 75));

        g2.fillOval(
                -19,
                10,
                38,
                17);
    }

    private void drawZombie(Graphics2D g2) {

        double movement =
                Math.sin(animationTime) * 4;

        int armMovement = (int) movement;
        int legMovement = (int) -movement;

        Color skin =
                new Color(104, 150, 79);

        Color darkSkin =
                new Color(69, 105, 54);

        Color shirt =
                new Color(90, 75, 70);

        Color darkShirt =
                new Color(56, 49, 47);

        // Back leg
        g2.setColor(darkShirt);

        g2.fillRoundRect(
                -11,
                7 + legMovement,
                9,
                20,
                5,
                5);

        // Front leg
        g2.setColor(shirt);

        g2.fillRoundRect(
                2,
                7 - legMovement,
                9,
                20,
                5,
                5);

        // Feet
        g2.setColor(new Color(35, 35, 35));

        g2.fillOval(
                -13,
                21 + legMovement,
                14,
                8);

        g2.fillOval(
                0,
                21 - legMovement,
                14,
                8);

        // Body
        g2.setColor(shirt);

        g2.fillRoundRect(
                -16,
                -12,
                32,
                30,
                10,
                10);

        // Torn shirt areas
        g2.setColor(darkShirt);

        int[] tearX1 = {-16, -8, -2};
        int[] tearY1 = {8, 2, 12};

        g2.fillPolygon(
                tearX1,
                tearY1,
                3);

        int[] tearX2 = {16, 8, 2};
        int[] tearY2 = {5, 12, 15};

        g2.fillPolygon(
                tearX2,
                tearY2,
                3);

        // Blood stains
        g2.setColor(new Color(120, 25, 25));

        g2.fillOval(
                -10,
                -4,
                8,
                10);

        g2.fillOval(
                3,
                5,
                6,
                8);

        // Back arm
        g2.setColor(darkSkin);

        g2.fillRoundRect(
                -1,
                -17 - armMovement,
                28,
                8,
                5,
                5);

        // Front arm
        g2.setColor(skin);

        g2.fillRoundRect(
                -1,
                7 + armMovement,
                29,
                8,
                5,
                5);

        // Hands
        g2.fillOval(
                21,
                -18 - armMovement,
                11,
                11);

        g2.fillOval(
                22,
                6 + armMovement,
                11,
                11);

        // Fingers
        g2.setStroke(new BasicStroke(2));

        g2.drawLine(
                29,
                -15 - armMovement,
                35,
                -18 - armMovement);

        g2.drawLine(
                29,
                -12 - armMovement,
                35,
                -12 - armMovement);

        g2.drawLine(
                30,
                10 + armMovement,
                36,
                8 + armMovement);

        g2.drawLine(
                30,
                13 + armMovement,
                36,
                14 + armMovement);

        // Neck
        g2.setColor(darkSkin);

        g2.fillRoundRect(
                -7,
                -18,
                14,
                12,
                5,
                5);

        // Head
        g2.setColor(skin);

        g2.fillOval(
                -13,
                -27,
                26,
                25);

        // Damaged skin patch
        g2.setColor(darkSkin);

        g2.fillArc(
                -13,
                -27,
                26,
                25,
                90,
                95);

        // Exposed wound
        g2.setColor(new Color(125, 35, 35));

        g2.fillOval(
                -11,
                -24,
                7,
                9);

        // Eyes
        g2.setColor(new Color(230, 40, 30));

        g2.fillOval(
                1,
                -21,
                6,
                5);

        g2.fillOval(
                1,
                -11,
                6,
                5);

        // Eye highlights
        g2.setColor(new Color(255, 190, 120));

        g2.fillOval(
                3,
                -20,
                2,
                2);

        g2.fillOval(
                3,
                -10,
                2,
                2);

        // Mouth
        g2.setColor(new Color(45, 20, 20));

        g2.fillRoundRect(
                7,
                -16,
                5,
                9,
                3,
                3);

        // Teeth
        g2.setColor(new Color(220, 215, 165));

        g2.fillRect(
                8,
                -15,
                3,
                2);

        g2.fillRect(
                8,
                -10,
                3,
                2);

        // Head and body outlines
        g2.setColor(new Color(35, 45, 30));

        g2.setStroke(new BasicStroke(2));

        g2.drawOval(
                -13,
                -27,
                26,
                25);

        g2.drawRoundRect(
                -16,
                -12,
                32,
                30,
                10,
                10);
    }

    public Rectangle getBounds() {

        return new Rectangle(
                (int) x,
                (int) y,
                size,
                size);
    }

    public int getCentreX() {
        return (int) x + size / 2;
    }

    public int getCentreY() {
        return (int) y + size / 2;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }
}