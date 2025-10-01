// Save as DesiRacer.java
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.swing.*;

/**
 * DesiRacer.java
 *
 * Single-file Java Swing game implementing:
 *  - India-style road: potholes (various sizes), water-filled potholes, manholes
 *  - Right-side and wrong-side vehicles (80% vs 20%)
 *  - Partial overlap -> speed drop + shake; full overlap (>80%) -> OUT
 *  - Broken road sections -> balance/wobble effect
 *  - On-screen BR A K E and GEAR+ buttons (mouse/touch)
 *  - Keyboard controls
 *
 * Controls:
 *  - Left/Right: A/D or ←/→
 *  - Accelerate: W or ↑
 *  - Brake: S or ↓ (or hold BRAKE button)
 *  - Gear Up/Down: E / Q (or hold GEAR+ button to temporarily push)
 *  - P: Pause, R: Restart
 *
 * Compile: javac DesiRacer.java
 * Run:     java DesiRacer
 */
public class DesiRacer extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {

    // window
    static final int WIDTH = 480;
    static final int HEIGHT = 720;

    // road layout
    static final int LANE_COUNT = 3;
    static final int ROAD_MARGIN = 40;
    static final int LANE_WIDTH = (WIDTH - ROAD_MARGIN * 2) / LANE_COUNT;

    // player vehicle
    Rectangle player = new Rectangle(WIDTH / 2 - 22, HEIGHT - 150, 44, 80);
    double lateralVel = 0;
    double speed = 0;           // forward "game speed" (affects spawn and scroll)
    int gear = 1;
    final double[] GEAR_MAX = {0, 6, 9, 12, 15, 18}; // px/tick approx
    final double ACCEL = 0.20;
    final double BRAKE_FORCE = 0.6;
    final double FRICTION = 0.05;
    final double SIDE_ACCEL = 0.7;
    final double SIDE_DAMP = 0.85;

    // movement flags
    boolean left = false, right = false, up = false, down = false;
    boolean gearHoldButton = false;
    boolean brakeHoldButton = false;

    // effects
    int slipperyTicks = 0;
    int shakeTicks = 0, shakeMag = 0;
    int wobbleTicks = 0; // for broken road instability

    // stats
    int health = 100;
    boolean alive = true;
    boolean paused = false;
    double distance = 0;
    double bestDistance = 0;

    // obstacles & cracks
    List<Obstacle> obstacles = new ArrayList<>();
    List<RoadCrack> cracks = new ArrayList<>();
    Random rng = new Random();
    int spawnCooldown = 0;

    // on-screen buttons
    Rectangle btnBrake = new Rectangle(24, HEIGHT - 110, 110, 64);
    Rectangle btnGear = new Rectangle(WIDTH - 134, HEIGHT - 110, 110, 64);
    boolean btnBrakePressed = false, btnGearPressed = false;

    // Timer loop
    javax.swing.Timer timer = new javax.swing.Timer(16, this); // ~60fps

