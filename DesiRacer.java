/* DesiRacer.java
   Java 17+ single-file prototype for "DesiRacer: India’s Underground Roads"

   Compile:
     javac DesiRacer.java

   Run:
     java DesiRacer

   Controls:
     Arrow keys - Left/Right (steer), Up (accelerate), Down (brake/reverse)
     Space - Nitro (while available)
     H - Horn (press repeatedly to nudge nearby NPCs)
     P - Pause / Resume
     R - Toggle rain (in race; rain reduces traction)
     Esc - Back / Exit screens

   Objectives & mechanics (in-game):
     - Choose environment from menu then Start Race (3 laps).
     - Player must obey red signals. Jumping red triggers a fine and may spawn police.
     - Hitting animals/pedestrians reduces respect and car health.
     - Risky overtakes (passing an NPC within a small lateral gap) give nitro recharge.
     - A police chase spawns if the violation count exceeds a threshold. If the police reach the player, they are caught (fail).
     - After the race, results show money/respect/fines. Use the upgrade menu to improve stats.

   Notes:
     - This is a prototype: graphics are simple shapes; audio is not used.
     - The code is simplified for clarity; tune constants to change difficulty/feel.
*/

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class DesiRacer extends JPanel implements Runnable, KeyListener {
    // ---------- CONFIG ----------
    static final boolean DETERMINISTIC_DEFAULT = false; // toggle in menu with M
    static final int TARGET_FPS = 60;
    static final int PANEL_W = 1000, PANEL_H = 650;
    static final int TRACK_LEFT = 100, TRACK_RIGHT = PANEL_W - 100;
    static final int TRACK_TOP = 80, TRACK_BOTTOM = PANEL_H - 80;
    static final int HUD_HEIGHT = 60;
    static final int LAP_COUNT = 3;
    static final Random RAND = new Random();
    static boolean DETERMINISTIC = DETERMINISTIC_DEFAULT;
    static final int DETERMINISTIC_SEED = 42;

    // ---------- GAME STATE ----------
    enum Screen {
        MENU, RACING, RESULT, UPGRADES, PAUSED
    }

    Screen screen = Screen.MENU;
    String[] environments = { "Mumbai Monsoon", "Delhi Signals", "Bangalore Rush", "Highway Havoc", "Village Rally" };
    int selectedEnv = 0;
    boolean rain = false;
    Thread gameThread;
    volatile boolean running = true;
    Set<Integer> keys = ConcurrentHashMap.newKeySet();
    
    // Game Entities
    PlayerCar player;
    List<NPCCar> npcs = Collections.synchronizedList(new ArrayList<>());
    List<PoliceCar> police = Collections.synchronizedList(new ArrayList<>());
    List<Obstacle> obstacles = Collections.synchronizedList(new ArrayList<>());
    List<TrafficLight> lights = Collections.synchronizedList(new ArrayList<>());
    List<Animal> animals = Collections.synchronizedList(new ArrayList<>());
    List<PowerUp> powerups = Collections.synchronizedList(new ArrayList<>());

    // Progress
    int lapTarget = LAP_COUNT;
    int raceTimeMs = 0;
    long raceStartTime = 0;
    int fines = 0;
    int respect = 0;
    int money = 500; // starting money
    boolean raceRunning = false;
    String lastFailReason = "";
    int violationCount = 0;
    boolean policeActive = false;
    
    // Upgrades (persist in session)
    UpgradeData upgrades = new UpgradeData();
    
    // Tunables
    static class T {
        static final float BASE_FRICTION = 0.98f;
        static final float RAIN_FRICTION = 0.95f;
        static final float PUDDLE_SLOW = 0.85f;
        static final int POLICE_TRIGGER = 2;
        static final float HORN_LATERAL = 20f;
        static final float NITRO_BOOST = 2.0f;
    }

    // Constructor sets up UI
    public DesiRacer() {
        setPreferredSize(new Dimension(PANEL_W, PANEL_H + HUD_HEIGHT));
        setBackground(Color.decode("#2b2b2b"));
        setFocusable(true);
        addKeyListener(this);
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("det"))
            DETERMINISTIC = true;
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("DesiRacer (Prototype)");
            DesiRacer game = new DesiRacer();
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(false);
            f.add(game);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            game.startGameThread();
        });
    }

    // ---------- Game Thread ----------
    void startGameThread() {
        if (gameThread == null) {
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    @Override
    public void run() {
        long last = System.nanoTime();
        double nsPerFrame = 1_000_000_000.0 / TARGET_FPS;
        while (running) {
            long now = System.nanoTime();
            double delta = (now - last) / nsPerFrame;
            if (delta >= 1.0) {
                updateFrame();
                repaint();
                last = now;
            } else {
                try {
                    Thread.sleep(1);
                } catch (Exception ignored) {
                }
            }
        }
    }

    // ---------- Input ----------
    @Override
    public void keyPressed(KeyEvent e) {
        keys.add(e.getKeyCode());
        if (screen == Screen.MENU) {
            if (e.getKeyCode() == KeyEvent.VK_UP)
                selectedEnv = (selectedEnv - 1 + environments.length) % environments.length;
            if (e.getKeyCode() == KeyEvent.VK_DOWN)
                selectedEnv = (selectedEnv + 1) % environments.length;
            if (e.getKeyCode() == KeyEvent.VK_ENTER)
                startRace(selectedEnv);
            if (e.getKeyCode() == KeyEvent.VK_M) {
                DETERMINISTIC = !DETERMINISTIC;
                if (DETERMINISTIC)
                    RAND.setSeed(DETERMINISTIC_SEED);
                else
                    RAND.setSeed(System.nanoTime());
            }
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
                System.exit(0);
        } else if (screen == Screen.RACING) {
            if (e.getKeyCode() == KeyEvent.VK_P)
                togglePause();
            if (e.getKeyCode() == KeyEvent.VK_H) {
                if (player != null)
                    player.honk();
            }
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                if (player != null)
                    player.useNitro();
            }
            if (e.getKeyCode() == KeyEvent.VK_R)
                rain = !rain;
        } else if (screen == Screen.RESULT) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER)
                screen = Screen.UPGRADES;
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
                screen = Screen.MENU;
        } else if (screen == Screen.UPGRADES) {
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
                screen = Screen.MENU;
            if (e.getKeyCode() == KeyEvent.VK_U)
                applyBasicUpgrade();
        } else if (screen == Screen.PAUSED) {
            if (e.getKeyCode() == KeyEvent.VK_P)
                togglePause();
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
                screen = Screen.MENU;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        keys.remove(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    void togglePause() {
        if (screen == Screen.RACING) {
            screen = Screen.PAUSED;
        } else if (screen == Screen.PAUSED) {
            screen = Screen.RACING;
        }
    }

    // ---------- Start Race ----------
    void startRace(int envIndex) {
        if (DETERMINISTIC)
            RAND.setSeed(DETERMINISTIC_SEED);
        else
            RAND.setSeed(System.nanoTime());

        selectedEnv = envIndex;
        screen = Screen.RACING;
        raceRunning = true;
        raceTimeMs = 0;
        raceStartTime = System.currentTimeMillis();
        fines = 0;
        violationCount = 0;
        police.clear();
        npcs.clear();
        obstacles.clear();
        lights.clear();
        animals.clear();
        powerups.clear();
        policeActive = false;
        lastFailReason = "";

        // Player init
        player = new PlayerCar(PANEL_W / 2f, PANEL_H - 140f, upgrades.clone());
        player.resetForRace();

        // Place traffic lights at some intersections
        lights.add(new TrafficLight(300, 200, RAND.nextBoolean() ? TrafficLight.State.GREEN : TrafficLight.State.RED));
        lights.add(new TrafficLight(700, 350, RAND.nextBoolean() ? TrafficLight.State.GREEN : TrafficLight.State.RED));
        lights.add(new TrafficLight(500, 150, RAND.nextBoolean() ? TrafficLight.State.GREEN : TrafficLight.State.RED));

        // spawn obstacles depending on env
        spawnEnvironment(selectedEnv);

        // spawn NPCs
        int npcCount = 8 + RAND.nextInt(6);
        for (int i = 0; i < npcCount; i++) {
            NPCCar n = NPCCar.randomSpawn(TRACK_LEFT + RAND.nextInt(TRACK_RIGHT - TRACK_LEFT),
                    TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), selectedEnv, upgrades);
            npcs.add(n);
        }
    }

    void spawnEnvironment(int envIndex) {
        String env = environments[envIndex];
        switch (envIndex) {
            case 0: // Mumbai Monsoon
                rain = true;
                for (int i = 0; i < 6; i++)
                    obstacles.add(new Obstacle(150 + RAND.nextInt(PANEL_W - 300),
                            TRACK_TOP + 50 + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP - 100), Obstacle.Type.POTHOLE));
                for (int i = 0; i < 4; i++)
                    animals.add(new Animal(200 + RAND.nextInt(PANEL_W - 400),
                            TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), Animal.Type.DOG));
                break;
            case 1: // Delhi Signals
                rain = false;
                for (int i = 0; i < 3; i++)
                    obstacles.add(new Obstacle(120 + RAND.nextInt(PANEL_W - 240),
                            TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), Obstacle.Type.SPEED_BREAKER));
                break;
            case 2: // Bangalore
                rain = false;
                for (int i = 0; i < 5; i++)
                    obstacles.add(new Obstacle(200 + RAND.nextInt(PANEL_W - 400),
                            TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), Obstacle.Type.SPEED_BREAKER));
                break;
            case 3: // Highway
                rain = false;
                for (int i = 0; i < 6; i++)
                    obstacles.add(new Obstacle(200 + RAND.nextInt(PANEL_W - 400),
                            TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), Obstacle.Type.POTHOLE));
                for (int i = 0; i < 3; i++)
                    animals.add(new Animal(220 + RAND.nextInt(PANEL_W - 440),
                            TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), Animal.Type.COW));
                break;
            case 4: // Village
                rain = false;
                for (int i = 0; i < 6; i++)
                    animals.add(new Animal(150 + RAND.nextInt(PANEL_W - 300),
                            TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), Animal.Type.COW));
                obstacles.add(new Obstacle(PANEL_W / 2, TRACK_TOP + 100, Obstacle.Type.POTHOLE));
                break;
        }
        // Place some nitro pickups
        for (int i = 0; i < 4; i++)
            powerups.add(new PowerUp(150 + RAND.nextInt(PANEL_W - 300),
                    TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP), PowerUp.Type.NITRO));
    }

    // ---------- Update ----------
    void updateFrame() {
        if (screen != Screen.RACING || !raceRunning)
            return;
        handleInput();
        applyPhysics();
        updateNPCs();
        updatePolice();
        updateEntities();
        checkRaceConditions();
        raceTimeMs = (int) (System.currentTimeMillis() - raceStartTime);
    }

    void handleInput() {
        if (player == null)
            return;
        boolean left = keys.contains(KeyEvent.VK_LEFT);
        boolean right = keys.contains(KeyEvent.VK_RIGHT);
        boolean up = keys.contains(KeyEvent.VK_UP);
        boolean down = keys.contains(KeyEvent.VK_DOWN);

        if (left)
            player.steer(-1);
        if (right)
            player.steer(1);
        if (!left && !right)
            player.steer(0);

        if (up)
            player.accelerate(1);
        else
            player.accelerate(0);

        if (down)
            player.brake(1);
        else
            player.brake(0);

        if (keys.contains(KeyEvent.VK_H)) {
            player.honk();
        }
    }

    void applyPhysics() {
        float friction = rain ? T.RAIN_FRICTION : T.BASE_FRICTION;
        if (selectedEnv == 0 && rain)
            friction *= 0.995f;
        player.update();
        // player.update(friction);
    }

    void updateNPCs() {
        for (NPCCar n : npcs)
            n.update();
        
        for (NPCCar n : npcs) {
            // NPC traffic light logic
            for (TrafficLight tl : lights) {
                if (n.getRect().intersects(tl.getRect())) {
                    if (tl.state == TrafficLight.State.RED) {
                        if (RAND.nextFloat() < n.breakRedChance) {
                            // This NPC is a rule-breaker, continue as normal
                        } else {
                            n.slowDownForLight();
                        }
                    }
                }
            }
            
            // NPC obstacle/animal collision
            for (Obstacle o : obstacles) {
                if (n.getRect().intersects(o.getRect())) {
                    n.hitObstacle(o);
                }
            }
            for (Animal a : animals) {
                if (n.getRect().intersects(a.getRect()))
                    n.hitAnimal(a);
            }
        }
        
        // Player to NPC collision and risky overtakes
        for (NPCCar n : npcs) {
            if (player.getRect().intersects(n.getRect())) {
                player.collideWithNPC(n);
            } else {
                if (player.isPassing(n)) {
                    if (!n.passedByPlayer) {
                        player.rechargeNitro(8);
                        n.passedByPlayer = true;
                    }
                }
            }
        }
    }

    void updateEntities() {
        for (TrafficLight tl : lights)
            tl.update();
        for (Animal a : animals)
            a.update();
        powerups.removeIf(p -> {
            if (player.getRect().intersects(p.getRect())) {
                if (p.type == PowerUp.Type.NITRO)
                    player.rechargeNitro(30);
                return true;
            }
            return false;
        });
    }

    void updatePolice() {
        if (!policeActive && violationCount >= T.POLICE_TRIGGER) {
            spawnPolice();
            policeActive = true;
        }
        Iterator<PoliceCar> it = police.iterator();
        while (it.hasNext()) {
            PoliceCar pc = it.next();
            pc.pursue(player);
            pc.update();
            if (pc.getRect().intersects(player.getRect())) {
                lastFailReason = "Aapko police ne pakad liya!";
                fines += 200;
                endRace(false);
                return;
            }
        }
    }

    void spawnPolice() {
        PoliceCar pc = new PoliceCar(100 + RAND.nextInt(PANEL_W - 200),
                TRACK_TOP + RAND.nextInt(TRACK_BOTTOM - TRACK_TOP));
        police.add(pc);
    }

    // ---------- Race Logic ----------
    void checkRaceConditions() {
        for (TrafficLight tl : lights) {
            if (player.getRect().intersects(tl.getRect()) && tl.state == TrafficLight.State.RED) {
                 if (player.speed > 0.5f) { // Check if player is actually moving through a red light
                    violationCount++;
                    fines += 100;
                    lastFailReason = "You broke a red signal!";
                    player.applySpeedPenalty(0.6f);
                 }
            }
        }
        for (Obstacle o : obstacles) {
            if (player.getRect().intersects(o.getRect())) {
                player.hitObstacle(o);
            }
        }
        for (Animal a : animals) {
            if (player.getRect().intersects(a.getRect())) {
                player.hitAnimal(a);
                respect = Math.max(0, respect - 5);
            }
        }
        if (player.health <= 0) {
            lastFailReason = "Car destroyed!";
            endRace(false);
            return;
        }
        if (player.y < TRACK_TOP + 10 && !player.crossedLine) {
            player.crossedLine = true;
            player.lapsCompleted++;
            if (player.lapsCompleted >= lapTarget) {
                endRace(true);
                return;
            }
        }
        if (player.y > TRACK_TOP + 50)
            player.crossedLine = false;
    }

    void endRace(boolean success) {
        raceRunning = false;
        screen = Screen.RESULT;
        if (success) {
            int timeReward = Math.max(0, 1000 - (raceTimeMs / 100));
            int respectGain = 20 + RAND.nextInt(10);
            int moneyGain = 200 + Math.max(0, 500 - raceTimeMs / 10);
            money += moneyGain;
            respect += respectGain;
        } else {
            money = Math.max(0, money - 100);
        }
    }

    void applyBasicUpgrade() {
        if (money >= 300) {
            upgrades.engineLevel++;
            money -= 300;
        }
    }

    // ---------- Rendering ----------
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.decode("#3a3a3a"));
        g.fillRect(TRACK_LEFT, TRACK_TOP, TRACK_RIGHT - TRACK_LEFT, TRACK_BOTTOM - TRACK_TOP);
        
        drawRoadLines(g);
        
        drawDesiBackground(g);

        for (Obstacle o : obstacles)
            o.draw(g);
        for (PowerUp p : powerups)
            p.draw(g);
        for (TrafficLight tl : lights)
            tl.draw(g);
        for (Animal a : animals)
            a.draw(g);
        for (NPCCar n : npcs)
            n.draw(g);
        for (PoliceCar pc : police)
            pc.draw(g);
        if (player != null)
            player.draw(g);

        drawHUD(g);

        if (screen == Screen.MENU)
            drawMenuOverlay(g);
        else if (screen == Screen.RESULT)
            drawResultOverlay(g);
        else if (screen == Screen.UPGRADES)
            drawUpgradeOverlay(g);
        else if (screen == Screen.PAUSED)
            drawPauseOverlay(g);
    }
    
    void drawRoadLines(Graphics2D g) {
        g.setColor(Color.white);
        Stroke dashed = new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{15}, 0);
        g.setStroke(dashed);
        g.drawLine(TRACK_LEFT + (TRACK_RIGHT - TRACK_LEFT) / 2, TRACK_TOP, TRACK_LEFT + (TRACK_RIGHT - TRACK_LEFT) / 2, TRACK_BOTTOM);
    }

    void drawDesiBackground(Graphics2D g) {
        g.setColor(new Color(60, 40, 20)); // Brown
        g.fillRect(0, TRACK_TOP, TRACK_LEFT, TRACK_BOTTOM - TRACK_TOP);
        g.fillRect(TRACK_RIGHT, TRACK_TOP, PANEL_W - TRACK_RIGHT, TRACK_BOTTOM - TRACK_TOP);
        g.setColor(new Color(120, 70, 20));
        g.fillRect(60, TRACK_BOTTOM - 30, 80, 30);
        g.setColor(Color.yellow);
        g.drawString("Chai Stall", 70, TRACK_BOTTOM - 10);
    }

    void drawHUD(Graphics2D g) {
        int y = PANEL_H;
        g.setColor(Color.decode("#1f1f1f"));
        g.fillRect(0, y, PANEL_W, HUD_HEIGHT);
        g.setColor(Color.white);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Env: " + environments[selectedEnv] + "   Money: ₹" + money + "   Respect: " + respect, 10, y + 20);
        g.drawString(
                "Lap: " + (player == null ? 0 : player.lapsCompleted) + "/" + lapTarget + "   Health: "
                        + (player == null ? 0 : player.health) + "%   Nitro: " + (player == null ? 0 : player.nitro),
                10, y + 40);
        if (screen == Screen.RACING && lastFailReason.length() > 0) {
            g.setColor(Color.orange);
            g.drawString(lastFailReason, 400, y + 20);
        }
    }

    void drawMenuOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(150, 100, PANEL_W - 300, PANEL_H - 200);
        g.setColor(Color.white);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("Desi Racer Prototype", 420, 140);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.drawString("Select Environment (Up/Down) and press Enter to Start", 320, 170);
        for (int i = 0; i < environments.length; i++) {
            if (i == selectedEnv)
                g.setColor(Color.yellow);
            else
                g.setColor(Color.white);
            g.drawString((i == selectedEnv ? "> " : "  ") + environments[i], 420, 200 + i * 25);
        }
        g.setColor(Color.lightGray);
        g.drawString("M = Toggle deterministic: " + (DETERMINISTIC ? "ON" : "OFF"), 420, 200 + environments.length * 25 + 10);
        g.drawString("Esc = Quit", 420, 200 + environments.length * 25 + 30);
    }

    void drawResultOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(200, 150, PANEL_W - 400, PANEL_H - 300);
        g.setColor(Color.white);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("Race Result", 460, 190);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        String res = player != null && player.lapsCompleted >= lapTarget ? "You Won!" : lastFailReason;
        g.drawString(res, 460, 220);
        g.drawString("Money: ₹" + money + "   Respect: " + respect + "   Fines paid: ₹" + fines, 430, 260);
        g.drawString("Press Enter to go to Upgrades, Esc to return to Menu", 360, 300);
    }

    void drawUpgradeOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(120, 120, PANEL_W - 240, PANEL_H - 240);
        g.setColor(Color.white);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString("Upgrades (Press U to buy engine upgrade for ₹300)", 320, 160);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.drawString("Engine level: " + upgrades.engineLevel + "   Tires: " + upgrades.tireLevel + "   Horn: "
                + upgrades.hornLevel + "   Nitro: " + upgrades.nitroLevel, 320, 190);
        g.drawString("Money: ₹" + money, 320, 220);
        g.drawString("Esc to return to Menu", 320, 250);
    }

    void drawPauseOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, PANEL_W, PANEL_H + HUD_HEIGHT);
        g.setColor(Color.white);
        g.drawString("Paused - Press P to resume", 440, 320);
    }

    // ---------- ENTITY CLASSES ----------
    static class UpgradeData implements Cloneable {
        int engineLevel = 0;
        int tireLevel = 0;
        int hornLevel = 0;
        int nitroLevel = 0;

        @Override
        public UpgradeData clone() {
            try {
                return (UpgradeData) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new InternalError(e);
            }
        }
    }

    abstract class Entity {
        float x, y, w, h;
        Rectangle getRect() {
            return new Rectangle((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
        }
        abstract void update();
        abstract void draw(Graphics2D g);
    }

    // Player car
    class PlayerCar extends Entity {
        float angle = 0;
        float speed = 0;
        int health = 100;
        int nitro = 100;
        int lapsCompleted = 0;
        boolean crossedLine = false;
        int hornCooldown = 0;
        UpgradeData upgrades;
        float engineBase = 12;
        int maxNitro = 100;

        PlayerCar(float x, float y, UpgradeData u) {
            this.x = x;
            this.y = y;
            this.w = 36;
            this.h = 60;
            this.upgrades = u;
            this.engineBase = 12 + upgrades.engineLevel * 2;
            this.maxNitro = 100 + upgrades.nitroLevel * 40;
        }

        void resetForRace() {
            this.x = PANEL_W / 2f;
            this.y = PANEL_H - 140f;
            this.speed = 0;
            this.health = 100;
            this.nitro = 100;
            this.lapsCompleted = 0;
            this.crossedLine = false;
            this.hornCooldown = 0;
            this.engineBase = 12 + upgrades.engineLevel * 2;
            this.maxNitro = 100 + upgrades.nitroLevel * 40;
        }

        void steer(int dir) {
            float steerFactor = 0.5f + upgrades.tireLevel * 0.1f;
            angle += dir * steerFactor;
            angle = Math.max(-10, Math.min(10, angle));
        }

        void accelerate(int on) {
            if (on > 0)
                speed += 0.08f + upgrades.engineLevel * 0.02f;
            else
                speed -= 0.04f;
            speed = Math.max(-3f, Math.min(engineBase, speed));
        }

        void brake(int on) {
            if (on > 0)
                speed *= 0.85f;
            else if (speed < 0)
                speed = 0;
        }

        void update() {
            float friction = rain ? T.RAIN_FRICTION : T.BASE_FRICTION;
            speed *= friction;
            if (rain)
                speed *= 0.997f;
            
            float speedX = (float) (Math.sin(Math.toRadians(angle)) * speed);
            float speedY = (float) (Math.cos(Math.toRadians(angle)) * speed);
            x += speedX * 60 / TARGET_FPS;
            y -= speedY * 60 / TARGET_FPS;

            x = Math.max(TRACK_LEFT + w / 2, Math.min(TRACK_RIGHT - w / 2, x));
            y = Math.max(TRACK_TOP + h / 2, Math.min(TRACK_BOTTOM - h / 2, y));

            if (health < 40)
                speed *= 0.95f;
            if (hornCooldown > 0)
                hornCooldown--;
        }

        @Override
        void draw(Graphics2D g) {
            g.setColor(Color.cyan);
            g.fillRect((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
            g.setColor(Color.black);
            g.drawRect((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
        }

        void honk() {
            if (hornCooldown <= 0) {
                for (NPCCar n : npcs) {
                    float dx = n.x - this.x;
                    float dy = n.y - this.y;
                    float dist = (float) Math.hypot(dx, dy);
                    if (dist < 120) {
                        n.x += (dx > 0 ? 1 : -1) * (10 + upgrades.hornLevel * 5);
                    }
                }
                hornCooldown = 20;
            }
        }

        void useNitro() {
            if (nitro >= 20) {
                speed += T.NITRO_BOOST + upgrades.engineLevel * 0.2f;
                nitro -= 20;
            }
        }

        void collideWithNPC(NPCCar n) {
            speed *= 0.6f;
            health -= 8;
            respect = Math.max(0, respect - 2);
            x -= Math.signum(n.x - x) * 8;
            y += 10;
        }

        boolean isPassing(NPCCar n) {
            if (this.y < n.y && Math.abs(this.x - n.x) < 22 && this.speed > n.speed + 0.5f)
                return true;
            return false;
        }

        void rechargeNitro(int amount) {
            nitro = Math.min(maxNitro, nitro + amount);
        }

        void applySpeedPenalty(float factor) {
            speed *= factor;
        }

        void hitObstacle(Obstacle o) {
            if (!o.hitByPlayer) {
                health -= (o.type == Obstacle.Type.POTHOLE ? 10 : 6);
                speed *= 0.7f;
                o.hitByPlayer = true;
            }
        }

        void hitAnimal(Animal a) {
            if (!a.hit) {
                health -= 12;
                respect = Math.max(0, respect - 8);
                a.hit = true;
            }
        }
    }

    // NPC Car
    static class NPCCar extends Entity {
        float speed = 1.5f;
        boolean wrongSide = false;
        float breakRedChance = 0.25f;
        boolean passedByPlayer = false;
        String label = "NPC";

        NPCCar(float x, float y, float speed) {
            this.x = x;
            this.y = y;
            this.w = 30;
            this.h = 50;
            this.speed = speed;
        }

        static NPCCar randomSpawn(float x, float y, int envIndex, UpgradeData up) {
            NPCCar npc = new NPCCar(x, y, 1.5f + (float) RAND.nextFloat());
            if (envIndex == 0)
                npc.breakRedChance = 0.2f;
            if (envIndex == 1)
                npc.breakRedChance = 0.6f;
            if (RAND.nextFloat() < 0.15)
                npc.wrongSide = true;
            return npc;
        }

        void slowDownForLight() {
            speed *= 0.9f;
        }

        @Override
        void update() {
            float dir = wrongSide ? 1 : -1;
            y += dir * speed * 60 / TARGET_FPS;
            x += Math.sin(System.currentTimeMillis() / 500.0 + x) * 0.2;
            if (y < TRACK_TOP + 30)
                y = TRACK_BOTTOM - 40;
            if (y > TRACK_BOTTOM - 30)
                y = TRACK_TOP + 60;
        }

        @Override
        void draw(Graphics2D g) {
            g.setColor(Color.orange);
            g.fillRect((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
            g.setColor(Color.black);
            g.drawRect((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
        }

        void hitObstacle(Obstacle o) {
            speed *= 0.5f;
        }

        void hitAnimal(Animal a) {
            speed *= 0.7f;
        }
    }

    // Police Car
    static class PoliceCar extends NPCCar {
        PoliceCar(float x, float y) {
            super(x, y, 2.5f);
            this.w = 40;
            this.h = 70;
            this.label = "Police";
        }

        void pursue(PlayerCar player) {
            double angleToPlayer = Math.atan2(player.y - this.y, player.x - this.x);
            this.x += Math.cos(angleToPlayer) * speed;
            this.y += Math.sin(angleToPlayer) * speed;
        }

        @Override
        void draw(Graphics2D g) {
            g.setColor(Color.blue);
            g.fillRect((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
            g.setColor(Color.red);
            g.fillRect((int) (x - w / 2 + 5), (int) (y - h / 2 + 5), 5, 5);
        }
    }

    // Obstacle
    static class Obstacle extends Entity {
        enum Type {
            POTHOLE, SPEED_BREAKER
        }

        Type type;
        boolean hitByPlayer = false;

        Obstacle(float x, float y, Type t) {
            this.x = x;
            this.y = y;
            this.type = t;
            if (t == Type.POTHOLE) {
                this.w = 30;
                this.h = 30;
            } else {
                this.w = 50;
                this.h = 20;
            }
        }

        @Override
        void update() {
            // Static, no update needed
        }

        @Override
        void draw(Graphics2D g) {
            if (type == Type.POTHOLE) {
                g.setColor(new Color(50, 50, 50));
                g.fillOval((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
            } else {
                g.setColor(new Color(100, 100, 100));
                g.fillRect((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
            }
        }
    }

    // Traffic Light
    static class TrafficLight extends Entity {
        enum State {
            RED, YELLOW, GREEN
        }

        State state;
        long lastSwitch;
        int stateDuration = 4000;

        TrafficLight(float x, float y, State s) {
            this.x = x;
            this.y = y;
            this.w = 20;
            this.h = 50;
            this.state = s;
            this.lastSwitch = System.currentTimeMillis();
        }

        @Override
        void update() {
            if (System.currentTimeMillis() - lastSwitch > stateDuration) {
                switch (state) {
                    case RED:
                        state = State.GREEN;
                        break;
                    case GREEN:
                        state = State.RED;
                        break;
                }
                lastSwitch = System.currentTimeMillis();
            }
        }

        @Override
        void draw(Graphics2D g) {
            g.setColor(Color.black);
            g.fillRect((int) x, (int) y, (int) w, (int) h);
            if (state == State.RED) {
                g.setColor(Color.red);
                g.fillOval((int) x + 2, (int) y + 2, 16, 16);
            } else if (state == State.GREEN) {
                g.setColor(Color.green);
                g.fillOval((int) x + 2, (int) y + 32, 16, 16);
            }
        }
    }

    // Animal
    static class Animal extends Entity {
        enum Type {
            DOG, COW
        }

        Type type;
        boolean hit = false;
        float speed;

        Animal(float x, float y, Type t) {
            this.x = x;
            this.y = y;
            this.type = t;
            if (t == Type.DOG) {
                this.w = 15;
                this.h = 20;
                this.speed = 1.0f + RAND.nextFloat();
            } else {
                this.w = 30;
                this.h = 40;
                this.speed = 0.5f;
            }
        }

        @Override
        void update() {
            if (!hit) {
                y -= speed * 60 / TARGET_FPS;
                if (y < TRACK_TOP)
                    y = TRACK_BOTTOM;
            }
        }

        @Override
        void draw(Graphics2D g) {
            if (!hit) {
                if (type == Type.DOG) {
                    g.setColor(new Color(139, 69, 19));
                    g.fillOval((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
                } else {
                    g.setColor(Color.white);
                    g.fillOval((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
                }
            } else {
                g.setColor(Color.red);
                g.drawString("X", (int) x, (int) y);
            }
        }
    }

    // PowerUp
    static class PowerUp extends Entity {
        enum Type {
            NITRO
        }

        Type type;

        PowerUp(float x, float y, Type t) {
            this.x = x;
            this.y = y;
            this.w = 20;
            this.h = 20;
            this.type = t;
        }

        @Override
        void update() {
            // Does not move
        }

        @Override
        void draw(Graphics2D g) {
            if (type == Type.NITRO) {
                g.setColor(Color.green);
                g.fillRect((int) (x - w / 2), (int) (y - h / 2), (int) w, (int) h);
                g.setColor(Color.white);
                g.drawString("N", (int) x - 5, (int) y + 5);
            }
        }
    }
}
