import java.awt.*;

public class BackgroundLayer {
    private Color color;
    private int scrollSpeed; // Relative to cameraX, 0 = static, 1 = full speed

    public BackgroundLayer(Color color, int scrollSpeed) {
        this.color = color;
        this.scrollSpeed = scrollSpeed;
    }

    public void draw(Graphics g, int camX, int width, int height) {
        int xOffset = camX * scrollSpeed / 10;

        g.setColor(color);
        g.fillRect(-xOffset, 0, width * 2, height); // Draw large enough to cover screen
    }
}
