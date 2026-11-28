package nwwo.nwta;

import core.GameCanvas;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Uruchomienie GUI w bezpiecznym wątku Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Dungeon Crawler");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);

            GameCanvas canvas = new GameCanvas();
            window.add(canvas);
            window.pack(); // Dopasowuje rozmiar okna do preferredSize z GameCanvas

            window.setLocationRelativeTo(null); // Wyśrodkowanie okna na ekranie
            window.setVisible(true);

            canvas.requestFocusInWindow();
            canvas.startGame();
        });
    }
}