    // fonts/colors
    Font hudFont = new Font("SansSerif", Font.BOLD, 16);
    Font titleFont = new Font("SansSerif", Font.BOLD, 28);
    Color roadColor = new Color(45, 45, 45);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("DesiRacer - Desi Road Dash");
            DesiRacer game = new DesiRacer();
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(false);
            f.add(game);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            game.start();
        });
    }

    public DesiRacer() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(18, 18, 22));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        initCracks(); // initial cracked road pieces
    }

    void start() {
        timer.start();
    }

    void resetGame() {
        player.setLocation(WIDTH / 2 - player.width / 2, HEIGHT - 150);
        lateralVel = 0; speed = 0; gear = 1;
        slipperyTicks = 0; shakeTicks = 0; shakeMag = 0; wobbleTicks = 0;
        health = 100; alive = true; paused = false;
        distance = 0; obstacles.clear();
        spawnCooldown = 0;
        btnBrakePressed = false; btnGearPressed = false;
        initCracks();
    }

    // --- Road cracks (broken road) ---
    void initCracks() {
        cracks.clear();
        // create some scattered cracked strips along the road (positions on Y axis)
        for (int y = 80; y < HEIGHT; y += 180) {
            if (rng.nextDouble() < 0.35) {
                int h = 24 + rng.nextInt(24);
                int x = ROAD_MARGIN + rng.nextInt(WIDTH - ROAD_MARGIN*2 - 120);
                cracks.add(new RoadCrack(new Rectangle(x, y, 120 + rng.nextInt(80), h)));
            }
        }
    }

    // --- Main loop ---
    @Override
    public void actionPerformed(ActionEvent e) {
        if (paused) { repaint(); return; }
        if (alive) {
            updatePhysics();
            spawnObstacles();
            updateObstacles();
            handleCollisions();
            distance += Math.max(0, speed * 0.25);
            if (distance > bestDistance) bestDistance = distance;
        }
        repaint();
    }

    void updatePhysics() {
        // acceleration and braking (keyboard + buttons)
        if (btnGearPressed) speed += ACCEL * 1.6;
        else if (up) speed += ACCEL;

        if (btnBrakePressed) speed -= BRAKE_FORCE;
        else if (down) speed -= BRAKE_FORCE * 0.8;

        // natural friction
        speed -= FRICTION;
        if (speed < 0) speed = 0;
        if (speed > GEAR_MAX[gear]) speed = GEAR_MAX[gear];

        // lateral steering with slippery/wobble effects
        double sideAcc = (slipperyTicks > 0) ? SIDE_ACCEL * 0.35 : SIDE_ACCEL;
        if (left) lateralVel -= sideAcc;
        if (right) lateralVel += sideAcc;
        lateralVel *= SIDE_DAMP;

        // wobble from cracks: small randomized lateral pushes
        if (wobbleTicks > 0) {
            lateralVel += (rng.nextDouble() - 0.5) * 1.2;
            wobbleTicks--;
        }

        // apply lateral to player
        player.x += (int)Math.round(lateralVel);
        int minX = ROAD_MARGIN + 6;
        int maxX = WIDTH - ROAD_MARGIN - player.width - 6;
        if (player.x < minX) { player.x = minX; lateralVel = 0; }
        if (player.x > maxX) { player.x = maxX; lateralVel = 0; }

        // slippery tick decrement
        if (slipperyTicks > 0) slipperyTicks--;

        // screen shake tick decrement handled in paint
    }

    void spawnObstacles() {
        if (spawnCooldown > 0) { spawnCooldown--; return; }
        // spawn rate scales with speed
        int baseRate = 38;
        int rate = Math.max(8, baseRate - (int)(speed * 2));
        spawnCooldown = rate;

        double r = rng.nextDouble();
        Obstacle.Type type;
        if (r < 0.26) type = Obstacle.Type.POTHOLE;
        else if (r < 0.36) type = Obstacle.Type.WATER_PUDDLE;
        else if (r < 0.44) type = Obstacle.Type.MANHOLE;
        else type = Obstacle.Type.VEHICLE;

        int lane = rng.nextInt(LANE_COUNT);
        int baseX = ROAD_MARGIN + lane * LANE_WIDTH + (LANE_WIDTH - 40) / 2;

        Obstacle o = new Obstacle(type);
        // set sizes & properties
        if (type == Obstacle.Type.VEHICLE) {
            int w = 46, h = 86;
            o.rect = new Rectangle(baseX, -h, w, h);
            // 80% same direction (top->down), 20% wrong-side (bottom->up)
            if (rng.nextDouble() < 0.8) {
                o.vy = (int)(4 + speed + rng.nextInt(3));
            } else {
                o.vy = -(int)(6 + speed + rng.nextInt(4));
                o.rect.y = HEIGHT + h;
            }
            o.isDangerousVehicle = true;
        } else if (type == Obstacle.Type.POTHOLE) {
            // sizes: 70% small, 20% med, 10% large
            int t = rng.nextInt(10);
            if (t < 7) { o.rect = new Rectangle(baseX, -18, 44, 18); }
            else if (t < 9) { o.rect = new Rectangle(baseX - 10, -26, 64, 26); }
            else { o.rect = new Rectangle(baseX - 20, -34, 84, 34); }
            o.vy = (int)(3 + speed/4);
            o.filledWithWater = rng.nextDouble() < 0.35; // some potholes have water
        } else if (type == Obstacle.Type.WATER_PUDDLE) {
            o.rect = new Rectangle(baseX - 8, -28, 60, 28);
            o.vy = (int)(3 + speed/4);
            o.filledWithWater = true;
        } else { // MANHOLE
            o.rect = new Rectangle(baseX+6, -34, 36, 34);
            o.vy = (int)(3 + speed/4);
            o.isManhole = true;
            o.filledWithWater = rng.nextDouble() < 0.25;
        }
        obstacles.add(o);
    }

    void updateObstacles() {
        Iterator<Obstacle> it = obstacles.iterator();
        while (it.hasNext()) {
            Obstacle o = it.next();
            o.rect.y += o.vy;
            // small horizontal jitter for vehicles
            if (o.isDangerousVehicle) {
                if (rng.nextDouble() < 0.02) o.rect.x += (rng.nextBoolean() ? 1 : -1);
            }
            // remove off-screen
            if (o.rect.y > HEIGHT + 120 || o.rect.y < -240) it.remove();
        }
    }

    void handleCollisions() {
        // broken road: if player overlapping a crack -> wobble effect
        for (RoadCrack rc : cracks) {
            if (player.intersects(rc.rect)) {
                wobbleTicks = 18;
                shake(3);
            }
        }

        // obstacles collisions
        Iterator<Obstacle> it = obstacles.iterator();
        while (it.hasNext()) {
            Obstacle o = it.next();
            if (player.intersects(o.rect)) {
                double overlapRatio = overlapArea(player, o.rect) / ((double) player.width * player.height);
                // behavior based on type
                if (o.type == Obstacle.Type.POTHOLE) {
                    if (o.filledWithWater) {
                        if (overlapRatio > 0.80) { // fully submerged
                            alive = false; return;
                        } else {
                            speed *= 0.55;
                            shake(6);
                            health -= 8;
                        }
                    } else {
                        if (overlapRatio > 0.80) { alive = false; return; }
                        else {
                            speed *= 0.7;
                            shake(5);
                            health -= 6;
                        }
                    }
                    it.remove();
                } else if (o.type == Obstacle.Type.WATER_PUDDLE) {
                    if (overlapRatio > 0.80) { alive = false; return; }
                    slipperyTicks = 110; // slippery for a while
                    shake(4);
                    health -= 5;
                    it.remove();
                } else if (o.type == Obstacle.Type.MANHOLE) {
                    if (overlapRatio > 0.80) { alive = false; return; }
                    else {
                        speed *= 0.5;
                        shake(7);
                        health -= 12;
                    }
                    it.remove();
                } else if (o.type == Obstacle.Type.VEHICLE) {
                    // vehicle collision: crash immediately (unless tiny overlap)
                    if (overlapRatio > 0.15) { alive = false; return; }
                    else {
                        // glancing hit: knock sideways and drop speed a bit
                        lateralVel += (player.x < o.rect.x) ? -6 : 6;
                        speed *= 0.5;
                        shake(8);
                        health -= 20;
                    }
                    it.remove();
                }
            }
        }

        if (health <= 0) { alive = false; }
    }

    double overlapArea(Rectangle a, Rectangle b) {
        int x1 = Math.max(a.x, b.x);
        int y1 = Math.max(a.y, b.y);
        int x2 = Math.min(a.x + a.width, b.x + b.width);
        int y2 = Math.min(a.y + a.height, b.y + b.height);
        if (x2 <= x1 || y2 <= y1) return 0;
        return (x2 - x1) * (y2 - y1);
    }

    void shake(int magnitude) {
        shakeMag = magnitude;
        shakeTicks = 12;
    }

    // --- Rendering ---
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        // screen shake
        if (shakeTicks > 0) {
            int dx = rng.nextInt(shakeMag * 2 + 1) - shakeMag;
            int dy = rng.nextInt(shakeMag * 2 + 1) - shakeMag;
            g2.translate(dx, dy);
            shakeTicks--;
        }

        drawBackground(g2);
        drawRoad(g2);
        drawCracks(g2);
        drawObstacles(g2);
        drawPlayer(g2);
        drawHUD(g2);
        drawButtons(g2);

        if (!alive) drawGameOver(g2);
        if (paused) drawPaused(g2);

        g2.dispose();
    }

    void drawBackground(Graphics2D g2) {
        // simple gradient sky
        GradientPaint gp = new GradientPaint(0, 0, new Color(24, 24, 30), 0, HEIGHT, new Color(8, 8, 12));
        g2.setPaint(gp);
        g2.fillRect(0, 0, WIDTH, HEIGHT);
    }

    void drawRoad(Graphics2D g2) {
        // main road
        g2.setColor(roadColor);
        g2.fillRect(ROAD_MARGIN, 0, WIDTH - ROAD_MARGIN * 2, HEIGHT);

        // lane stripes
        g2.setColor(new Color(240, 230, 140));
        int stripeHeight = 24;
        for (int i = 1; i < LANE_COUNT; i++) {
            int x = ROAD_MARGIN + i * LANE_WIDTH;
            for (int y = -40; y < HEIGHT + 40; y += 40) {
                g2.fillRect(x - 2, y + (int)(distance % 40), 4, 18);
            }
        }

        // road edges
        g2.setColor(new Color(80, 80, 80));
        g2.fillRect(ROAD_MARGIN - 6, 0, 6, HEIGHT);
        g2.fillRect(WIDTH - ROAD_MARGIN, 0, 6, HEIGHT);
    }

    void drawCracks(Graphics2D g2) {
        g2.setColor(new Color(200, 200, 200, 80));
        for (RoadCrack rc : cracks) {
            g2.fill(rc.rect);
            g2.setColor(new Color(40, 40, 40, 120));
            g2.draw(rc.rect);
            g2.setColor(new Color(200, 200, 200, 80));
        }
    }

    void drawObstacles(Graphics2D g2) {
        for (Obstacle o : obstacles) {
            switch (o.type) {
                case POTHOLE:
                    if (o.filledWithWater) g2.setColor(new Color(48, 110, 180));
                    else g2.setColor(new Color(95, 64, 42));
                    g2.fillOval(o.rect.x, o.rect.y, o.rect.width, o.rect.height);
                    g2.setColor(new Color(0, 0, 0, 90));
                    g2.drawOval(o.rect.x + 4, o.rect.y + 4, o.rect.width - 8, o.rect.height - 8);
                    break;
                case WATER_PUDDLE:
                    g2.setColor(new Color(60, 130, 200));
                    g2.fillOval(o.rect.x, o.rect.y, o.rect.width, o.rect.height);
                    g2.setColor(new Color(255, 255, 255, 120));
                    g2.drawArc(o.rect.x + 6, o.rect.y + 6, o.rect.width - 12, o.rect.height - 12, 0, 180);
                    break;
                case MANHOLE:
                    g2.setColor(new Color(23, 23, 23));
                    g2.fillOval(o.rect.x, o.rect.y, o.rect.width, o.rect.height);
                    g2.setColor(new Color(100, 100, 100));
                    g2.drawOval(o.rect.x + 3, o.rect.y + 3, o.rect.width - 6, o.rect.height - 6);
                    break;
                case VEHICLE:
                    // green for right-side, red-ish for wrong-side (approaching)
                    if (o.vy > 0) g2.setColor(new Color(60, 140, 80)); // same direction
                    else g2.setColor(new Color(180, 60, 60)); // wrong side
                    g2.fillRoundRect(o.rect.x, o.rect.y, o.rect.width, o.rect.height, 10, 10);
                    g2.setColor(new Color(230, 230, 255, 200));
                    g2.fillRect(o.rect.x + 6, o.rect.y + o.rect.height - 36, o.rect.width - 12, 22);
                    break;
            }
        }
    }

    void drawPlayer(Graphics2D g2) {
        // simple car representation with small tilt if lateralVel non-zero
        g2.setColor(new Color(220, 50, 60));
        g2.fillRoundRect(player.x, player.y, player.width, player.height, 12, 12);
        // windows
        g2.setColor(new Color(220, 230, 250, 200));
        g2.fillRoundRect(player.x + 6, player.y + 12, player.width - 12, 22, 8, 8);
    }

    void drawHUD(Graphics2D g2) {
        g2.setFont(hudFont);
        g2.setColor(Color.WHITE);
        g2.drawString("Speed: " + (int)(speed * 6), 16, 26);
        g2.drawString("Gear: " + gear, 16, 46);
        g2.drawString("Health: " + health, 16, 66);
        g2.drawString("Distance: " + (int) distance, 16, 86);
        g2.drawString("Best: " + (int) bestDistance, 16, 106);

        if (slipperyTicks > 0) {
            g2.setColor(new Color(120, 200, 255));
            g2.drawString("SLIPPERY!", 16, 130);
        }
    }

    void drawButtons(Graphics2D g2) {
        // Brake
        g2.setColor(btnBrakePressed ? new Color(180, 30, 30) : new Color(60, 60, 60));
        g2.fillRoundRect(btnBrake.x, btnBrake.y, btnBrake.width, btnBrake.height, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.drawString("BRAKE", btnBrake.x + 22, btnBrake.y + 38);

        // Gear+
        g2.setColor(btnGearPressed ? new Color(35, 120, 220) : new Color(60, 60, 60));
        g2.fillRoundRect(btnGear.x, btnGear.y, btnGear.width, btnGear.height, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString("GEAR+", btnGear.x + 18, btnGear.y + 38);
    }

    void drawGameOver(Graphics2D g2) {
        g2.setFont(titleFont);
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(WIDTH / 2 - 180, HEIGHT / 2 - 80, 360, 140, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString("GAME OVER", WIDTH / 2 - 90, HEIGHT / 2 - 20);
        g2.setFont(hudFont);
        g2.drawString("Distance: " + (int) distance, WIDTH / 2 - 70, HEIGHT / 2 + 10);
        g2.drawString("Press R to Restart", WIDTH / 2 - 80, HEIGHT / 2 + 40);
    }

    void drawPaused(Graphics2D g2) {
        g2.setFont(titleFont);
        g2.setColor(new Color(255, 220, 0));
        g2.drawString("PAUSED", WIDTH / 2 - 70, HEIGHT / 2 - 20);
    }

    // --- Input handlers ---
    @Override public void keyTyped(KeyEvent e) {}
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT: case KeyEvent.VK_A: left = true; break;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: right = true; break;
            case KeyEvent.VK_UP: case KeyEvent.VK_W: up = true; break;
            case KeyEvent.VK_DOWN: case KeyEvent.VK_S: down = true; break;
            case KeyEvent.VK_E: gear = Math.min(5, gear + 1); break;
            case KeyEvent.VK_Q: gear = Math.max(1, gear - 1); break;
            case KeyEvent.VK_P: paused = !paused; break;
            case KeyEvent.VK_R: resetGame(); break;
        }
    }
    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT: case KeyEvent.VK_A: left = false; break;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: right = false; break;
            case KeyEvent.VK_UP: case KeyEvent.VK_W: up = false; break;
            case KeyEvent.VK_DOWN: case KeyEvent.VK_S: down = false; break;
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        Point p = e.getPoint();
        if (btnBrake.contains(p)) { btnBrakePressed = true; brakeHoldButton = true; }
        if (btnGear.contains(p))  { btnGearPressed = true; gearHoldButton = true; }
    }
    @Override
    public void mouseReleased(MouseEvent e) {
        btnBrakePressed = false; btnGearPressed = false;
        brakeHoldButton = false; gearHoldButton = false;
    }
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseDragged(MouseEvent e) {
        // allow dragging finger across buttons: treat as pressed if pointer inside
        Point p = e.getPoint();
        btnBrakePressed = btnBrake.contains(p);
        btnGearPressed = btnGear.contains(p);
        brakeHoldButton = btnBrakePressed;
        gearHoldButton = btnGearPressed;
    }
    @Override public void mouseMoved(MouseEvent e) {}

    // --- Inner classes ---
    static class Obstacle {
        enum Type { POTHOLE, WATER_PUDDLE, MANHOLE, VEHICLE }
        Type type;
        Rectangle rect;
        int vy = 4;
        boolean filledWithWater = false;
        boolean isManhole = false;
        boolean isDangerousVehicle = false;
        Obstacle(Type t) { this.type = t; }
    }

    static class RoadCrack {
        Rectangle rect;
        RoadCrack(Rectangle r) { this.rect = r; }
    }
}
