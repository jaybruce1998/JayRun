import java.awt.*;
import java.util.List;

public class Enemy {
    private int x, y;
    private int width = 30, height = 40;
    private int dx = 2;
	private boolean alive=true;

    public Enemy(int x, int y) {
        this.x = x;
        this.y = y;
    }

	public void turnAround()
	{
		dx=-dx;
	}
	
	public void resurrect()
	{
		alive=true;
	}

    public void update(List<Platform> platforms) {
        x += dx;

        // Simple patrol logic: reverse direction when hitting platform edges
        Rectangle bounds = new Rectangle(x, y + height, width, 1);
        boolean onGround = false;

        for (Platform p : platforms) {
            if (bounds.intersects(p.getBounds())) {
                onGround = true;
                break;
            }
        }

        if (!onGround) {
            dx = -dx; // Turn around if walking off platform
            x += dx;  // Move back immediately
        }
    }

    public boolean isAlive() {
        return alive;
    }

    public void die() {
        alive = false;
    }

    public void draw(Graphics g, int camX) {
        if (!alive) return;
        // Draw enemy sprite or rectangle
        g.setColor(Color.RED);
        g.fillRect(x-camX, y, width, height);
    }
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
