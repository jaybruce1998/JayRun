import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;


public class GamePanel extends JPanel implements Runnable, KeyListener {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    private Thread thread;
    private boolean running = false;

    private Player player;
	
	private ArrayList<Platform> platforms;
	private ArrayList<BackgroundLayer> backgroundLayers;
	private ArrayList<Enemy> enemies;
	private ArrayList<Checkpoint> checkpoints;

	private int cameraX = 0;
	
	private int spawnX = 100, spawnY = HEIGHT - 150; // checkpoint
	private int respawnDelay = 2000; // ms

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        requestFocus();
        addKeyListener(this);
    }

    public void startGame() {
        player = new Player(100, 420);
		
		platforms = new ArrayList<>();
		platforms.add(new Platform(0, HEIGHT - 50, 2000, 50)); // Ground
		platforms.add(new Platform(300, HEIGHT - 150, 100, 20));
		platforms.add(new Platform(500, HEIGHT - 250, 110, 20));
		platforms.add(new Platform(800, HEIGHT - 180, 150, 20));
		
		backgroundLayers = new ArrayList<>();
		/*backgroundLayers.add(new BackgroundLayer(new Color(135, 206, 235), 0));   // Sky (static)
		backgroundLayers.add(new BackgroundLayer(new Color(100, 155, 100), 2));   // Distant trees
		backgroundLayers.add(new BackgroundLayer(new Color(34, 139, 34), 5));*/     // Closer trees

		enemies = new ArrayList<>();
		enemies.add(new Enemy(320, HEIGHT - 190));
		enemies.add(new Enemy(520, HEIGHT - 290));
		
		checkpoints = new ArrayList<>();
		checkpoints.add(new Checkpoint(200, HEIGHT - 150));  // First checkpoint
		checkpoints.add(new Checkpoint(500, HEIGHT - 250));  // Second checkpoint
		checkpoints.add(new Checkpoint(800, HEIGHT - 150));  // Third checkpoint

		player.setCheckpoint(checkpoints.get(0));  // Start at the first checkpoint

        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void run() {
        long lastTime = System.nanoTime();
        double nsPerUpdate = 1000000000.0 / 60; // 60 updates/sec

        double delta = 0;
        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerUpdate;
            lastTime = now;

            while (delta >= 1) {
                update();
                delta--;
            }

            repaint();
        }
    }

	private void update() {
		cameraX = player.getX() - WIDTH / 2;
		if (cameraX < 0) cameraX = 0;
		
		if (!player.isDead()) {
			player.update(platforms);
			player.checkForCheckpoint(checkpoints);  // Check for checkpoints
			for (Enemy e : enemies) {
				e.update(platforms);
			}
			player.checkEnemyCollisions(enemies);

			// Check fireball-enemy collisions
			for (Fireball fb : player.getFireballs()) {
				for (Enemy e : enemies) {
					fb.checkEnemyHit(e);
				}
			}
		} else {
			long now = System.currentTimeMillis();
			if (now - player.getDeathTime() >= respawnDelay) {
				for(Enemy e: enemies)
					e.resurrect();
				player.respawn(spawnX, spawnY);
			}
		}
	}

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.CYAN);
        g.fillRect(0, 0, WIDTH, HEIGHT); // Background

		//these need to go first or they cover the foreground!
		for (BackgroundLayer layer : backgroundLayers) {
			layer.draw(g, cameraX, WIDTH, HEIGHT);
		}
		for (Platform p : platforms) {
			p.draw(g, cameraX);
		}
		for (Enemy e : enemies) {
			e.draw(g, cameraX);
		}
		for (Checkpoint c : checkpoints) {
			c.draw(g, cameraX);  // Draw the checkpoint markers
		}

        player.draw(g, cameraX);
		for (Fireball fb : player.getFireballs()) {
			fb.draw(g, cameraX);
		}
		
		// Health bar
		int barWidth = 200;
		int barHeight = 20;
		int hp = player.getHealth();
		int maxHp = player.getMaxHealth();

		g.setColor(Color.GRAY);
		g.fillRect(20, 20, barWidth, barHeight);

		g.setColor(Color.RED);
		g.fillRect(20, 20, (int)((hp / (double) maxHp) * barWidth), barHeight);

		g.setColor(Color.BLACK);
		g.drawRect(20, 20, barWidth, barHeight);
		g.drawString("HP: " + hp + " / " + maxHp, 25, 35);

		if (player.isDead()) {
			g.setColor(new Color(0, 0, 0, 180)); // translucent black
			g.fillRect(0, 0, WIDTH, HEIGHT);

			g.setColor(Color.WHITE);
			g.setFont(new Font("Arial", Font.BOLD, 32));
			g.drawString("You Died", WIDTH / 2 - 80, HEIGHT / 2 - 20);

			g.setFont(new Font("Arial", Font.PLAIN, 16));
			g.drawString("Respawning...", WIDTH / 2 - 60, HEIGHT / 2 + 10);
		}

    }

    // Input Handling
    public void keyPressed(KeyEvent e) {
        player.keyPressed(e);
    }

    public void keyReleased(KeyEvent e) {
        player.keyReleased(e);
    }

    public void keyTyped(KeyEvent e) {}
}
