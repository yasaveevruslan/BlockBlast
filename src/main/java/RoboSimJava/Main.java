package RoboSimJava;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlockBlastGame());
    }
}

class BlockBlastGame extends JFrame {
    private GamePanel gamePanel;

    public BlockBlastGame() {
        setTitle("Block Blast");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class GamePanel extends JPanel implements MouseListener, MouseMotionListener, KeyListener {
    private static final int WIDTH = 600;
    private static final int HEIGHT = 800;
    private static final int CELL_SIZE = 40;
    private static final int GRID_ROWS = 15;
    private static final int GRID_COLS = 10;

    private int[][] grid;
    private ArrayList<Shape> availableShapes;
    private Shape selectedShape;
    private boolean gameRunning;
    private int score;
    private Random random;

    private int dragStartX, dragStartY;
    private boolean isDragging;

    // Определяем все возможные фигуры
    private final int[][][] SHAPES = {
            // Квадрат 2x2
            {{1, 1},
                    {1, 1}},

            // Прямая 4x1
            {{1, 1, 1, 1}},

            // Прямая 1x4
            {{1},
                    {1},
                    {1},
                    {1}},

            // Г-образная
            {{1, 0},
                    {1, 0},
                    {1, 1}},

            // Г-образная зеркальная
            {{0, 1},
                    {0, 1},
                    {1, 1}},

            // Z-образная
            {{1, 1, 0},
                    {0, 1, 1}},

            // S-образная
            {{0, 1, 1},
                    {1, 1, 0}},

            // Т-образная
            {{1, 1, 1},
                    {0, 1, 0}},

            // Маленький квадрат
            {{1}},

            // Уголок
            {{1, 1},
                    {1, 0}}
    };

    private final Color[] COLORS = {
            Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW,
            Color.ORANGE, Color.CYAN, Color.MAGENTA, Color.PINK,
            new Color(128, 0, 128), new Color(165, 42, 42)
    };

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(30, 30, 30));
        setFocusable(true);
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);

        grid = new int[GRID_ROWS][GRID_COLS];
        random = new Random();
        gameRunning = true;
        score = 0;
        availableShapes = new ArrayList<>();

