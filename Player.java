import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.*;

public class Player {
    private int x, y;
    private int width = 40, height = 60;
    private int dx = 0, dy = 0;
    private boolean left, right, jumping;
    private boolean onGround = false;

    private final int SPEED = 4;
    private final int JUMP_STRENGTH = -15;
    private final int GRAVITY = 1;
    private final int MAX_FALL_SPEED = 10;
	
	private int maxHealth = 100;
	private int health = maxHealth;
	private long lastHitTime = 0;
	private int invincibilityDuration = 1000; // ms
	
	private boolean dead = false;
	private long deathTime = 0;

	private Checkpoint currentCheckpoint;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }
	
	public int getX()
	{
		return x;
	}
	
	public long getDeathTime()
	{
		return deathTime;
	}
	
	public void setCheckpoint(Checkpoint c)
	{
		currentCheckpoint=c;
	}
	
	public Rectangle getBounds() {
		return new Rectangle(x, y, width, height);
	}
	
	public void checkForCheckpoint(ArrayList<Checkpoint> checkpoints) {
		for (Checkpoint c : checkpoints) {
			if (getBounds().intersects(new Rectangle(c.getX(), c.getY(), 10, 10))) {
				if (!c.isReached()) {
					c.setReached(true);
					currentCheckpoint = c; // Update to the latest checkpoint
					System.out.println("Checkpoint reached!");
				}
			}
		}
	}
	
	public void checkEnemyCollisions(ArrayList<Enemy> enemies) {
		Rectangle playerBounds = getBounds();

		for (Enemy enemy : enemies) {
			if (!enemy.isAlive()) continue;

			Rectangle enemyBounds = enemy.getBounds();

			if (playerBounds.intersects(enemyBounds)) {
				Rectangle intersect = playerBounds.intersection(enemyBounds);

				// Vertical collision (likely from above)
				if (intersect.height < intersect.width) {
					if (dy > 0 && playerBounds.getMaxY() <= enemyBounds.getMaxY()) {
						// Player is falling onto the enemy — kill the enemy
						enemy.die();
						dy = -10; // Bounce the player up a bit
					} else {
						// Hit enemy from below — optional behavior (e.g., bounce or damage)
						takeDamage(10);
					}
				} else {
					// Horizontal collision — block movement
					if (dx > 0) {
						// Moving right into enemy
						x = enemyBounds.x - getBounds().width;
					} else if (dx < 0) {
						// Moving left into enemy
						x = enemyBounds.x + enemyBounds.width;
					}
					dx = 0; // Stop movement
					enemy.turnAround();
					takeDamage(10); // Optional: damage on side collision
				}
			}
		}
	}

	public void takeDamage(int amount) {
		long now = System.currentTimeMillis();
		if (now - lastHitTime >= invincibilityDuration && !dead) {
			health -= amount;
			lastHitTime = now;
			if (health <= 0) {
				die();
			}
		}
	}
	
	public void respawn(int spawnX, int spawnY) {
		if (currentCheckpoint != null) {
			x = currentCheckpoint.getX();
			y = currentCheckpoint.getY();
		}
		dx = 0;
		dy = 0;
		health = maxHealth;
		dead = false;
		lastHitTime = 0;
	}

	public void die() {
		dead = true;
		deathTime = System.currentTimeMillis();
		System.out.println("Player died!");
	}

	public boolean isDead() {
		return dead;
	}

	public int getHealth() {
		return health;
	}

	public int getMaxHealth() {
		return maxHealth;
	}

	public void update(ArrayList<Platform> platforms) {
		if(y>GamePanel.HEIGHT)
			die();
		dx = 0;
		if (left) dx -= SPEED;
		if (right) dx += SPEED;

		if (onGround) {
			if(jumping)
			{
				dy = JUMP_STRENGTH;
				onGround = false;
			}
		}
		else {
			dy += GRAVITY;
			if (dy > MAX_FALL_SPEED) dy = MAX_FALL_SPEED;
		}

		x += dx;
		if(x<0)
			x=0;

		y += dy;
		onGround = false;

		Rectangle playerBounds = new Rectangle(x, y, width, height);
		for (Platform p : platforms) {
			Rectangle plat = p.getBounds();
			if (playerBounds.intersects(plat)) {
				Rectangle intersect = playerBounds.intersection(plat);

				if (intersect.height < intersect.width) {
					int platTop=plat.y - height;
					// Vertical collision
					if (y<plat.y) {
						y = platTop;
						dy = 0;
						onGround=true;
					} else {
						y = plat.y + plat.height;
						dy = 0;
					}
				} else {
					dx=0;
					if (x<plat.x) x = plat.x - width;
					else x = plat.x + plat.width;
				}
				playerBounds.setBounds(x, y, width, height); // update after correction
			}
		}
	}

    public void draw(Graphics g, int camX) {
        g.setColor(Color.PINK);
        g.fillRect(x - camX, y, width, height);
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT) left = true;
        if (k == KeyEvent.VK_RIGHT) right = true;
        if (k == KeyEvent.VK_SPACE) jumping = true;
    }

    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT) left = false;
        if (k == KeyEvent.VK_RIGHT) right = false;
        if (k == KeyEvent.VK_SPACE) jumping = false;
    }
}
