package core;

import graphics.AssetManager;
import world.LevelMap;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GameCanvas extends JComponent implements ActionListener {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    private static final int FPS = 60;

    private final Timer gameTimer;
    private final AssetManager assetManager;
    private final LevelMap levelMap;

    public GameCanvas() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);

        assetManager = new AssetManager();
        levelMap = new LevelMap(assetManager);

        int delay = 1000 / FPS;
        gameTimer = new Timer(delay, this);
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
        // W kolejnym etapie dojdzie tu ruch gracza i AI
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Ostre skalowanie pixel-artu (bez rozmycia)
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Tło pod dolnym paskiem statusu
        g2d.setColor(new Color(20, 20, 26));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Rysowanie wygenerowanego poziomu z wyciętych kafelków
        levelMap.draw(g2d);

        // Dolny pasek informacyjny
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Poziom 1 - Podziemia | Wygenerowano proceduralnie", 15, HEIGHT - 8);
    }
}