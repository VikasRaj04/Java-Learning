/*
Save as: AdvancedApplet.java
Run (JDK8): appletviewer AdvancedApplet.java

<html>
  <body>
    <applet code="AdvancedApplet.class" width="640" height="420">
      <param name="count" value="8">
      <param name="speed" value="10">
    </applet>
  </body>
</html>
*/

import java.applet.Applet;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class AdvancedApplet extends Applet implements Runnable, MouseListener, MouseMotionListener {
    static class Ball {
        float x, y, dx, dy, r;
        Color c;
        Ball(float x, float y, float dx, float dy, float r, Color c) {
            this.x=x; this.y=y; this.dx=dx; this.dy=dy; this.r=r; this.c=c;
        }
    }

    private final java.util.List<Ball> balls = Collections.synchronizedList(new ArrayList<>());
    private Thread animator;
    private Image offscreen;
    private Graphics offg;
    private volatile boolean running = true;
    private int delay = 16; // ~60 FPS
    private int dragIndex = -1;

    public void init() {
        setBackground(Color.black);
        setForeground(Color.white);
        addMouseListener(this);
        addMouseMotionListener(this);

        int count = readIntParam("count", 5);
        int speed = readIntParam("speed", 8);
        Random rnd = new Random();

        for (int i=0; i<count; i++) {
            float r = 12 + rnd.nextInt(20);
            float x = r + rnd.nextInt(Math.max(1, getWidth()-40));
            float y = r + rnd.nextInt(Math.max(1, getHeight()-40));
            float dx = (rnd.nextFloat()*2-1)*speed;
            float dy = (rnd.nextFloat()*2-1)*speed;
            Color c = new Color(rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            balls.add(new Ball(x,y,dx,dy,r,c));
        }
    }

    private int readIntParam(String name, int def){
        try { return Integer.parseInt(getParameter(name)); } catch(Exception e){ return def; }
    }

    public void start() {
        running = true;
        animator = new Thread(this, "Animator");
        animator.start();
    }

    public void stop() {
        running = false;
        animator = null;
    }

    public void run() {
        while (running) {
            updatePhysics();
            repaint();
            try { Thread.sleep(delay); } catch (InterruptedException ignored) {}
        }
    }

    private void updatePhysics() {
        synchronized (balls) {
            int w = getWidth(), h = getHeight();
            for (Ball b : balls) {
                b.x += b.dx * 0.03f;
                b.y += b.dy * 0.03f;
                if (b.x - b.r < 0) { b.x = b.r; b.dx = -b.dx; }
                if (b.x + b.r > w) { b.x = w - b.r; b.dx = -b.dx; }
                if (b.y - b.r < 0) { b.y = b.r; b.dy = -b.dy; }
                if (b.y + b.r > h) { b.y = h - b.r; b.dy = -b.dy; }
            }
        }
    }

    public void update(Graphics g) { paint(g); } // no flicker

    public void paint(Graphics g) {
        if (offscreen == null || offscreen.getWidth(null) != getWidth() || offscreen.getHeight(null) != getHeight()) {
            offscreen = createImage(getWidth(), getHeight());
            offg = offscreen.getGraphics();
        }

        // clear
        offg.setColor(getBackground());
        offg.fillRect(0,0,getWidth(),getHeight());

        // title
        offg.setColor(getForeground());
        offg.setFont(new Font("Consolas", Font.BOLD, 16));
        offg.drawString("Advanced Applet: Bouncing Balls (click to add, drag to move, right-click to remove)", 10, 20);

        // draw balls
        synchronized (balls) {
            for (Ball b : balls) {
                offg.setColor(b.c);
                offg.fillOval((int)(b.x-b.r), (int)(b.y-b.r), (int)(2*b.r), (int)(2*b.r));
            }
        }

        // blit
        g.drawImage(offscreen, 0, 0, null);
    }

    // Mouse interactions: add / drag / remove
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) { // add
            Random rnd = new Random();
            float r = 15 + rnd.nextInt(15);
            float dx = (rnd.nextFloat()*2-1)*10;
            float dy = (rnd.nextFloat()*2-1)*10;
            Color c = new Color(rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            balls.add(new Ball(e.getX(), e.getY(), dx, dy, r, c));
        } else if (e.getButton() == MouseEvent.BUTTON3) { // remove nearest
            synchronized (balls) {
                int idx = nearestBall(e.getX(), e.getY());
                if (idx >= 0) balls.remove(idx);
            }
        }
    }

    public void mousePressed(MouseEvent e) {
        synchronized (balls) { dragIndex = nearestBall(e.getX(), e.getY()); }
    }
    public void mouseReleased(MouseEvent e) { dragIndex = -1; }
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    public void mouseDragged(MouseEvent e) {
        if (dragIndex >= 0) {
            synchronized (balls) {
                Ball b = balls.get(dragIndex);
                b.x = e.getX(); b.y = e.getY();
                b.dx = 0; b.dy = 0;
            }
        }
    }
    public void mouseMoved(MouseEvent e) {}

    private int nearestBall(int x, int y) {
        int idx = -1; double best = Double.MAX_VALUE;
        for (int i=0;i<balls.size();i++) {
            Ball b = balls.get(i);
            double d = (b.x-x)*(b.x-x) + (b.y-y)*(b.y-y);
            if (d < best) { best = d; idx = i; }
        }
        return idx;
    }
}
