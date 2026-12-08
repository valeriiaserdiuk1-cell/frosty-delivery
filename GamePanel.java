import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 600;
    private static final int TICK_MS = 16;

    private static final double GRAVITY = 0.58;
    private static final double MOVE_SPEED = 4.6;
    private static final double JUMP_VELOCITY = -11.8;
    private static final double DOUBLE_JUMP_VELOCITY = -10.4;
    private static final double SNOWBALL_SPEED = 8.5;

    private enum GameState {
        MENU,
        PLAYING,
        PAUSED,
        LEVEL_COMPLETE,
        VICTORY,
        GAME_OVER
    }

    private final Timer gameTimer;
    private GameState gameState = GameState.MENU;

    private int currentLevel = 1;
    private static final int MAX_LEVELS = 3;
    private int score = 0;
    private int selectedMenuIndex = 0;
    private int selectedLevelChoice = 1;

    private boolean leftPressed = false;
    private boolean rightPressed = false;

    private Player player;
    private final List<Platform> platforms = new ArrayList<>();
    private final List<Hazard> hazards = new ArrayList<>();
    private final List<Collectible> collectibles = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Snowball> snowballs = new ArrayList<>();
    private Checkpoint checkpoint;
    private FinishTree finishTree;
    private int levelWidth = WIDTH;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);

        initLevel(1, true);
        gameState = GameState.MENU;

        gameTimer = new Timer(TICK_MS, this);
        gameTimer.start();
    }

    private void initLevel(int levelNumber, boolean resetPlayerStats) {
        currentLevel = Math.max(1, Math.min(MAX_LEVELS, levelNumber));
        platforms.clear();
        hazards.clear();
        collectibles.clear();
        enemies.clear();
        snowballs.clear();

        double startX = 70;
        double startY = 420;

        if (resetPlayerStats || player == null) {
            player = new Player(startX, startY, 32, 46, 3);
            score = 0;
        } else {
            player.respawn(startX, startY, false);
        }

        if (currentLevel == 1) {
            levelWidth = 1480;
            checkpoint = new Checkpoint(690, 396, 34, 64);
            finishTree = new FinishTree(1360, 340, 68, 120);

            // Земля с разрывом-пропастью
            platforms.add(new Platform(0, 460, 520, 140));
            platforms.add(new Platform(630, 460, 850, 140));

            // Платформы
            platforms.add(new Platform(220, 385, 130, 20));
            platforms.add(new Platform(410, 320, 140, 20));
            platforms.add(new Platform(820, 380, 140, 20));
            platforms.add(new Platform(1020, 315, 150, 20));
            platforms.add(new Platform(1200, 390, 110, 20));

            // Опасности (сосульки/шипы)
            hazards.add(new Hazard(370, 444, 46, 16));
            hazards.add(new Hazard(910, 444, 48, 16));

            // Подарки и звёздочки
            collectibles.add(new Collectible(270, 345, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(465, 280, Collectible.Kind.STAR, 50));
            collectibles.add(new Collectible(770, 420, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(1080, 275, Collectible.Kind.STAR, 50));
            collectibles.add(new Collectible(1240, 350, Collectible.Kind.GIFT, 100));

            // Патрульные враги
            enemies.add(new Enemy(425, 284, 34, 36, 415, 545, 1.5));
            enemies.add(new Enemy(1035, 279, 34, 36, 1025, 1165, 1.8));

        } else if (currentLevel == 2) {
            levelWidth = 1650;
            checkpoint = new Checkpoint(780, 376, 34, 64);
            finishTree = new FinishTree(1520, 280, 68, 120);

            platforms.add(new Platform(0, 470, 420, 130));
            platforms.add(new Platform(530, 440, 360, 160));
            platforms.add(new Platform(1010, 460, 260, 140));
            platforms.add(new Platform(1360, 400, 290, 200));

            platforms.add(new Platform(250, 390, 120, 20));
            platforms.add(new Platform(440, 325, 130, 20));
            platforms.add(new Platform(650, 280, 140, 20));
            platforms.add(new Platform(920, 340, 130, 20));
            platforms.add(new Platform(1160, 290, 140, 20));

            hazards.add(new Hazard(610, 424, 52, 16));
            hazards.add(new Hazard(1110, 444, 54, 16));

            collectibles.add(new Collectible(295, 350, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(490, 285, Collectible.Kind.STAR, 50));
            collectibles.add(new Collectible(705, 240, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(970, 300, Collectible.Kind.STAR, 50));
            collectibles.add(new Collectible(1215, 250, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(1430, 360, Collectible.Kind.STAR, 50));

            enemies.add(new Enemy(665, 244, 34, 36, 655, 785, 2.0));
            enemies.add(new Enemy(1030, 424, 34, 36, 1015, 1100, 1.9));
            enemies.add(new Enemy(1175, 254, 34, 36, 1165, 1295, 2.1));

        } else {
            levelWidth = 1780;
            checkpoint = new Checkpoint(850, 356, 34, 64);
            finishTree = new FinishTree(1650, 260, 68, 120);

            platforms.add(new Platform(0, 480, 360, 120));
            platforms.add(new Platform(470, 450, 300, 150));
            platforms.add(new Platform(820, 420, 320, 180));
            platforms.add(new Platform(1250, 440, 210, 160));
            platforms.add(new Platform(1540, 380, 240, 220));

            platforms.add(new Platform(230, 400, 110, 20));
            platforms.add(new Platform(390, 330, 120, 20));
            platforms.add(new Platform(580, 285, 135, 20));
            platforms.add(new Platform(940, 310, 140, 20));
            platforms.add(new Platform(1140, 260, 130, 20));
            platforms.add(new Platform(1370, 320, 130, 20));

            hazards.add(new Hazard(540, 434, 50, 16));
            hazards.add(new Hazard(910, 404, 52, 16));
            hazards.add(new Hazard(1320, 424, 48, 16));

            collectibles.add(new Collectible(270, 360, Collectible.Kind.STAR, 50));
            collectibles.add(new Collectible(435, 290, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(635, 245, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(995, 270, Collectible.Kind.STAR, 50));
            collectibles.add(new Collectible(1190, 220, Collectible.Kind.GIFT, 100));
            collectibles.add(new Collectible(1420, 280, Collectible.Kind.GIFT, 100));

            enemies.add(new Enemy(595, 249, 34, 36, 585, 710, 2.2));
            enemies.add(new Enemy(955, 274, 34, 36, 945, 1075, 2.2));
            enemies.add(new Enemy(1155, 224, 34, 36, 1145, 1265, 2.3));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState == GameState.PLAYING) {
            updateGame();
        }
        repaint();
    }

    private void updateGame() {
        double vx = 0;
        if (leftPressed && !rightPressed) {
            vx = -MOVE_SPEED;
            player.facingRight = false;
        } else if (rightPressed && !leftPressed) {
            vx = MOVE_SPEED;
            player.facingRight = true;
        }

        player.vx = vx;
        player.vy += GRAVITY;
        if (player.vy > 14.0) {
            player.vy = 14.0;
        }

        // Горизонтальное движение и коллизии с платформами
        player.x += player.vx;
        if (player.x < 0) {
            player.x = 0;
        }
        if (player.x + player.width > levelWidth) {
            player.x = levelWidth - player.width;
        }
        for (Platform p : platforms) {
            if (player.getBounds().intersects(p.getBounds())) {
                if (player.vx > 0) {
                    player.x = p.x - player.width;
                } else if (player.vx < 0) {
                    player.x = p.x + p.width;
                }
            }
        }

        // Вертикальное движение и опора на платформы
        boolean wasOnGround = player.onGround;
        player.onGround = false;
        player.y += player.vy;

        for (Platform p : platforms) {
            if (player.getBounds().intersects(p.getBounds())) {
                if (player.vy >= 0) {
                    player.y = p.y - player.height;
                    player.vy = 0;
                    player.onGround = true;
                    player.jumpsRemaining = 2;
                } else if (player.vy < 0) {
                    player.y = p.y + p.height;
                    player.vy = 0;
                }
            }
        }
        if (wasOnGround && !player.onGround && player.jumpsRemaining == 2) {
            player.jumpsRemaining = 1;
        }

        if (player.invulnerableTicks > 0) {
            player.invulnerableTicks--;
        }
        if (player.throwCooldown > 0) {
            player.throwCooldown--;
        }

        // Падіння в пропасть
        if (player.y > HEIGHT + 60) {
            handlePlayerHit();
            return;
        }

        // Чекпоінт
        if (checkpoint != null && !checkpoint.activated && player.getBounds().intersects(checkpoint.getBounds())) {
            checkpoint.activated = true;
            player.setCheckpoint(checkpoint.x, checkpoint.y + checkpoint.height - player.height);
            score += 50;
        }

        // Подарунки та зірки
        Iterator<Collectible> itemIt = collectibles.iterator();
        while (itemIt.hasNext()) {
            Collectible item = itemIt.next();
            if (!item.collected && player.getBounds().intersects(item.getBounds())) {
                item.collected = true;
                score += item.points;
                itemIt.remove();
            }
        }

        // Сніжки
        Iterator<Snowball> ballIt = snowballs.iterator();
        while (ballIt.hasNext()) {
            Snowball ball = ballIt.next();
            ball.update();
            boolean removeBall = ball.x < -30 || ball.x > levelWidth + 30 || ball.lifeTicks <= 0;

            if (!removeBall) {
                for (Platform p : platforms) {
                    if (ball.getBounds().intersects(p.getBounds())) {
                        removeBall = true;
                        break;
                    }
                }
            }

            if (!removeBall) {
                for (Enemy enemy : enemies) {
                    if (ball.getBounds().intersects(enemy.getBounds())) {
                        enemy.stun(180); // ~3 секунды оглушения
                        score += 75;
                        removeBall = true;
                        break;
                    }
                }
            }

            if (removeBall) {
                ballIt.remove();
            }
        }

        // Вороги
        for (Enemy enemy : enemies) {
            enemy.update();
            if (!enemy.isStunned() && player.getBounds().intersects(enemy.getBounds())) {
                handlePlayerHit();
                return;
            }
        }

        // Небезпеки
        for (Hazard hazard : hazards) {
            if (player.getBounds().intersects(hazard.getBounds())) {
                handlePlayerHit();
                return;
            }
        }

        // Фінішна ялинка
        if (finishTree != null && player.getBounds().intersects(finishTree.getBounds())) {
            score += 200;
            if (currentLevel < MAX_LEVELS) {
                gameState = GameState.LEVEL_COMPLETE;
            } else {
                gameState = GameState.VICTORY;
            }
        }
    }

    private void handlePlayerHit() {
        player.hp--;
        if (player.hp <= 0) {
            player.hp = 0;
            gameState = GameState.GAME_OVER;
        } else {
            player.respawn(70, 420, true);
            snowballs.clear();
        }
    }

    private void jump() {
        if (player.jumpsRemaining > 0) {
            if (player.onGround || player.jumpsRemaining == 2) {
                player.vy = JUMP_VELOCITY;
            } else {
                player.vy = DOUBLE_JUMP_VELOCITY;
            }
            player.onGround = false;
            player.jumpsRemaining--;
        }
    }

    private void throwSnowball() {
        if (player.throwCooldown > 0) {
            return;
        }
        double speed = player.facingRight ? SNOWBALL_SPEED : -SNOWBALL_SPEED;
        double spawnX = player.facingRight ? (player.x + player.width + 2) : (player.x - 16);
        double spawnY = player.y + player.height * 0.42;
        snowballs.add(new Snowball(spawnX, spawnY, 14, 14, speed));
        player.throwCooldown = 14;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Зимове небо
        GradientPaint sky = new GradientPaint(0, 0, new Color(18, 38, 72), 0, HEIGHT, new Color(75, 130, 185));
        g2.setPaint(sky);
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        if (gameState == GameState.MENU) {
            drawMenuScreen(g2);
            return;
        }

        // Камера по горизонталі
        int camX = (int) Math.max(0, Math.min(levelWidth - WIDTH, player.x + player.width / 2.0 - WIDTH / 2.0));
        g2.translate(-camX, 0);

        // Платформи
        for (Platform p : platforms) {
            g2.setColor(new Color(92, 64, 51));
            g2.fillRect(p.x, p.y, p.width, p.height);
            g2.setColor(new Color(235, 246, 255));
            g2.fillRoundRect(p.x, p.y, p.width, 7, 6, 6);
        }

        // Чекпоінт-ліхтар
        if (checkpoint != null) {
            g2.setColor(new Color(60, 65, 75));
            g2.fillRect(checkpoint.x + 14, checkpoint.y + 16, 6, checkpoint.height - 16);
            g2.setColor(checkpoint.activated ? new Color(255, 215, 70) : new Color(150, 175, 200));
            g2.fillOval(checkpoint.x + 7, checkpoint.y + 2, 20, 20);
        }

        // Фінішна ялинка
        if (finishTree != null) {
            int tx = finishTree.x;
            int ty = finishTree.y;
            g2.setColor(new Color(88, 52, 30));
            g2.fillRect(tx + 26, ty + 90, 16, 30);
            g2.setColor(new Color(24, 118, 62));
            g2.fillPolygon(new int[]{tx + 34, tx + 4, tx + 64}, new int[]{ty + 52, ty + 95, ty + 95}, 3);
            g2.fillPolygon(new int[]{tx + 34, tx + 10, tx + 58}, new int[]{ty + 24, ty + 64, ty + 64}, 3);
            g2.fillPolygon(new int[]{tx + 34, tx + 16, tx + 52}, new int[]{ty, ty + 36, ty + 36}, 3);
            g2.setColor(new Color(255, 215, 0));
            g2.fillOval(tx + 29, ty - 6, 10, 10);
        }

        // Небезпеки
        for (Hazard h : hazards) {
            g2.setColor(new Color(165, 225, 250));
            int spikes = Math.max(2, h.width / 12);
            int step = h.width / spikes;
            for (int i = 0; i < spikes; i++) {
                int sx = h.x + i * step;
                g2.fillPolygon(new int[]{sx, sx + step / 2, sx + step}, new int[]{h.y + h.height, h.y, h.y + h.height}, 3);
            }
        }

        // Подарунки та зірки
        for (Collectible c : collectibles) {
            if (c.kind == Collectible.Kind.GIFT) {
                g2.setColor(new Color(220, 48, 64));
                g2.fillRect(c.x, c.y, c.width, c.height);
                g2.setColor(new Color(255, 215, 65));
                g2.fillRect(c.x + c.width / 2 - 2, c.y, 4, c.height);
                g2.fillRect(c.x, c.y + c.height / 2 - 2, c.width, 4);
            } else {
                g2.setColor(new Color(255, 210, 40));
                g2.fillOval(c.x, c.y, c.width, c.height);
            }
        }

        // Вороги
        for (Enemy enemy : enemies) {
            int ex = (int) enemy.x;
            int ey = (int) enemy.y;
            g2.setColor(enemy.isStunned() ? new Color(130, 155, 185) : new Color(190, 55, 55));
            g2.fillRoundRect(ex, ey, enemy.width, enemy.height, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillOval(ex + 6, ey + 8, 7, 7);
            g2.fillOval(ex + enemy.width - 13, ey + 8, 7, 7);
            if (enemy.isStunned()) {
                g2.setColor(new Color(255, 230, 90));
                g2.drawString("★", ex + enemy.width / 2 - 4, ey - 5);
            }
        }

        // Сніжки
        g2.setColor(Color.WHITE);
        for (Snowball ball : snowballs) {
            g2.fillOval((int) ball.x, (int) ball.y, ball.width, ball.height);
        }

        // Різдвяний ельф
        Composite oldComp = g2.getComposite();
        if (player.invulnerableTicks > 0 && (player.invulnerableTicks / 4) % 2 == 0) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }
        int px = (int) player.x;
        int py = (int) player.y;
        // Туловище
        g2.setColor(new Color(38, 155, 78));
        g2.fillRoundRect(px + 4, py + 16, player.width - 8, player.height - 16, 8, 8);
        // Голова
        g2.setColor(new Color(250, 215, 185));
        g2.fillOval(px + 6, py + 4, player.width - 12, 16);
        // Колпак
        g2.setColor(new Color(215, 38, 52));
        g2.fillPolygon(new int[]{px + 16, px + 4, px + 28}, new int[]{py - 8, py + 7, py + 7}, 3);
        g2.setColor(Color.WHITE);
        g2.fillOval(px + 13, py - 11, 6, 6);
        g2.setComposite(oldComp);

        g2.translate(camX, 0);

        // HUD
        drawHud(g2);

        if (gameState == GameState.PAUSED) {
            drawOverlay(g2, "ПАУЗА", "P / Esc — продовжити, R — рестарт рівня");
        } else if (gameState == GameState.LEVEL_COMPLETE) {
            drawOverlay(g2, "РІВЕНЬ " + currentLevel + " ПРОЙДЕНО!", "Натисни Enter або Space для переходу на рівень " + (currentLevel + 1));
        } else if (gameState == GameState.VICTORY) {
            drawOverlay(g2, "ПЕРЕМОГА! УСІ РІВНІ ПРОЙДЕНО", "Рахунок: " + score + "  |  Enter — у меню");
        } else if (gameState == GameState.GAME_OVER) {
            drawOverlay(g2, "GAME OVER", "R або Enter — спробувати знову");
        }
    }

    private void drawMenuScreen(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 42));
        drawCenteredString(g2, "FROSTY DELIVERY", 130);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        drawCenteredString(g2, "Оберіть рівень (← / → або 1–3) та натисніть Enter", 185);

        String[] options = {"Почати гру (Рівень " + selectedLevelChoice + ")", "Вихід"};
        for (int i = 0; i < options.length; i++) {
            int y = 275 + i * 56;
            boolean active = (i == selectedMenuIndex);
            g2.setColor(active ? new Color(255, 215, 70) : new Color(210, 225, 240));
            g2.setFont(new Font("SansSerif", active ? Font.BOLD : Font.PLAIN, 24));
            drawCenteredString(g2, (active ? "▶ " : "") + options[i], y);
        }

        g2.setColor(new Color(220, 235, 250));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
        drawCenteredString(g2, "Керування: A/D або ←/→ — рух | W/Space/↑ — стрибок і подвійний стрибок | F/J — сніжок | P — пауза | R — рестарт", 470);
    }

    private void drawHud(Graphics2D g2) {
        g2.setColor(new Color(12, 24, 44, 180));
        g2.fillRoundRect(16, 14, 340, 44, 10, 10);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Рівень: " + currentLevel + "/" + MAX_LEVELS + "   HP: " + player.hp + "   Бали: " + score, 28, 42);
    }

    private void drawOverlay(Graphics2D g2, String title, String subtitle) {
        g2.setColor(new Color(10, 18, 34, 175));
        g2.fillRect(0, 0, WIDTH, HEIGHT);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 36));
        drawCenteredString(g2, title, HEIGHT / 2 - 20);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        drawCenteredString(g2, subtitle, HEIGHT / 2 + 25);
    }

    private void drawCenteredString(Graphics2D g2, String text, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (gameState == GameState.MENU) {
            if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                selectedMenuIndex = (selectedMenuIndex + 1) % 2;
            } else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
                selectedMenuIndex = (selectedMenuIndex + 1) % 2;
            } else if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                selectedLevelChoice = (selectedLevelChoice == 1) ? MAX_LEVELS : selectedLevelChoice - 1;
            } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                selectedLevelChoice = (selectedLevelChoice % MAX_LEVELS) + 1;
            } else if (code == KeyEvent.VK_1) {
                selectedLevelChoice = 1;
            } else if (code == KeyEvent.VK_2) {
                selectedLevelChoice = 2;
            } else if (code == KeyEvent.VK_3) {
                selectedLevelChoice = 3;
            } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                if (selectedMenuIndex == 0) {
                    initLevel(selectedLevelChoice, true);
                    gameState = GameState.PLAYING;
                } else {
                    System.exit(0);
                }
            }
            return;
        }

        if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
            if (gameState == GameState.PLAYING) {
                gameState = GameState.PAUSED;
            } else if (gameState == GameState.PAUSED) {
                gameState = GameState.PLAYING;
            }
            return;
        }

        if (code == KeyEvent.VK_R) {
            initLevel(currentLevel, gameState == GameState.GAME_OVER);
            gameState = GameState.PLAYING;
            return;
        }

        if (gameState == GameState.LEVEL_COMPLETE && (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE)) {
            initLevel(currentLevel + 1, false);
            gameState = GameState.PLAYING;
            return;
        }

        if ((gameState == GameState.VICTORY || gameState == GameState.GAME_OVER) && (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE)) {
            gameState = GameState.MENU;
            return;
        }

        if (gameState == GameState.PLAYING) {
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
                leftPressed = true;
            } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
                rightPressed = true;
            } else if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP || code == KeyEvent.VK_SPACE) {
                jump();
            } else if (code == KeyEvent.VK_F || code == KeyEvent.VK_J) {
                throwSnowball();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            leftPressed = false;
        } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            rightPressed = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    private static class Player {
        double x, y, vx, vy;
        int width, height, hp;
        int jumpsRemaining = 2;
        boolean onGround = false;
        boolean facingRight = true;
        int invulnerableTicks = 0;
        int throwCooldown = 0;
        double checkpointX, checkpointY;

        Player(double x, double y, int width, int height, int hp) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.hp = hp;
            this.checkpointX = x;
            this.checkpointY = y;
        }

        void setCheckpoint(double cx, double cy) {
            this.checkpointX = cx;
            this.checkpointY = cy;
        }

        void respawn(double defaultX, double defaultY, boolean useCheckpoint) {
            this.x = useCheckpoint ? checkpointX : defaultX;
            this.y = useCheckpoint ? checkpointY : defaultY;
            this.vx = 0;
            this.vy = 0;
            this.jumpsRemaining = 2;
            this.invulnerableTicks = 60;
        }

        Rectangle getBounds() {
            return new Rectangle((int) x, (int) y, width, height);
        }
    }

    private static class Platform {
        int x, y, width, height;

        Platform(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    private static class Hazard {
        int x, y, width, height;

        Hazard(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        Rectangle getBounds() {
            return new Rectangle(x + 2, y + 4, Math.max(1, width - 4), Math.max(1, height - 4));
        }
    }

    private static class Collectible {
        enum Kind { GIFT, STAR }

        int x, y, width = 20, height = 20, points;
        Kind kind;
        boolean collected = false;

        Collectible(int x, int y, Kind kind, int points) {
            this.x = x;
            this.y = y;
            this.kind = kind;
            this.points = points;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    private static class Enemy {
        double x, y, speed;
        int width, height, minX, maxX;
        int dir = 1;
        int stunnedTicks = 0;

        Enemy(int x, int y, int width, int height, int minX, int maxX, double speed) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.minX = minX;
            this.maxX = maxX;
            this.speed = speed;
        }

        void stun(int ticks) {
            this.stunnedTicks = ticks;
        }

        boolean isStunned() {
            return stunnedTicks > 0;
        }

        void update() {
            if (stunnedTicks > 0) {
                stunnedTicks--;
                return;
            }
            x += dir * speed;
            if (x <= minX) {
                x = minX;
                dir = 1;
            } else if (x + width >= maxX) {
                x = maxX - width;
                dir = -1;
            }
        }

        Rectangle getBounds() {
            return new Rectangle((int) x, (int) y, width, height);
        }
    }

    private static class Snowball {
        double x, y, vx;
        int width, height;
        int lifeTicks = 120;

        Snowball(double x, double y, int width, int height, double vx) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.vx = vx;
        }

        void update() {
            x += vx;
            lifeTicks--;
        }

        Rectangle getBounds() {
            return new Rectangle((int) x, (int) y, width, height);
        }
    }

    private static class Checkpoint {
        int x, y, width, height;
        boolean activated = false;

        Checkpoint(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    private static class FinishTree {
        int x, y, width, height;

        FinishTree(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }
}