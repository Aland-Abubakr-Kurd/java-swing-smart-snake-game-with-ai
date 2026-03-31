package src;
/**
 * Snake Game Project
 * 
 * Original Tutorial: Bro Code - https://youtu.be/dfhmTyRTCSQ
 * Modifications and new features implemented by Aland Abubakr
 * GitHub: https://github.com/Aland-Abubakr-Kurd
 * Features added:
 *  - Main menu
 *  - Difficulty selection
 *  - Reset game
 *  - AI Auto-Solve (A* algorithm)
 *  - Wrong Move Prevention
 *  - Improved controls and collision logic
 * 
 * AI tools were used to optimize and understand certain algorithms.
 * 
 * License: MIT
 */

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.swing.Timer;


// GamePanel handles all the core game logic, rendering, pathfinding, and collision detection.

public class GamePanel extends JPanel implements ActionListener {

    // Core Game Constants & Setup
    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25; // Size of the grid squares
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    
    int delay = 120; // Game speed (lower = faster)
    
    // Arrays holding the X and Y coordinates of all snake body parts
    final int X[] = new int[GAME_UNITS];
    final int Y[] = new int[GAME_UNITS];
    
    int bodyParts = 6;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'R'; // Starts moving Right
    boolean running = false;

    Timer timer;
    Random random;

    JButton resetButton = new JButton("Reset");
    JButton menuButton = new JButton("Main Menu");
    JFrame gameFrame;

    // Feature 1: Auto-solve variables (A* Pathfinding)
    ArrayList<Point> pathToApple = new ArrayList<>();
    int stepsToApple = 0;
    int currentPathIndex = 0;
    boolean autoSolveEnabled;
    boolean wrongMovePreventionEnabled;

    // Feature 2: Wrong move prevention tracking (ensures warning is only shown once per wall type)
    boolean hitTopWall = false;
    boolean hitBottomWall = false;
    boolean hitLeftWall = false;
    boolean hitRightWall = false;
    boolean hitSelf = false;

    GamePanel(JFrame gameFrame, boolean autoSolve, boolean wrongMovePrevention, int difficulty) {
        this.gameFrame = gameFrame;
        this.autoSolveEnabled = autoSolve;
        this.wrongMovePreventionEnabled = wrongMovePrevention;

        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.requestFocusInWindow();

        // Only listen for keyboard input if auto-solve is NOT playing for the user
        if (!autoSolveEnabled) {
            this.addKeyListener(new MyKeyAdapter());
        }

        resetButton.setBounds(260, 345, 80, 35);
        resetButton.addActionListener(this);
        resetButton.setVisible(false);
        this.add(resetButton);

        menuButton.setBounds(240, 385, 120, 35);
        menuButton.addActionListener(this);

        // If Auto-Solve is on, let the user return to menu at any time since they are just watching
        if (autoSolveEnabled) {
            menuButton.setBounds(240, 280, 120, 35);
            menuButton.setFont(new Font(null, Font.BOLD, 15));
            menuButton.setVisible(true);
        } else {
            menuButton.setVisible(false);
        }
        this.add(menuButton);

        // Adjust speed based on user's menu selection
        switch (difficulty) {
            case 0: delay = 200; break;
            case 1: delay = 110; break;
            case 2: delay = 50;  break;
            case 3: delay = 35;  break;
        }

        startGame();
    }

    // Initializes the snake's starting position in the top left corner
    public void spawnSnake() {
        for (int i = 0; i < bodyParts; i++) {
            X[i] = UNIT_SIZE;
            Y[i] = UNIT_SIZE;
        }
    }

    public void startGame() {
        spawnSnake();
        newApple();
        running = true;
        timer = new Timer(delay, this);
        timer.start();
        
        // Calculate the first path immediately if auto-solve is on
        if (autoSolveEnabled) {
            calculatePath();
            currentPathIndex = 0;
        }
    }

    // Swing graphics render method
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            // Draw background grid lines for visual clarity
            g.setColor(new Color(25, 25, 25));
            for (int i = 0; i <= SCREEN_HEIGHT / UNIT_SIZE; i++) {
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
                g.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
            }

            // Feature 1: Draw the predicted path to the apple (dark grey squares)
            if (autoSolveEnabled && !pathToApple.isEmpty()) {
                g.setColor(new Color(40, 40, 40));
                for (Point p : pathToApple) {
                    g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
                }
            }