        generateNewShapes();
    }

    private void generateNewShapes() {
        availableShapes.clear();

        // Генерируем 3 случайные фигуры для выбора
        for (int i = 0; i < 3; i++) {
            int shapeIndex = random.nextInt(SHAPES.length);
            int colorIndex = random.nextInt(COLORS.length);
            Shape shape = new Shape(SHAPES[shapeIndex], COLORS[colorIndex]);

            // Позиция в области выбора фигур
            shape.x = GRID_COLS + 2;
            shape.y = 2 + i * 4;
            shape.isAvailable = true;

            availableShapes.add(shape);
        }
    }

    private boolean canPlaceShape(Shape shape, int x, int y) {
        for (int row = 0; row < shape.height; row++) {
            for (int col = 0; col < shape.width; col++) {
                if (shape.shape[row][col] != 0) {
                    int gridX = x + col;
                    int gridY = y + row;

                    // Проверяем границы
                    if (gridX < 0 || gridX >= GRID_COLS || gridY < 0 || gridY >= GRID_ROWS) {
                        return false;
                    }
                    // Проверяем занятость клетки
                    if (grid[gridY][gridX] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void placeShape(Shape shape, int x, int y) {
        for (int row = 0; row < shape.height; row++) {
            for (int col = 0; col < shape.width; col++) {
                if (shape.shape[row][col] != 0) {
                    int gridX = x + col;
                    int gridY = y + row;

                    if (gridX >= 0 && gridX < GRID_COLS && gridY >= 0 && gridY < GRID_ROWS) {
                        grid[gridY][gridX] = getColorIndex(shape.color) + 1;
                    }
                }
            }
        }

        // Удаляем использованную фигуру
        availableShapes.remove(shape);

        // Проверяем линии после размещения
        checkLines();

        // Если фигуры закончились, генерируем новые
        if (availableShapes.isEmpty()) {
            generateNewShapes();
        }

        // Проверка проигрыша
        if (isGameOver()) {
            gameOver();
        }
    }

    private boolean isGameOver() {
        // Проверяем, можно ли разместить хотя бы одну из доступных фигур
        for (Shape shape : availableShapes) {
            for (int x = 0; x < GRID_COLS; x++) {
                for (int y = 0; y < GRID_ROWS; y++) {
                    if (canPlaceShape(shape, x, y)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private int getColorIndex(Color color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i].equals(color)) return i;
        }
        return 0;
    }

    private void checkLines() {
        ArrayList<Integer> fullRows = new ArrayList<>();
        ArrayList<Integer> fullCols = new ArrayList<>();

        // Проверяем заполненные строки
        for (int row = 0; row < GRID_ROWS; row++) {
            boolean full = true;
            for (int col = 0; col < GRID_COLS; col++) {
                if (grid[row][col] == 0) {
                    full = false;
                    break;
                }
            }
            if (full) {
                fullRows.add(row);
            }
        }

        // Проверяем заполненные столбцы
        for (int col = 0; col < GRID_COLS; col++) {
            boolean full = true;
            for (int row = 0; row < GRID_ROWS; row++) {
                if (grid[row][col] == 0) {
                    full = false;
                    break;
                }
            }
            if (full) {
                fullCols.add(col);
            }
        }

        // Удаляем заполненные строки и столбцы
        if (!fullRows.isEmpty() || !fullCols.isEmpty()) {
            // Удаляем строки
            for (int row : fullRows) {
                for (int col = 0; col < GRID_COLS; col++) {
                    grid[row][col] = 0;
                }
            }

            // Удаляем столбцы
            for (int col : fullCols) {
                for (int row = 0; row < GRID_ROWS; row++) {
                    grid[row][col] = 0;
                }
            }

            // Считаем очки
            int linesCleared = fullRows.size() + fullCols.size();
            int bonus = fullRows.size() * fullCols.size(); // Бонус за пересечение
            score += linesCleared * 100 + bonus * 50;
        }
    }

    private void gameOver() {
        gameRunning = false;
    }

    private void restartGame() {
        grid = new int[GRID_ROWS][GRID_COLS];
        score = 0;
        gameRunning = true;
        availableShapes.clear();
        generateNewShapes();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Рисуем игровое поле
        g.setColor(new Color(50, 50, 50));
        g.fillRect(0, 0, GRID_COLS * CELL_SIZE, GRID_ROWS * CELL_SIZE);

        // Рисуем сетку
        g.setColor(new Color(80, 80, 80));
        for (int i = 0; i <= GRID_COLS; i++) {
            g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, GRID_ROWS * CELL_SIZE);
        }
        for (int i = 0; i <= GRID_ROWS; i++) {
            g.drawLine(0, i * CELL_SIZE, GRID_COLS * CELL_SIZE, i * CELL_SIZE);
        }

        // Рисуем установленные блоки
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                if (grid[row][col] != 0) {
                    int colorIndex = grid[row][col] - 1;
                    if (colorIndex >= 0 && colorIndex < COLORS.length) {
                        g.setColor(COLORS[colorIndex]);
                        g.fillRect(col * CELL_SIZE + 2, row * CELL_SIZE + 2,
                                CELL_SIZE - 4, CELL_SIZE - 4);

                        // Добавляем тень для объема
                        g.setColor(COLORS[colorIndex].darker());
                        g.drawRect(col * CELL_SIZE + 2, row * CELL_SIZE + 2,
                                CELL_SIZE - 4, CELL_SIZE - 4);
                    }
                }
            }
        }

        // Рисуем доступные фигуры
        g.setColor(new Color(70, 70, 70));
        g.fillRect(GRID_COLS * CELL_SIZE, 0, WIDTH - GRID_COLS * CELL_SIZE, HEIGHT);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Доступные фигуры:", GRID_COLS * CELL_SIZE + 20, 30);

        for (Shape shape : availableShapes) {
            drawShape(g, shape, shape.x, shape.y);
        }

        // Рисуем счет
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Счет: " + score, GRID_COLS * CELL_SIZE + 20, 200);

        // Инструкции
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Управление:", GRID_COLS * CELL_SIZE + 20, 250);
        g.drawString("• Перетаскивайте фигуры", GRID_COLS * CELL_SIZE + 20, 280);
        g.drawString("• Заполняйте строки/столбцы", GRID_COLS * CELL_SIZE + 20, 300);
        g.drawString("• R - перезапуск игры", GRID_COLS * CELL_SIZE + 20, 320);
        g.drawString("• Фигуры не падают автоматически", GRID_COLS * CELL_SIZE + 20, 340);

        if (!gameRunning) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            String gameOver = "ИГРА ОКОНЧЕНА";
            int textWidth = g.getFontMetrics().stringWidth(gameOver);
            g.drawString(gameOver, (WIDTH - textWidth) / 2, HEIGHT / 2 - 50);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            String scoreText = "Финальный счет: " + score;
            textWidth = g.getFontMetrics().stringWidth(scoreText);
            g.drawString(scoreText, (WIDTH - textWidth) / 2, HEIGHT / 2);

            String restart = "Нажмите R для новой игры";
            textWidth = g.getFontMetrics().stringWidth(restart);
            g.drawString(restart, (WIDTH - textWidth) / 2, HEIGHT / 2 + 50);
        }

        // Подсказка при перетаскивании
        if (isDragging && selectedShape != null) {
            g.setColor(new Color(255, 255, 255, 128));
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("Перетащите на игровое поле", GRID_COLS * CELL_SIZE + 20, 400);
        }
    }

    private void drawShape(Graphics g, Shape shape, int gridX, int gridY) {
        for (int row = 0; row < shape.height; row++) {
            for (int col = 0; col < shape.width; col++) {
                if (shape.shape[row][col] != 0) {
                    g.setColor(shape.color);
                    g.fillRect((gridX + col) * CELL_SIZE + 2, (gridY + row) * CELL_SIZE + 2,
                            CELL_SIZE - 4, CELL_SIZE - 4);

                    // Обводка для фигур в области выбора
                    if (shape.isAvailable) {
                        g.setColor(Color.WHITE);
                        g.drawRect((gridX + col) * CELL_SIZE + 2, (gridY + row) * CELL_SIZE + 2,
                                CELL_SIZE - 4, CELL_SIZE - 4);
                    }
                }
            }
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (!gameRunning) return;

        int mouseX = e.getX() / CELL_SIZE;
        int mouseY = e.getY() / CELL_SIZE;

        // Проверяем, кликнули ли на доступную фигуру
        for (Shape shape : availableShapes) {
            if (mouseX >= shape.x && mouseX < shape.x + shape.width &&
                    mouseY >= shape.y && mouseY < shape.y + shape.height) {
                selectedShape = shape;
                isDragging = true;
                dragStartX = mouseX - shape.x;
                dragStartY = mouseY - shape.y;
                break;
            }
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (!gameRunning || !isDragging || selectedShape == null) return;

        int mouseX = e.getX() / CELL_SIZE;
        int mouseY = e.getY() / CELL_SIZE;

        // Временно перемещаем фигуру для визуального feedback
        selectedShape.tempX = mouseX - dragStartX;
        selectedShape.tempY = mouseY - dragStartY;

        repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (!gameRunning || !isDragging || selectedShape == null) return;

        int mouseX = e.getX() / CELL_SIZE;
        int mouseY = e.getY() / CELL_SIZE;

        int targetX = mouseX - dragStartX;
        int targetY = mouseY - dragStartY;

        // Проверяем, можно ли разместить фигуру в целевом месте
        if (targetX >= 0 && targetX <= GRID_COLS - selectedShape.width &&
                targetY >= 0 && targetY <= GRID_ROWS - selectedShape.height &&
                canPlaceShape(selectedShape, targetX, targetY)) {

            placeShape(selectedShape, targetX, targetY);
        }

        // Сбрасываем временные координаты
        selectedShape.tempX = -1;
        selectedShape.tempY = -1;
        selectedShape = null;
        isDragging = false;
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_R) {
            restartGame();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseMoved(MouseEvent e) {}
}

class Shape {
    int[][] shape;
    Color color;
    int x, y;
    int tempX = -1, tempY = -1;
    int width, height;
    boolean isAvailable;

    public Shape(int[][] shape, Color color) {
        this.shape = shape;
        this.color = color;
        this.height = shape.length;
        this.width = shape[0].length;
        this.x = 0;
        this.y = 0;
        this.isAvailable = false;
    }
}