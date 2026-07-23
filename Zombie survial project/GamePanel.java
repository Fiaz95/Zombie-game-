import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GamePanel extends JPanel implements Runnable {

    public static final int SCREEN_WIDTH = 960;
    public static final int SCREEN_HEIGHT = 640;

    private Thread gameThread;

    private final KeyHandler keyHandler = new KeyHandler();
    private final Player player =
        new Player(460, 300, keyHandler);

    private final MouseHandler mouseHandler;

    private final ArrayList<Bullet> bullets =
        new ArrayList<>();

    private final ArrayList<Zombie> zombies =
        new ArrayList<>();

    private final Random random = new Random();

    private WaveManager waveManager =
        new WaveManager();

    private final int FPS = 60;

    private long lastShotTime;

    private final long shotCooldown =
        200_000_000L;

    private long lastZombieSpawnTime;

    private final long zombieSpawnCooldown =
        700_000_000L;

    private final long waveBreakDuration =
        3_000_000_000L;

    private int zombiesSpawnedThisWave = 0;

    private int score = 0;

    private boolean gameOver = false;
    private boolean waveComplete = false;

    private long waveCompleteStartTime;

    private boolean restartKeyReleased = true;

    public GamePanel() {
        setPreferredSize(
            new Dimension(
                SCREEN_WIDTH,
                SCREEN_HEIGHT
            )
        );

        setBackground(new Color(45, 90, 45));
        setDoubleBuffered(true);

        addKeyListener(keyHandler);
        setFocusable(true);

        mouseHandler = new MouseHandler(this);
    }

    public void startGameThread() {
        requestFocusInWindow();

        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval =
            1_000_000_000.0 / FPS;

        double delta = 0;

        long lastTime = System.nanoTime();

        while (gameThread != null) {
            long currentTime = System.nanoTime();

            delta +=
                (currentTime - lastTime)
                / drawInterval;

            lastTime = currentTime;

            while (delta >= 1) {
                update();
                repaint();

                delta--;
            }
        }
    }

    private void update() {
        if (gameOver) {
            handleRestart();
            return;
        }

        player.update();

        handleShooting();
        updateBullets();
        updateZombies();

        checkBulletZombieCollisions();
        checkZombiePlayerCollisions();

        if (!player.isAlive()) {
            gameOver = true;
            mouseHandler.shooting = false;
            return;
        }

        updateWaveSystem();
    }

    private void handleShooting() {
        long currentTime = System.nanoTime();

        if (
            mouseHandler.shooting &&
            !waveComplete &&
            currentTime - lastShotTime
                >= shotCooldown
        ) {
            bullets.add(
                new Bullet(
                    player.getCentreX(),
                    player.getCentreY(),
                    mouseHandler.mouseX,
                    mouseHandler.mouseY
                )
            );

            lastShotTime = currentTime;
        }
    }

    private void updateWaveSystem() {
        if (waveComplete) {
            long currentTime = System.nanoTime();

            if (
                currentTime - waveCompleteStartTime
                >= waveBreakDuration
            ) {
                beginNextWave();
            }

            return;
        }

        spawnZombiesForCurrentWave();

        boolean allZombiesSpawned =
            zombiesSpawnedThisWave
            >= waveManager.getZombieCount();

        if (
            allZombiesSpawned &&
            zombies.isEmpty()
        ) {
            waveComplete = true;
            waveCompleteStartTime =
                System.nanoTime();

            bullets.clear();
            mouseHandler.shooting = false;
        }
    }

    private void spawnZombiesForCurrentWave() {
        if (
            zombiesSpawnedThisWave
            >= waveManager.getZombieCount()
        ) {
            return;
        }

        long currentTime = System.nanoTime();

        if (
            currentTime - lastZombieSpawnTime
            >= zombieSpawnCooldown
        ) {
            spawnZombie();

            zombiesSpawnedThisWave++;
            lastZombieSpawnTime = currentTime;
        }
    }

    private void beginNextWave() {
        waveManager.nextWave();

        zombiesSpawnedThisWave = 0;
        waveComplete = false;

        lastZombieSpawnTime =
            System.nanoTime();
    }

    private void spawnZombie() {
        int side = random.nextInt(4);

        int x;
        int y;

        if (side == 0) {
            x = random.nextInt(SCREEN_WIDTH);
            y = -40;
        } else if (side == 1) {
            x = SCREEN_WIDTH;
            y = random.nextInt(SCREEN_HEIGHT);
        } else if (side == 2) {
            x = random.nextInt(SCREEN_WIDTH);
            y = SCREEN_HEIGHT;
        } else {
            x = -40;
            y = random.nextInt(SCREEN_HEIGHT);
        }

        zombies.add(
            new Zombie(
                x,
                y,
                waveManager.getZombieSpeed()
            )
        );
    }

    private void updateBullets() {
        Iterator<Bullet> bulletIterator =
            bullets.iterator();

        while (bulletIterator.hasNext()) {
            Bullet bullet =
                bulletIterator.next();

            bullet.update();

            if (!bullet.isActive()) {
                bulletIterator.remove();
            }
        }
    }

    private void updateZombies() {
        Iterator<Zombie> zombieIterator =
            zombies.iterator();

        while (zombieIterator.hasNext()) {
            Zombie zombie =
                zombieIterator.next();

            zombie.update(player);

            if (!zombie.isActive()) {
                zombieIterator.remove();
            }
        }
    }
        private void checkBulletZombieCollisions() {

        for (Bullet bullet : bullets) {

            for (Zombie zombie : zombies) {

                if (
                        bullet.isActive()
                        && zombie.isActive()
                        && bullet.getBounds().intersects(
                                zombie.getBounds())) {

                    bullet.deactivate();
                    zombie.deactivate();

                    score++;
                }
            }
        }
    }

    private void checkZombiePlayerCollisions() {

        for (Zombie zombie : zombies) {

            if (
                    zombie.isActive()
                    && zombie.getBounds().intersects(
                            player.getBounds())) {

                player.takeDamage(20);
            }
        }
    }

    private void handleRestart() {

        if (!keyHandler.restartPressed) {
            restartKeyReleased = true;
        }

        if (
                keyHandler.restartPressed
                && restartKeyReleased) {

            restartGame();

            restartKeyReleased = false;
        }
    }

    private void restartGame() {

        bullets.clear();
        zombies.clear();

        player.reset();

        score = 0;

        gameOver = false;
        waveComplete = false;

        waveManager = new WaveManager();

        zombiesSpawnedThisWave = 0;

        lastShotTime = 0;
        lastZombieSpawnTime = System.nanoTime();

        mouseHandler.shooting = false;
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        drawBackground(g);

        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        for (Zombie zombie : zombies) {
            zombie.draw(g);
        }

        player.draw(
                g,
                mouseHandler.mouseX,
                mouseHandler.mouseY);

        drawHUD(g);

        if (waveComplete) {
            drawWaveComplete(g);
        }

        if (gameOver) {
            drawGameOver(g);
        }

        g.dispose();
    }

   private void drawBackground(Graphics g) {

    // Main dark grass colour
    g.setColor(new Color(38, 72, 42));
    g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

    // Large patches of slightly different grass
    g.setColor(new Color(43, 82, 47));

    for (int x = 0; x < SCREEN_WIDTH; x += 80) {
        for (int y = 0; y < SCREEN_HEIGHT; y += 80) {

            if ((x / 80 + y / 80) % 2 == 0) {
                g.fillOval(x - 20, y - 20, 110, 90);
            }
        }
    }

    // Small grass blades
    g.setColor(new Color(65, 105, 58));

    for (int x = 15; x < SCREEN_WIDTH; x += 35) {
        for (int y = 20; y < SCREEN_HEIGHT; y += 45) {

            int offset = (x * 7 + y * 3) % 15;

            g.drawLine(
                    x + offset,
                    y,
                    x + offset - 3,
                    y - 7
            );

            g.drawLine(
                    x + offset,
                    y,
                    x + offset + 4,
                    y - 6
            );
        }
    }

    // Dirt path across the centre
    g.setColor(new Color(92, 76, 54));

    g.fillRect(
            0,
            SCREEN_HEIGHT / 2 - 55,
            SCREEN_WIDTH,
            110
    );

    // Uneven edges on the dirt path
    g.setColor(new Color(75, 65, 47));

    for (int x = 0; x < SCREEN_WIDTH; x += 45) {
        int topOffset = (x * 13) % 18;
        int bottomOffset = (x * 9) % 18;

        g.fillOval(
                x,
                SCREEN_HEIGHT / 2 - 65 + topOffset,
                55,
                28
        );

        g.fillOval(
                x,
                SCREEN_HEIGHT / 2 + 37 - bottomOffset,
                55,
                28
        );
    }

    // Small stones on the path
    g.setColor(new Color(125, 112, 87));

    for (int x = 30; x < SCREEN_WIDTH; x += 95) {
        int stoneY =
                SCREEN_HEIGHT / 2 - 35
                        + ((x * 11) % 70);

        g.fillOval(x, stoneY, 10, 6);
        g.fillOval(x + 28, stoneY + 20, 7, 5);
    }

    // Dark border around the map
    g.setColor(new Color(18, 30, 20));

    g.fillRect(0, 0, SCREEN_WIDTH, 12);
    g.fillRect(0, SCREEN_HEIGHT - 12, SCREEN_WIDTH, 12);
    g.fillRect(0, 0, 12, SCREEN_HEIGHT);
    g.fillRect(SCREEN_WIDTH - 12, 0, 12, SCREEN_HEIGHT);
}

    private void drawHUD(Graphics g) {

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        24));

        g.drawString(
                "Score: " + score,
                20,
                35);

        g.drawString(
                "Wave: " + waveManager.getCurrentWave(),
                20,
                70);

        drawHealthBar(g);
    }

    private void drawHealthBar(Graphics g) {

        int barX = 20;
        int barY = 90;

        int barWidth = 200;
        int barHeight = 25;

        double healthPercentage =
                (double) player.getHealth()
                        / player.getMaximumHealth();

        int currentWidth =
                (int) (barWidth * healthPercentage);

        g.setColor(Color.DARK_GRAY);
        g.fillRect(
                barX,
                barY,
                barWidth,
                barHeight);

        g.setColor(Color.RED);
        g.fillRect(
                barX,
                barY,
                currentWidth,
                barHeight);

        g.setColor(Color.WHITE);
        g.drawRect(
                barX,
                barY,
                barWidth,
                barHeight);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        16));

        g.drawString(
                "Health: "
                        + player.getHealth()
                        + "/"
                        + player.getMaximumHealth(),
                barX + 35,
                barY + 18);
    }

    private void drawWaveComplete(Graphics g) {

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        160));

        g.fillRect(
                0,
                0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT);

        g.setColor(Color.YELLOW);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        60));

        String text =
                "WAVE "
                        + waveManager.getCurrentWave()
                        + " COMPLETE";

        int width =
                g.getFontMetrics()
                        .stringWidth(text);

        g.drawString(
                text,
                (SCREEN_WIDTH - width) / 2,
                300);
    }

    private void drawGameOver(Graphics g) {

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        180));

        g.fillRect(
                0,
                0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT);

        g.setColor(Color.RED);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        72));

        String gameOver =
                "GAME OVER";

        int gameWidth =
                g.getFontMetrics()
                        .stringWidth(gameOver);

        g.drawString(
                gameOver,
                (SCREEN_WIDTH - gameWidth) / 2,
                250);

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        30));

        String scoreText =
                "Final Score: "
                        + score;

        int scoreWidth =
                g.getFontMetrics()
                        .stringWidth(scoreText);

        g.drawString(
                scoreText,
                (SCREEN_WIDTH - scoreWidth) / 2,
                320);

        String restart =
                "Press R to Restart";

        int restartWidth =
                g.getFontMetrics()
                        .stringWidth(restart);

        g.drawString(
                restart,
                (SCREEN_WIDTH - restartWidth) / 2,
                380);
    }
}