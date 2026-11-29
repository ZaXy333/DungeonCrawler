package core;

import entities.Player;
import entities.Projectile;
import graphics.AssetManager;
import graphics.HudRenderer;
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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameCanvas extends JComponent implements ActionListener {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    private static final int FPS = 60;

    private final Timer gameTimer;
    private final AssetManager assetManager;
    private final LevelMap levelMap;
    private final Player player;
    private final HudRenderer hudRenderer;

    private final List<Projectile> projectiles = new ArrayList<>();
    private Point mousePosition = new Point(WIDTH / 2, HEIGHT / 2);
    private int attackCooldown = 0;
    private int score = 0;
    private int currentLevel = 1;

    public GameCanvas() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);

        assetManager = new AssetManager();
        levelMap = new LevelMap(assetManager);
        player = new Player(LevelMap.TILE_SIZE + 2, LevelMap.TILE_SIZE - 8, assetManager, levelMap);
        hudRenderer = new HudRenderer();

        setupKeyBindings();
        setupMouseControls();

        int delay = 1000 / FPS;
        gameTimer = new Timer(delay, this);
    }

    private void setupMouseControls() {
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (e.getButton() == MouseEvent.BUTTON1) {
                    shootProjectile(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mousePosition = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mousePosition = e.getPoint();
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    private void shootProjectile(int targetX, int targetY) {
        if (attackCooldown > 0) return;

        Projectile p = new Projectile(
                player.getCenterX(),
                player.getCenterY(),
                targetX,
                targetY,
                assetManager.swordProjectile
        );
        projectiles.add(p);
        attackCooldown = 18; // ~0.3 sekundy przerwy między rzutami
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
        gameTimer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateLogic();
        repaint();
    }

    private void updateLogic() {
        if (attackCooldown > 0) {
            attackCooldown--;
        }

        player.update();

        // Aktualizacja pocisków i usuwanie nieaktywnych (po uderzeniu w ścianę)
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            p.update(levelMap);
            if (!p.isActive()) {
                it.remove();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2d.setColor(new Color(20, 20, 26));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        levelMap.draw(g2d);
        player.draw(g2d);

        for (Projectile p : projectiles) {
            p.draw(g2d);
        }

        hudRenderer.draw(g2d, player, score, currentLevel, mousePosition, WIDTH, HEIGHT);
    }
}