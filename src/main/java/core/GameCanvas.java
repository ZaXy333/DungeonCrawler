package core;

import audio.SoundManager;
import entities.Enemy;
import entities.Player;
import entities.Potion;
import entities.Projectile;
import graphics.AssetManager;
import graphics.HudRenderer;
import graphics.MenuRenderer;
import world.LevelMap;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameCanvas extends JComponent implements ActionListener {

    public enum GameState {
        MAIN_MENU,
        PLAYING,
        PAUSED,
        GAME_OVER
    }

    public static final int WIDTH = 800;
    public static final int HUD_HEIGHT = 56;
    public static final int HEIGHT = 600 + HUD_HEIGHT;
    private static final int FPS = 60;

    private final Timer gameTimer;
    private final AssetManager assetManager;
    private final LevelMap levelMap;
    private final HudRenderer hudRenderer;
    private final MenuRenderer menuRenderer;
    private final SoundManager soundManager;
    private final Random random = new Random();

    private GameState gameState = GameState.MAIN_MENU;
    private String pauseStatusMessage = "";

    private Player player;
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Potion> potions = new ArrayList<>();

    private Point mousePosition = new Point(WIDTH / 2, HEIGHT / 2);
    private int attackCooldown = 0;
    private int score = 0;
    private int currentLevel = 1;

    private double getScaleFactor() {
        double scaleX = (double) getWidth() / WIDTH;
        double scaleY = (double) getHeight() / HEIGHT;
        return Math.min(scaleX, scaleY);
    }

    private Point toVirtualPoint(Point screenPoint) {
        double scale = getScaleFactor();
        if (scale <= 0) return new Point(0, 0);

        double offsetX = (getWidth() - WIDTH * scale) / 2.0;
        double offsetY = (getHeight() - HEIGHT * scale) / 2.0;

        int virtualX = (int) ((screenPoint.x - offsetX) / scale);
        int virtualY = (int) ((screenPoint.y - offsetY) / scale);
        return new Point(virtualX, virtualY);
    }

    public GameCanvas() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);

        assetManager = new AssetManager();
        levelMap = new LevelMap(assetManager);
        hudRenderer = new HudRenderer();
        menuRenderer = new MenuRenderer();
        soundManager = new SoundManager();

        initNewGame();
        gameState = GameState.MAIN_MENU;

        setupKeyBindings();
        setupMouseControls();

        int delay = 1000 / FPS;
        gameTimer = new Timer(delay, this);
    }

    private void initNewGame() {
        score = 0;
        currentLevel = 1;
        levelMap.generateLevel();
        player = new Player(LevelMap.TILE_SIZE + 2, LevelMap.TILE_SIZE - 8, assetManager, levelMap);
        projectiles.clear();
        potions.clear();
        spawnEnemiesForLevel(currentLevel);
        pauseStatusMessage = "";
        gameState = GameState.PLAYING;
    }

    private void loadSavedGame() {
        SaveManager.SaveData data = SaveManager.loadGame();
        if (data == null) return;

        currentLevel = data.level();
        score = data.score();

        if (!data.mapData().isEmpty()) {
            levelMap.deserializeGrid(data.mapData());
        } else {
            levelMap.generateLevel();
        }

        player = new Player(data.playerX(), data.playerY(), assetManager, levelMap);
        player.setHp(data.playerHp());
        player.setUpgrades(data.speedMultiplier(), data.bonusDamage());

        projectiles.clear();
        potions.clear();
        enemies.clear();
        for (SaveManager.EnemySaveData esd : data.enemies()) {
            Enemy enemy = new Enemy(esd.x(), esd.y(), esd.type(), assetManager, levelMap, player, currentLevel);
            enemy.setHp(esd.hp());
            enemies.add(enemy);
        }

        pauseStatusMessage = "";
        gameState = GameState.PLAYING;
    }

    private void advanceToNextLevel() {
        currentLevel++;
        soundManager.playEffect("levelcomplete");
        levelMap.generateLevel();
        player.resetPosition(LevelMap.TILE_SIZE + 2, LevelMap.TILE_SIZE - 8);
        player.heal(25);
        projectiles.clear();
        potions.clear();
        spawnEnemiesForLevel(currentLevel);
    }

    private void spawnEnemiesForLevel(int level) {
        enemies.clear();

        boolean isBossLevel = (level % 5 == 0);
        if (isBossLevel) {
            double bx = 18 * LevelMap.TILE_SIZE;
            double by = 12 * LevelMap.TILE_SIZE;
            enemies.add(new Enemy(bx, by, Enemy.EnemyType.BOSS, assetManager, levelMap, player, level));
        }

        int count = isBossLevel ? 3 : (3 + level * 2);
        int spawned = 0;
        int attempts = 0;

        while (spawned < count && attempts < 250) {
            attempts++;
            int col = 4 + random.nextInt(LevelMap.COLS - 6);
            int row = 4 + random.nextInt(LevelMap.ROWS - 6);

            if (levelMap.getTileAt(col, row) == 0) {
                double ex = col * LevelMap.TILE_SIZE + 2;
                double ey = row * LevelMap.TILE_SIZE + 2;

                int roll = random.nextInt(100);
                Enemy.EnemyType type;
                if (roll < 45) {
                    type = Enemy.EnemyType.SKELETON;
                } else if (roll < 80) {
                    type = Enemy.EnemyType.IMP;
                } else {
                    type = Enemy.EnemyType.ORC;
                }

                enemies.add(new Enemy(ex, ey, type, assetManager, levelMap, player, level));
                spawned++;
            }
        }
    }

    private void setupMouseControls() {
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (e.getButton() != MouseEvent.BUTTON1) return;

                Point click = toVirtualPoint(e.getPoint());

                if (gameState == GameState.MAIN_MENU) {
                    handleMainMenuClick(click);
                } else if (gameState == GameState.PAUSED) {
                    handlePauseMenuClick(click);
                } else if (gameState == GameState.PLAYING) {
                    shootProjectile(click.x, click.y);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mousePosition = toVirtualPoint(e.getPoint());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mousePosition = toVirtualPoint(e.getPoint());
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    private void handleMainMenuClick(Point click) {
        if (menuRenderer.btnNewGame.contains(click)) {
            initNewGame();
        } else if (menuRenderer.btnLoadGame.contains(click) && SaveManager.hasSaveFile()) {
            loadSavedGame();
        } else if (menuRenderer.btnMainExit.contains(click)) {
            soundManager.stopMusic();
            System.exit(0);
        }
    }

    private void handlePauseMenuClick(Point click) {
        if (menuRenderer.btnResume.contains(click)) {
            gameState = GameState.PLAYING;
            pauseStatusMessage = "";
        } else if (menuRenderer.btnSaveGame.contains(click)) {
            boolean saved = SaveManager.saveGame(currentLevel, score, levelMap, player, enemies);
            pauseStatusMessage = saved ? "Stan gry został pomyślnie zapisany!" : "Błąd podczas zapisu gry!";
        } else if (menuRenderer.btnToMainMenu.contains(click)) {
            pauseStatusMessage = "";
            gameState = GameState.MAIN_MENU;
        } else if (menuRenderer.btnPauseExit.contains(click)) {
            soundManager.stopMusic();
            System.exit(0);
        }
    }

    private void shootProjectile(int targetX, int targetY) {
        if (attackCooldown > 0) return;

        Projectile p = new Projectile(
                player.getCenterX(),
                player.getCenterY(),
                targetX,
                targetY - HUD_HEIGHT,
                player.getAttackDamage(),
                assetManager.swordProjectile
        );
        projectiles.add(p);
        soundManager.playEffect("throw");
        attackCooldown = 18;
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        bindKey(im, am, KeyEvent.VK_W, "up_press", true, () -> player.setUp(true));
        bindKey(im, am, KeyEvent.VK_W, "up_rel", false, () -> player.setUp(false));
        bindKey(im, am, KeyEvent.VK_UP, "up_arr_press", true, () -> player.setUp(true));
        bindKey(im, am, KeyEvent.VK_UP, "up_arr_rel", false, () -> player.setUp(false));

        bindKey(im, am, KeyEvent.VK_S, "down_press", true, () -> player.setDown(true));
        bindKey(im, am, KeyEvent.VK_S, "down_rel", false, () -> player.setDown(false));
        bindKey(im, am, KeyEvent.VK_DOWN, "down_arr_press", true, () -> player.setDown(true));
        bindKey(im, am, KeyEvent.VK_DOWN, "down_arr_rel", false, () -> player.setDown(false));

        bindKey(im, am, KeyEvent.VK_A, "left_press", true, () -> player.setLeft(true));
        bindKey(im, am, KeyEvent.VK_A, "left_rel", false, () -> player.setLeft(false));
        bindKey(im, am, KeyEvent.VK_LEFT, "left_arr_press", true, () -> player.setLeft(true));
        bindKey(im, am, KeyEvent.VK_LEFT, "left_arr_rel", false, () -> player.setLeft(false));

        bindKey(im, am, KeyEvent.VK_D, "right_press", true, () -> player.setRight(true));
        bindKey(im, am, KeyEvent.VK_D, "right_rel", false, () -> player.setRight(false));
        bindKey(im, am, KeyEvent.VK_RIGHT, "right_arr_press", true, () -> player.setRight(true));
        bindKey(im, am, KeyEvent.VK_RIGHT, "right_arr_rel", false, () -> player.setRight(false));

        bindKey(im, am, KeyEvent.VK_R, "restart_game", true, () -> {
            if (gameState == GameState.GAME_OVER) {
                initNewGame();
            }
        });

        bindKey(im, am, KeyEvent.VK_SPACE, "dash_space", true, () -> {
            if (gameState == GameState.PLAYING && player.tryDash()) {
                soundManager.playEffect("dash");
            }
        });

        bindKey(im, am, KeyEvent.VK_M, "toggle_mute", true, soundManager::toggleMute);

        bindKey(im, am, KeyEvent.VK_ESCAPE, "toggle_pause", true, () -> {
            if (gameState == GameState.PLAYING) {
                pauseStatusMessage = "";
                gameState = GameState.PAUSED;
            } else if (gameState == GameState.PAUSED) {
                pauseStatusMessage = "";
                gameState = GameState.PLAYING;
            }
        });
    }

    private void bindKey(InputMap im, ActionMap am, int keyCode, String name, boolean pressed, Runnable action) {
        im.put(KeyStroke.getKeyStroke(keyCode, 0, !pressed), name);
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    public void startGame() {
        soundManager.playMusic("/audio/bgm.wav");
        gameTimer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateLogic();
        repaint();
    }

    private void updateLogic() {
        if (gameState != GameState.PLAYING) {
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown--;
        }

        int hpBeforeUpdate = player.getHp();
        player.update();

        // 1. Aktualizacja pocisków
        Iterator<Projectile> projIt = projectiles.iterator();
        while (projIt.hasNext()) {
            Projectile p = projIt.next();
            p.update(levelMap);

            if (p.isActive()) {
                for (Enemy enemy : enemies) {
                    if (p.getBounds().intersects(enemy.getBounds())) {
                        enemy.takeDamage(p.getDamage());
                        soundManager.playEffect("hit");
                        p.deactivate();
                        break;
                    }
                }
            }

            if (!p.isActive()) {
                projIt.remove();
            }
        }

        // 2. Aktualizacja przeciwników i drop mikstur
        Iterator<Enemy> enemyIt = enemies.iterator();
        while (enemyIt.hasNext()) {
            Enemy enemy = enemyIt.next();
            enemy.update();
            if (enemy.isDead()) {
                score += enemy.getScoreReward();
                tryDropPotion(enemy);
                enemyIt.remove();
            }
        }

        // 3. Aktualizacja i zbieranie mikstur (poza pętlą przeciwników)
        Iterator<Potion> potionIt = potions.iterator();
        while (potionIt.hasNext()) {
            Potion potion = potionIt.next();
            potion.update();

            if (player.getBounds().intersects(potion.getBounds())) {
                player.applyPotion(potion.getType());
                soundManager.playEffect("levelcomplete");
                potionIt.remove();
            } else if (potion.isExpired()) {
                potionIt.remove();
            }
        }

        if (player.getHp() <= 0) {
            soundManager.playEffect("death");
            gameState = GameState.GAME_OVER;
            return;
        } else if (player.getHp() < hpBeforeUpdate) {
            soundManager.playPlayerHurt();
        }

        if (enemies.isEmpty() && potions.isEmpty()) {
            advanceToNextLevel();
        }
    }

    private void tryDropPotion(Enemy enemy) {
        boolean isBoss = (enemy.getType() == Enemy.EnemyType.BOSS);
        if (!isBoss && random.nextInt(100) >= 50) {
            return; // 50% szansy na drop ze zwykłego przeciwnika
        }

        potions.add(new Potion(enemy.getX(), enemy.getY(), rollPotionType(), assetManager));

        if (isBoss) {
            potions.add(new Potion(enemy.getX() + 18, enemy.getY() + 10, rollPotionType(), assetManager));
        }
    }

    private Potion.PotionType rollPotionType() {
        int roll = random.nextInt(100);
        if (roll < 35) {
            return Potion.PotionType.YELLOW; // 35%
        } else if (roll < 70) {
            return Potion.PotionType.GREEN;  // 35%
        } else if (roll < 85) {
            return Potion.PotionType.RED;    // 15%
        } else {
            return Potion.PotionType.BLUE;   // 15%
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(new Color(12, 12, 16));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        double scale = getScaleFactor();
        double offsetX = (getWidth() - WIDTH * scale) / 2.0;
        double offsetY = (getHeight() - HEIGHT * scale) / 2.0;

        g2d.translate(offsetX, offsetY);
        g2d.scale(scale, scale);

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2d.setColor(new Color(20, 20, 26));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        if (gameState == GameState.MAIN_MENU) {
            AffineTransform oldTx = g2d.getTransform();
            double bgScale = (double) HEIGHT / 600.0;
            g2d.translate(-(WIDTH * bgScale - WIDTH) / 2.0, 0);
            g2d.scale(bgScale, bgScale);
            levelMap.draw(g2d);
            g2d.setTransform(oldTx);

            menuRenderer.drawMainMenu(g2d, mousePosition, SaveManager.hasSaveFile(), WIDTH, HEIGHT);
            return;
        }

        g2d.translate(0, HUD_HEIGHT);

        levelMap.draw(g2d);

        for (Potion potion : potions) {
            potion.draw(g2d);
        }

        for (Enemy enemy : enemies) {
            enemy.draw(g2d);
        }

        player.draw(g2d);

        for (Projectile p : projectiles) {
            p.draw(g2d);
        }

        g2d.translate(0, -HUD_HEIGHT);

        Point activeCrosshair = (gameState == GameState.PLAYING) ? mousePosition : null;
        hudRenderer.draw(g2d, player, score, currentLevel, enemies.size(), activeCrosshair, WIDTH, HEIGHT, HUD_HEIGHT);

        if (gameState == GameState.PAUSED) {
            menuRenderer.drawPauseMenu(g2d, mousePosition, pauseStatusMessage, WIDTH, HEIGHT);
        }
    }
}