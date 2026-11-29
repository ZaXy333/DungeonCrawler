package nwwo.nwta;

import core.GameCanvas;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.io.InputStream;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Dungeon Crawler");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(true);
            window.setMinimumSize(new java.awt.Dimension(400, 300));

            try (InputStream iconStream = Main.class.getResourceAsStream("/sprites/icon.png")) {
                if (iconStream != null) {
                    window.setIconImage(ImageIO.read(iconStream));
                }
            } catch (Exception e) {
                System.err.println("Nie udało się załadować ikony: " + e.getMessage());
            }

            GameCanvas canvas = new GameCanvas();
            window.add(canvas);
            window.pack();

            window.setLocationRelativeTo(null);
            window.setVisible(true);

            canvas.requestFocusInWindow();
            canvas.startGame();
        });
    }
}