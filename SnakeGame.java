import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.LinkedList;
import java.util.Random;

public class SnakeGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake Game");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new GamePanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

class GamePanel extends JPanel implements ActionListener {
    private static final int TILE_SIZE = 25;
    private static final int GRID_WIDTH = 24;
    private static final int GRID_HEIGHT = 24;
    private static final int PANEL_WIDTH = TILE_SIZE * GRID_WIDTH;
    private static final int PANEL_HEIGHT = TILE_SIZE * GRID_HEIGHT;
    private static final int INITIAL_DELAY = 120;

    private final LinkedList<Point> snake = new LinkedList<>();
    private final Random random = new Random();
    private final Timer timer = new Timer(INITIAL_DELAY, this);

    private Point food;
    private Direction direction = Direction.RIGHT;
    private Direction nextDirection = Direction.RIGHT;
    private boolean running = false;
    private boolean gameOver = false;
    private int score = 0;

    GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(new Color(30, 30, 30));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                updateDirection(event.getKeyCode());
                if (!running && gameOver && event.getKeyCode() == KeyEvent.VK_ENTER) {
                    startGame();
                }
            }
        });
        startGame();
    }

    private void startGame() {
        snake.clear();
        snake.add(new Point(GRID_WIDTH / 2, GRID_HEIGHT / 2));
        snake.add(new Point(GRID_WIDTH / 2 - 1, GRID_HEIGHT / 2));
        snake.add(new Point(GRID_WIDTH / 2 - 2, GRID_HEIGHT / 2));
        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        score = 0;
        gameOver = false;
        running = true;
        spawnFood();
        timer.start();
        requestFocusInWindow();
    }

    private void spawnFood() {
        Point newFood;
        do {
            newFood = new Point(random.nextInt(GRID_WIDTH), random.nextInt(GRID_HEIGHT));
        } while (snake.contains(newFood));
        food = newFood;
    }

    private void updateDirection(int keyCode) {
        Direction candidate = switch (keyCode) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> Direction.UP;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> Direction.DOWN;
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> Direction.LEFT;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> Direction.RIGHT;
            default -> null;
        };

        if (candidate != null && !candidate.isOpposite(direction)) {
            nextDirection = candidate;
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        drawGrid(graphics);
        drawFood(graphics);
        drawSnake(graphics);
        drawScore(graphics);

        if (gameOver) {
            drawGameOver(graphics);
        }
    }

    private void drawGrid(Graphics graphics) {
        graphics.setColor(new Color(50, 50, 50));
        for (int x = 0; x <= PANEL_WIDTH; x += TILE_SIZE) {
            graphics.drawLine(x, 0, x, PANEL_HEIGHT);
        }
        for (int y = 0; y <= PANEL_HEIGHT; y += TILE_SIZE) {
            graphics.drawLine(0, y, PANEL_WIDTH, y);
        }
    }

    private void drawFood(Graphics graphics) {
        graphics.setColor(new Color(220, 20, 60));
        graphics.fillOval(food.x * TILE_SIZE, food.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    }

    private void drawSnake(Graphics graphics) {
        for (int i = 0; i < snake.size(); i++) {
            Point part = snake.get(i);
            graphics.setColor(i == 0 ? new Color(50, 205, 50) : new Color(34, 139, 34));
            graphics.fillRoundRect(part.x * TILE_SIZE, part.y * TILE_SIZE, TILE_SIZE, TILE_SIZE, 8, 8);
        }
    }

    private void drawScore(Graphics graphics) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("SansSerif", Font.BOLD, 20));
        graphics.drawString("Score: " + score, 12, 24);
    }

    private void drawGameOver(Graphics graphics) {
        String message = "Game Over";
        String restart = "Press Enter to restart";

        graphics.setColor(new Color(0, 0, 0, 170));
        graphics.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("SansSerif", Font.BOLD, 36));
        int messageWidth = graphics.getFontMetrics().stringWidth(message);
        graphics.drawString(message, (PANEL_WIDTH - messageWidth) / 2, PANEL_HEIGHT / 2 - 10);

        graphics.setFont(new Font("SansSerif", Font.PLAIN, 20));
        int restartWidth = graphics.getFontMetrics().stringWidth(restart);
        graphics.drawString(restart, (PANEL_WIDTH - restartWidth) / 2, PANEL_HEIGHT / 2 + 28);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (running) {
            moveSnake();
        }
    }

    private void moveSnake() {
        direction = nextDirection;
        Point head = snake.getFirst();
        Point newHead = new Point(head);

        switch (direction) {
            case UP -> newHead.y--;
            case DOWN -> newHead.y++;
            case LEFT -> newHead.x--;
            case RIGHT -> newHead.x++;
        }

        if (isCollision(newHead)) {
            endGame();
            return;
        }

        snake.addFirst(newHead);

        if (newHead.equals(food)) {
            score++;
            spawnFood();
        } else {
            snake.removeLast();
        }

        repaint();
    }

    private boolean isCollision(Point point) {
        boolean hitWall = point.x < 0 || point.y < 0 || point.x >= GRID_WIDTH || point.y >= GRID_HEIGHT;
        boolean hitSelf = snake.contains(point);
        return hitWall || hitSelf;
    }

    private void endGame() {
        running = false;
        gameOver = true;
        timer.stop();
        repaint();
        JOptionPane.showMessageDialog(this, "Final score: " + score, "Snake Game", JOptionPane.INFORMATION_MESSAGE);
    }

    private enum Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT;

        private boolean isOpposite(Direction other) {
            return (this == UP && other == DOWN)
                    || (this == DOWN && other == UP)
                    || (this == LEFT && other == RIGHT)
                    || (this == RIGHT && other == LEFT);
        }
    }
}
