import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;
import java.util.Queue;
import java.util.LinkedList;

public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / UNIT_SIZE;
    static final int DELAY = 75;
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];
    int bodyParts = 6;
    int applesEaten;
    char direction = 'R';
    // bot
    final int botX[] = new int[GAME_UNITS];
    final int botY[] = new int[GAME_UNITS];
    int botBodyParts = 6;
    char botDirection = 'L';
    int botApplesEaten = 0;
    //apple coord
    int appleX;
    int appleY;
    boolean running = false;
    boolean paused = false; 
    Timer timer;
    Random random;

    GamePanel() {
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }
    public void startGame() {
        // reset player
        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';
        for (int i = 0; i < bodyParts; i++) {
            x[i] = 100 - (i * UNIT_SIZE);
            y[i] = 100;
        }
        // reset bot
        botBodyParts = 6;
        botApplesEaten = 0;
        botDirection = 'L';
        for (int i = 0; i < botBodyParts; i++) {
            botX[i] = SCREEN_WIDTH - 150 + (i * UNIT_SIZE);
            botY[i] = SCREEN_HEIGHT - 150;
        }
        newApple();
        running = true;
        paused = false;
        if (timer != null) {
            timer.stop() ;
        }
        timer = new Timer(DELAY, this);
        timer.start();
    }
    public void pauseGame() {
        paused = !paused; // toggle pause
    }
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    public void draw(Graphics g) {
        if (running) {
            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
                g.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
            }
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);
            for (int i = 0; i < bodyParts; i++) {
                g.setColor(i == 0 ? Color.green : new Color(45, 180, 0));
                g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
            }
            // draw bot
            for (int i = 0; i < botBodyParts; i++) {
                g.setColor(i == 0 ? Color.orange : new Color(200, 120, 0));
                g.fillRect(botX[i], botY[i], UNIT_SIZE, UNIT_SIZE);
            }
            g.setColor(Color.red);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("Player: " + applesEaten, 20, 30);
            g.drawString("Bot: " + botApplesEaten, SCREEN_WIDTH - 150, 30);
            // pause
            if (paused) {
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 50));
                FontMetrics metrics = getFontMetrics(g.getFont());
                g.drawString("PAUSED", (SCREEN_WIDTH - metrics.stringWidth("PAUSED")) / 2, SCREEN_HEIGHT / 2);
            }
        } 
        else {
            gameOver(g);
        }
    }
    public void newApple() {
        appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
    }
    public void move() {
        // move bot
        botAI();
        //bot body forward
        for (int i = botBodyParts; i > 0; i--) {
            botX[i] = botX[i-1];
            botY[i] = botY[i-1];
        }
        // move bot head
        switch (botDirection) {
            case 'U':
                botY[0] = botY[0] - UNIT_SIZE;
                break;
            case 'D':
                botY[0] = botY[0] + UNIT_SIZE;
                break;
            case 'L':
                botX[0] = botX[0] - UNIT_SIZE;
                break;
            case 'R':
                botX[0] = botX[0] + UNIT_SIZE;
                break;
        }
        // shift player body parts forward
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i-1];
            y[i] = y[i-1];
        }
        switch (direction) {
            case 'U':
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
    }
    public void botAI() {
        int startX = botX[0] / UNIT_SIZE;
        int startY = botY[0] / UNIT_SIZE;
        int targetX = appleX / UNIT_SIZE;
        int targetY = appleY / UNIT_SIZE;
        int cols = SCREEN_WIDTH / UNIT_SIZE;
        int rows = SCREEN_HEIGHT / UNIT_SIZE;
        boolean[][] visited = new boolean[cols][rows];// make an 2 by 2 array 
        int[][][] parent = new int[cols][rows][2]; //store the path so we can track back the best decision
        Queue<int[]> queue = new LinkedList<>();//make a queue for the apple search
        queue.add(new int[]{startX, startY});//add the starting point, to the queue
        visited[startX][startY] = true;//mark as visited

        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}; // dir vector
        boolean found = false;
        //lee to find shortest path to apple
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            if (cur[0] == targetX && cur[1] == targetY) {// when we find the apple we term the process
                found = true; 
                break ; 
            }
            for (int i = 0;i < dirs.length;i++) {
                int nx = cur[0] + dirs[i][0];
                int ny = cur[1] + dirs[i][1];
                //if the tryed grid is it between the lines of the map, and the point wasn t allready viseted
                if (nx >= 0 && ny >= 0 && nx < cols && ny < rows && !visited[nx][ny]) {
                    if (!isOccupied(nx * UNIT_SIZE, ny * UNIT_SIZE)) { //and there are no snakes on it
                        visited[nx][ny] = true;
                        parent[nx][ny][0] = cur[0];
                        parent[nx][ny][1] = cur[1];
                        queue.add(new int[]{nx, ny});// we add it to the queue
                    }
                }
            }
        }
        if (!found) {// if the snake is trapped
            char[] choices = {'U', 'D', 'L', 'R'};
            botDirection = choices[random.nextInt(4)];
            return ;
        }
        int cx = targetX, cy = targetY;
        int px = parent[cx][cy][0];
        int py = parent[cx][cy][1];
        while (!(px == startX && py == startY)) {//recontruct path
            cx = px; cy = py;
            px = parent[cx][cy][0];
            py = parent[cx][cy][1];
        }
        //put the right values to botDirection
        if (cx > startX) {
            botDirection = 'R';
        }
        else if (cx < startX) {
            botDirection = 'L';
        }
        else if (cy > startY) {
            botDirection = 'D';
        }
        else if (cy < startY) {
            botDirection = 'U';
        }
    }
    public boolean isOccupied(int cx, int cy) {
        for (int i = 0; i < bodyParts; i++) {//check for player
            if (x[i] == cx && y[i] == cy) {
                return true;
            }
        }
        for (int i = 0; i < botBodyParts; i++) {//check bot
            if (botX[i] == cx && botY[i] == cy) {
                return true;
            }
        }
        return false;
    }
    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
        // bot
        if (botX[0] == appleX && botY[0] == appleY) {
            botBodyParts++;
            botApplesEaten++;
            newApple();
        }
    }
    public void checkCollisions() {
        //head collides with body
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
            }
        }
        // bot head collides with its own body
        for (int i = botBodyParts; i > 0; i--) {
            if (botX[0] == botX[i] && botY[0] == botY[i]) {
                running = false;
            }
        }

        //  walls am fct asa ca era prea lung
        if (x[0] < 0 || x[0] >= SCREEN_WIDTH || y[0] < 0 || y[0] >= SCREEN_HEIGHT) {
            running = false;
        }
        // bot wall
        if (botX[0] < 0 || botX[0] >= SCREEN_WIDTH || botY[0] < 0 || botY[0] >= SCREEN_HEIGHT) {
             running = false;
        }
        // bot head hits player body
        for (int i = 0; i < bodyParts; i++) {
            if (botX[0] == x[i] && botY[0] == y[i]) {
                 running = false;
            }
        }
        // player hits bot body
        for (int i = 0; i < botBodyParts; i++) {
            if (x[0] == botX[i] && y[0] == botY[i]) {
                running = false;
            }
        }
        // head to head
        if (x[0] == botX[0] && y[0] == botY[0]) {
             running = false;
        }
        if (!running)  {
            timer.stop();
        }
    }
    public void gameOver(Graphics g) {
        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 75));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (SCREEN_WIDTH - metrics1.stringWidth("Game Over")) / 2, SCREEN_HEIGHT / 2);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("Player: " + applesEaten + "   Bot: " + botApplesEaten,
                (SCREEN_WIDTH - 400) / 2, SCREEN_HEIGHT / 2 + 60);
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !paused) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch(e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if(direction != 'R' ) {
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if(direction != 'L' ) {
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP:
                    if(direction != 'D' ) {
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if(direction != 'U' ) {
                        direction = 'D';
                    }
                    break;
                case KeyEvent.VK_P:
                        pauseGame();
                    break;
                case KeyEvent.VK_R:
                    startGame();
                    break;
            }
        }
    }
}