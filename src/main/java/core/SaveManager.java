package core;

import entities.Enemy;
import entities.Player;
import world.LevelMap;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class SaveManager {

    private static final String SAVE_FILE = "dungeon_save.properties";

    public record EnemySaveData(Enemy.EnemyType type, double x, double y, int hp) {}

    public record SaveData(
            int level,
            int score,
            String mapData,
            double playerX,
            double playerY,
            int playerHp,
            double speedMultiplier,
            int bonusDamage,
            List<EnemySaveData> enemies
    ) {}

    public static boolean hasSaveFile() {
        File file = new File(SAVE_FILE);
        return file.exists() && file.isFile();
    }

    public static boolean saveGame(int level, int score, LevelMap levelMap, Player player, List<Enemy> enemies) {
        Properties props = new Properties();
        props.setProperty("level", String.valueOf(level));
        props.setProperty("score", String.valueOf(score));
        props.setProperty("mapData", levelMap.serializeGrid());

        // Stan i ulepszenia gracza
        props.setProperty("player.x", String.valueOf(player.getX()));
        props.setProperty("player.y", String.valueOf(player.getY()));
        props.setProperty("player.hp", String.valueOf(player.getHp()));
        props.setProperty("player.speedMultiplier", String.valueOf(player.getSpeedMultiplier()));
        props.setProperty("player.bonusDamage", String.valueOf(player.getBonusDamage()));

        // Lista i stan wszystkich przeciwników
        props.setProperty("enemies.count", String.valueOf(enemies.size()));
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = enemies.get(i);
            props.setProperty("enemy." + i + ".type", e.getType().name());
            props.setProperty("enemy." + i + ".x", String.valueOf(e.getX()));
            props.setProperty("enemy." + i + ".y", String.valueOf(e.getY()));
            props.setProperty("enemy." + i + ".hp", String.valueOf(e.getHp()));
        }

        try (FileOutputStream out = new FileOutputStream(SAVE_FILE)) {
            props.store(out, "Dungeon Crawler Full State Save");
            return true;
        } catch (IOException e) {
            System.err.println("Błąd zapisu gry: " + e.getMessage());
            return false;
        }
    }

    public static SaveData loadGame() {
        if (!hasSaveFile()) return null;

        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(SAVE_FILE)) {
            props.load(in);

            int level = Integer.parseInt(props.getProperty("level", "1"));
            int score = Integer.parseInt(props.getProperty("score", "0"));
            String mapData = props.getProperty("mapData", "");

            double playerX = Double.parseDouble(props.getProperty("player.x", "34"));
            double playerY = Double.parseDouble(props.getProperty("player.y", "24"));
            int playerHp = Integer.parseInt(props.getProperty("player.hp", "100"));
            double speedMult = Double.parseDouble(props.getProperty("player.speedMultiplier", "1.0"));
            int bonusDmg = Integer.parseInt(props.getProperty("player.bonusDamage", "0"));

            int enemyCount = Integer.parseInt(props.getProperty("enemies.count", "0"));
            List<EnemySaveData> enemyList = new ArrayList<>();

            for (int i = 0; i < enemyCount; i++) {
                String typeStr = props.getProperty("enemy." + i + ".type", "SKELETON");
                Enemy.EnemyType type = Enemy.EnemyType.valueOf(typeStr);
                double ex = Double.parseDouble(props.getProperty("enemy." + i + ".x", "100"));
                double ey = Double.parseDouble(props.getProperty("enemy." + i + ".y", "100"));
                int ehp = Integer.parseInt(props.getProperty("enemy." + i + ".hp", "50"));

                enemyList.add(new EnemySaveData(type, ex, ey, ehp));
            }

            return new SaveData(level, score, mapData, playerX, playerY, playerHp, speedMult, bonusDmg, enemyList);
        } catch (Exception e) {
            System.err.println("Błąd odczytu zapisu: " + e.getMessage());
            return null;
        }
    }
}