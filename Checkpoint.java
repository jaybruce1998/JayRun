import java.awt.*;

public class Checkpoint {
    private int x, y;
    private boolean reached = false;

    public Checkpoint(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setReached(boolean reached) {
        this.reached = reached;
    }

    public boolean isReached() {
        return reached;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void draw(Graphics g, int camX) {
        if (reached) {
            g.setColor(Color.GREEN);
        } else {
            g.setColor(Color.RED);
        }
        g.fillRect(x - camX, y, 10, 10);  // Small rectangle as checkpoint marker
    }
}
