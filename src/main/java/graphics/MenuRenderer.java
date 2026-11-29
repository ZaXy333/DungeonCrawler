package graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;

public class MenuRenderer {

    // Prostokąty przycisków Menu Głównego
    public final Rectangle btnNewGame = new Rectangle(270, 230, 260, 48);
    public final Rectangle btnLoadGame = new Rectangle(270, 295, 260, 48);
    public final Rectangle btnMainExit = new Rectangle(270, 360, 260, 48);

    // Prostokąty przycisków Menu Pauzy (ESC)
    public final Rectangle btnResume = new Rectangle(270, 200, 260, 46);
    public final Rectangle btnSaveGame = new Rectangle(270, 260, 260, 46);
    public final Rectangle btnToMainMenu = new Rectangle(270, 320, 260, 46);
    public final Rectangle btnPauseExit = new Rectangle(270, 380, 260, 46);

    public void drawMainMenu(Graphics2D g2d, Point mousePos, boolean hasSave, int width, int height) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Przyciemnienie tła podziemi
        g2d.setColor(new Color(12, 12, 18, 215));
        g2d.fillRect(0, 0, width, height);

        // Tytuł gry
        g2d.setFont(new Font("SansSerif", Font.BOLD, 46));
        drawCenteredText(g2d, "DUNGEON CRAWLER", width, 145, new Color(235, 190, 65));

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 15));
        drawCenteredText(g2d, "Języki Programowania w Multimediach i Internecie", width, 180, new Color(170, 175, 190));

        // Przyciski
        drawButton(g2d, btnNewGame, "NOWA GRA", mousePos, true);
        drawButton(g2d, btnLoadGame, hasSave ? "WCZYTAJ GRĘ" : "BRAK ZAPISU", mousePos, hasSave);
        drawButton(g2d, btnMainExit, "WYJŚCIE", mousePos, true);
    }

    public void drawPauseMenu(Graphics2D g2d, Point mousePos, String statusMessage, int width, int height) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Półprzezroczysta nakładka na pauzie
        g2d.setColor(new Color(10, 10, 15, 195));
        g2d.fillRect(0, 0, width, height);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 38));
        drawCenteredText(g2d, "PAUZA", width, 145, Color.WHITE);

        drawButton(g2d, btnResume, "WZNÓW GRĘ (ESC)", mousePos, true);
        drawButton(g2d, btnSaveGame, "ZAPISZ GRĘ", mousePos, true);
        drawButton(g2d, btnToMainMenu, "MENU GŁÓWNE", mousePos, true);
        drawButton(g2d, btnPauseExit, "WYJŚCIE Z GRY", mousePos, true);

        if (statusMessage != null && !statusMessage.isEmpty()) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
            drawCenteredText(g2d, statusMessage, width, 465, new Color(110, 230, 130));
        }
    }

    private void drawButton(Graphics2D g2d, Rectangle rect, String text, Point mousePos, boolean enabled) {
        boolean hovered = enabled && mousePos != null && rect.contains(mousePos);

        if (!enabled) {
            g2d.setColor(new Color(35, 37, 45, 180));
        } else if (hovered) {
            g2d.setColor(new Color(75, 82, 105));
        } else {
            g2d.setColor(new Color(45, 48, 62));
        }
        g2d.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);

        g2d.setStroke(new BasicStroke(2f));
        g2d.setColor(!enabled ? new Color(70, 72, 80) : (hovered ? new Color(240, 200, 75) : new Color(130, 135, 155)));
        g2d.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 17));
        g2d.setColor(!enabled ? new Color(110, 112, 120) : Color.WHITE);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int textY = rect.y + (rect.height - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(text, textX, textY);
    }

    private void drawCenteredText(Graphics2D g2d, String text, int canvasWidth, int y, Color color) {
        g2d.setColor(color);
        FontMetrics fm = g2d.getFontMetrics();
        int x = (canvasWidth - fm.stringWidth(text)) / 2;
        g2d.drawString(text, x, y);
    }
}