            // Draw Apple
            g.setColor(Color.RED);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // Draw Snake
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(Color.GREEN); // Head is bright green
                    g.fillRect(X[i], Y[i], UNIT_SIZE, UNIT_SIZE);
                } else {
                    g.setColor(new Color(45, 180, 0)); // Body is darker green
                    g.fillRect(X[i], Y[i], UNIT_SIZE, UNIT_SIZE);
                }
            }

            // Draw Score at the top
            g.setColor(Color.YELLOW);
            g.setFont(new Font(null, Font.BOLD, 40));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2, g.getFont().getSize() + 26);

            // Draw steps remaining if Auto-Solve is enabled
            if (autoSolveEnabled) {
                g.setColor(Color.CYAN);
                g.setFont(new Font(null, Font.BOLD, 25));
                FontMetrics metrics2 = getFontMetrics(g.getFont());
                g.drawString("Steps to Apple: " + stepsToApple, (SCREEN_WIDTH - metrics2.stringWidth("Steps to Apple: " + stepsToApple)) / 2, g.getFont().getSize() + 70);
            }
        } else {
            gameOver(g);
        }
    }

    // Generates a new apple in a random grid location, ensuring it doesn't spawn ON the snake
    public void newApple() {
        boolean appleOnSnake;

        do {
            appleOnSnake = false;
            appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
            appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;

            // Check if the random coordinates collide with any snake body parts
            for (int i = 0; i < bodyParts; i++) {
                if (appleX == X[i] && appleY == Y[i]) {
                    appleOnSnake = true;
                    break;
                }
            }

        } while (appleOnSnake);

        // Recalculate path to the newly generated apple
        if (autoSolveEnabled) {
            calculatePath();
            currentPathIndex = 0;
        }
    }

    // Shifts all body parts forward and moves the head based on current direction
    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            X[i] = X[i - 1];
            Y[i] = Y[i - 1];
        }
        switch (direction) {
            case 'U': Y[0] = Y[0] - UNIT_SIZE; break;
            case 'D': Y[0] = Y[0] + UNIT_SIZE; break;
            case 'L': X[0] = X[0] - UNIT_SIZE; break;
            case 'R': X[0] = X[0] + UNIT_SIZE; break;
        }

        // Decrement the visual step counter
        if (autoSolveEnabled && stepsToApple > 0) {
            stepsToApple--;
        }
    }

    // Checks if the snake's head coordinates match the apple's coordinates
    public void checkApple() {
        if ((X[0] == appleX) && (Y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }

    // Standard collision detection (Game Over states)
    public void checkCollisions() {
        // Head collides with body
        for (int i = bodyParts; i > 0; i--) {
            if ((X[0] == X[i]) && (Y[0] == Y[i])) {
                running = false;
            }
        }

        // Head collides with borders
        if (X[0] < 0 || X[0] >= SCREEN_WIDTH || Y[0] < 0 || Y[0] >= SCREEN_HEIGHT) {
            running = false;
        }
        
        if (!running) {
            timer.stop();
        }
    }

    // Feature 2 (Helper): Predicts if the NEXT move will cause a collision
    public boolean wouldCauseCollision(char dir) {
        int newX = X[0];
        int newY = Y[0];

        // Simulate the next frame's position based on input
        switch (dir) {
            case 'U': newY = Y[0] - UNIT_SIZE; break;
            case 'D': newY = Y[0] + UNIT_SIZE; break;
            case 'L': newX = X[0] - UNIT_SIZE; break;
            case 'R': newX = X[0] + UNIT_SIZE; break;
        }

        // Check predicted wall collision
        if (newX < 0 || newX >= SCREEN_WIDTH || newY < 0 || newY >= SCREEN_HEIGHT) {
            return true;
        }

        // Check predicted self collision
        for (int i = 1; i < bodyParts; i++) {
            if (newX == X[i] && newY == Y[i]) {
                return true;
            }
        }

        return false;
    }

    // Feature 2: Determines which exact boundary was hit to show the correct warning
    public void checkAndAlertCollision(char attemptedDir) {
        int newX = X[0];
        int newY = Y[0];

        switch (attemptedDir) {
            case 'U': newY = Y[0] - UNIT_SIZE; break;
            case 'D': newY = Y[0] + UNIT_SIZE; break;
            case 'L': newX = X[0] - UNIT_SIZE; break;
            case 'R': newX = X[0] + UNIT_SIZE; break;
        }

        // Pause the timer, show warning if first offense, resume timer
        if (newY < 0 && !hitTopWall) {
            hitTopWall = true;
            timer.stop();
            JOptionPane.showMessageDialog(this, "Warning: Don't hit the TOP wall!", "Warning!", JOptionPane.WARNING_MESSAGE);
            timer.start();
        } else if (newY >= SCREEN_HEIGHT && !hitBottomWall) {
            hitBottomWall = true;
            timer.stop();
            JOptionPane.showMessageDialog(this, "Warning: Don't hit the BOTTOM wall!", "Warning!", JOptionPane.WARNING_MESSAGE);
            timer.start();
        } else if (newX < 0 && !hitLeftWall) {
            hitLeftWall = true;
            timer.stop();
            JOptionPane.showMessageDialog(this, "Warning: Don't hit the LEFT wall!", "Warning!", JOptionPane.WARNING_MESSAGE);
            timer.start();
        } else if (newX >= SCREEN_WIDTH && !hitRightWall) {
            hitRightWall = true;
            timer.stop();
            JOptionPane.showMessageDialog(this, "Warning: Don't hit the RIGHT wall!", "Warning!", JOptionPane.WARNING_MESSAGE);
            timer.start();
        } else {
            for (int i = 1; i < bodyParts; i++) {
                if (newX == X[i] && newY == Y[i]) {
                    if (!hitSelf) {
                        hitSelf = true;
                        timer.stop();
                        JOptionPane.showMessageDialog(this, "Warning: Don't hit yourself!", "Warning!", JOptionPane.WARNING_MESSAGE);
                        timer.start();
                    }
                    break;
                }
            }
        }
    }

    // ==============================================
    // Feature 1: A* (A-Star) Pathfinding Algorithm
    // ==============================================
    public void calculatePath() {
        pathToApple.clear();

        PriorityQueue<Node> openSet = new PriorityQueue<>(); // Nodes to be evaluated
        HashSet<String> closedSet = new HashSet<>();         // Nodes already evaluated
        HashMap<String, Node> allNodes = new HashMap<>();    // Keeps track of all created nodes

        // Create the starting node at the Snake's head
        Node startNode = new Node(X[0], Y[0], 0, manhattanDistance(X[0], Y[0], appleX, appleY), null);
        openSet.add(startNode);
        allNodes.put(X[0] + "," + Y[0], startNode);

        while (!openSet.isEmpty()) {
            // Get the node with the lowest f() cost
            Node current = openSet.poll();
            String currentKey = current.x + "," + current.y;

            // If we reached the apple, trace the path back to the start
            if (current.x == appleX && current.y == appleY) {
                reconstructPath(current);
                stepsToApple = pathToApple.size();
                return;
            }

            closedSet.add(currentKey);

            // Check neighboring squares (Up, Down, Left, Right)
            int[][] directions = {{0, -UNIT_SIZE}, {0, UNIT_SIZE}, {-UNIT_SIZE, 0}, {UNIT_SIZE, 0}};

            for (int[] dir : directions) {
                int newX = current.x + dir[0];
                int newY = current.y + dir[1];
                String neighborKey = newX + "," + newY;

                // Ignore if out of bounds
                if (newX < 0 || newX >= SCREEN_WIDTH || newY < 0 || newY >= SCREEN_HEIGHT) {
                    continue;
                }

                // Ignore if it's the snake's body (treat body as an obstacle)
                boolean hitsBody = false;
                for (int i = 1; i < bodyParts; i++) {
                    if (newX == X[i] && newY == Y[i]) {
                        hitsBody = true;
                        break;
                    }
                }
                if (hitsBody || closedSet.contains(neighborKey)) {
                    continue;
                }

                int newG = current.g + 1; // Distance from start
                int newH = manhattanDistance(newX, newY, appleX, appleY); // Estimated distance to end
                Node neighbor = new Node(newX, newY, newG, newH, current);

                // If this is a new node, or we found a shorter path to an existing node, add it
                if (!allNodes.containsKey(neighborKey) || newG < allNodes.get(neighborKey).g) {
                    allNodes.put(neighborKey, neighbor);
                    openSet.add(neighbor);
                }
            }
        }

        // If openSet empties and apple wasn't found, no path exists (snake is trapped)
        stepsToApple = -1;
    }

    // Traces backward from the target to the start to build the final route array
    public void reconstructPath(Node endNode) {
        Node current = endNode;
        while (current.parent != null) {
            pathToApple.add(0, new Point(current.x, current.y)); // Insert at beginning of list
            current = current.parent;
        }
    }

    // Standard grid heuristic: Distance = |x1 - x2| + |y1 - y2|
    public int manhattanDistance(int x1, int y1, int x2, int y2) {
        return (Math.abs(x1 - x2) + Math.abs(y1 - y2)) / UNIT_SIZE;
    }

    // Automates snake movement by reading the next coordinate in the calculated A* path
    public void followPath() {
        if (pathToApple.isEmpty() || currentPathIndex >= pathToApple.size()) {
            return;
        }

        Point nextPos = pathToApple.get(currentPathIndex);

        // Convert the coordinate shift into a directional command
        if (nextPos.x > X[0]) {
            direction = 'R';
        } else if (nextPos.x < X[0]) {
            direction = 'L';
        } else if (nextPos.y > Y[0]) {
            direction = 'D';
        } else if (nextPos.y < Y[0]) {
            direction = 'U';
        }

        currentPathIndex++;
    }

    // Helper class required for the A* Algorithm to track coordinate costs
    class Node implements Comparable<Node> {
        int x, y;
        int g; // Cost from start node
        int h; // Heuristic (estimated cost to goal node)
        Node parent;

        Node(int x, int y, int g, int h, Node parent) {
            this.x = x;
            this.y = y;
            this.g = g;
            this.h = h;
            this.parent = parent;
        }

        // Total cost calculation (f = g + h)
        int f() {
            return g + h;
        }

        // Required by PriorityQueue to automatically sort nodes by lowest 'f' cost
        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.f(), other.f());
        }
    }

    public void gameOver(Graphics g) {
        // Render Final Score
        g.setColor(Color.YELLOW);
        g.setFont(new Font(null, Font.BOLD, 40));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics2.stringWidth("Score: " + applesEaten)) / 2, g.getFont().getSize() + 26);

        // Render Game Over text
        g.setColor(Color.RED);
        g.setFont(new Font(null, Font.BOLD, 75));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (SCREEN_WIDTH - metrics1.stringWidth("Game Over")) / 2, SCREEN_HEIGHT / 2);

        // Show UI buttons
        resetButton.setBounds(260, 345, 80, 35);
        resetButton.setFont(new Font(null, Font.BOLD, 15));
        resetButton.setHorizontalAlignment(JButton.CENTER);
        resetButton.setVisible(true);

        menuButton.setBounds(240, 385, 120, 35);
        menuButton.setFont(new Font(null, Font.BOLD, 15));
        menuButton.setHorizontalAlignment(JButton.CENTER);
        menuButton.setVisible(true);
        
    }

    // Called automatically by the Timer every 'delay' milliseconds
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            if (autoSolveEnabled) {
                followPath(); // AI dictates direction
            }

            move(); // Advance snake based on current direction
            checkApple();
            checkCollisions();
        }

        repaint(); // Re-trigger the draw(g) method

        // Button Listeners
        if (e.getSource() == resetButton) {
            resetGame();
        }
        if (e.getSource() == menuButton) {
            timer.stop();
            gameFrame.dispose();
            new GameStartFrame();
        }
    }

    // Inner class for handling Keyboard input
    public class MyKeyAdapter extends KeyAdapter {

        // Prevents a bug where spamming keys quickly allows the snake to turn back on itself
        private static final int COOLDOWN_DELAY = 70;
        private long lastDirectionChangeTime = 0;

        @Override
        public void keyPressed(KeyEvent e) {
            long currentTime = System.currentTimeMillis();

            if (currentTime - lastDirectionChangeTime >= COOLDOWN_DELAY) {
                char newDirection = direction;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        if (direction != 'R') newDirection = 'L';
                        break;
                    case KeyEvent.VK_RIGHT:
                        if (direction != 'L') newDirection = 'R';
                        break;
                    case KeyEvent.VK_UP:
                        if (direction != 'D') newDirection = 'U';
                        break;
                    case KeyEvent.VK_DOWN:
                        if (direction != 'U') newDirection = 'D';
                        break;
                }

                // Feature 2: Wrong Move Prevention
                if (wrongMovePreventionEnabled && newDirection != direction) {
                    // Check if turning to newDirection causes instant death
                    if (wouldCauseCollision(newDirection)) {
                        checkAndAlertCollision(newDirection); // Show popup
                        return; // Reject the keystroke entirely
                    }
                }

                // If safe, execute the turn
                if (newDirection != direction) {
                    direction = newDirection;
                    lastDirectionChangeTime = currentTime;
                }
            }
        }
    }

    // Resets all variables to their initial state to start a fresh game
    public void resetGame() {
        running = true;
        applesEaten = 0;
        direction = 'R';
        bodyParts = 6;
        currentPathIndex = 0;

        // Reset warning flags so they can be triggered once per new game
        hitTopWall = false;
        hitBottomWall = false;
        hitLeftWall = false;
        hitRightWall = false;
        hitSelf = false;

        spawnSnake();
        newApple();

        timer.start();
        resetButton.setVisible(false);

        if (autoSolveEnabled) {
            menuButton.setBounds(240, 280, 120, 35);
            menuButton.setVisible(true);
        } else {
            menuButton.setVisible(false);
        }

        repaint();
    }
}