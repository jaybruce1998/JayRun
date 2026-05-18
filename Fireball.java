import java.awt.*;
import java.util.ArrayList;

public class Fireball {
    private int x, y;
    private int width = 10, height = 10;
    private int dx;
    private int dy = 0;
    private boolean alive = true;
    private int distanceTraveled = 0;

    private static final int SPEED = 8;
    private static final int GRAVITY = 1;
    private static final int BOUNCE_STRENGTH = -8;
    private static final int MAX_DISTANCE = 600;
    private static final int MAX_FALL_SPEED = 10;

    public Fireball(int x, int y, boolean facingRight) {
        this.x = x;
        this.y = y;
        this.dx = facingRight ? SPEED : -SPEED;
    }

    public void update(ArrayList<Platform> platforms) {
        dy += GRAVITY;
        if (dy > MAX_FALL_SPEED) dy = MAX_FALL_SPEED;

        x += dx;
        y += dy;
        distanceTraveled += Math.abs(dx);

        if (distanceTraveled >= MAX_DISTANCE || y > GamePanel.HEIGHT) {
            alive = false;
            return;
        }

        Rectangle fbBounds = new Rectangle(x, y, width, height);
        for (Platform p : platforms) {
            Rectangle plat = p.getBounds();
            if (fbBounds.intersects(plat)) {
                Rectangle intersect = fbBounds.intersection(plat);
                if (intersect.height < intersect.width) {
                    if (y < plat.y) {
                        y = plat.y - height;
                        dy = BOUNCE_STRENGTH;
                    } else {
                        y = plat.y + plat.height;
                        dy = 0;
                    }
                } else {
                    alive = false;
                }
                fbBounds.setBounds(x, y, width, height);
            }
        }
    }

    public boolean checkEnemyHit(Enemy enemy) {
        if (!alive || !enemy.isAlive()) return false;
        if (getBounds().intersects(enemy.getBounds())) {
            enemy.die();
            alive = false;
            return true;
        }
        return false;
    }

    public boolean isAlive() {
        return alive;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics g, int camX) {
        if (!alive) return;
        g.setColor(Color.ORANGE);
        g.fillOval(x - camX, y, width, height);
        g.setColor(Color.YELLOW);
        g.fillOval(x - camX + 2, y + 2, width - 4, height - 4);
    }
}
