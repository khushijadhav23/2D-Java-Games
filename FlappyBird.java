import javax.swing.*;
import java.awt.*; 
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    private int birdY = 250, birdVelocity = 0;
    private final int gravity = 1;
    private boolean gameOver = false;
    private final ArrayList<Rectangle> pipes;
    private final Timer timer;
    private int score = 0;
    private int difficulty = 1;
    private int pipeSpeed = 5;
    
    public FlappyBird() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.CYAN);
        pipes = new ArrayList<>();
        addKeyListener(this);
        setFocusable(true);
        timer = new Timer(20, this);
        timer.start();
        generatePipes();
    }
    
    private void generatePipes() {
        Random rand = new Random();
        int xOffset = 800;
        for (int i = 0; i < 5; i++) {
            int height = 150 + rand.nextInt(200);
            pipes.add(new Rectangle(xOffset, 0, 80, height));
            pipes.add(new Rectangle(xOffset, height + 150, 80, 600 - height - 150));
            xOffset += 200;
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    private void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.ORANGE);
        g2d.fillOval(100, birdY, 40, 40);
        
        g2d.setColor(Color.GREEN);
        for (Rectangle pipe : pipes) {
            g2d.fillRect(pipe.x, pipe.y, pipe.width, pipe.height);
        }
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Score: " + score, 600, 50);
        g2d.drawString("Difficulty: " + difficulty, 50, 50);
        
        if (gameOver) {
            g2d.setColor(Color.RED);
            g2d.drawString("Game Over! Press R to Restart", 250, 300);
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            birdVelocity += gravity;
            birdY += birdVelocity;
            
            for (Rectangle pipe : pipes) {
                pipe.x -= pipeSpeed;
            }
            
            pipes.removeIf(pipe -> pipe.x + pipe.width < 0);
            
            if (pipes.size() < 10) generatePipes();
            checkCollision();
            updateDifficulty();
        }
        repaint();
    }
    
    private void checkCollision() {
        Rectangle bird = new Rectangle(100, birdY, 40, 40);
        for (Rectangle pipe : pipes) {
            if (bird.intersects(pipe) || birdY >= 560 || birdY <= 0) {
                gameOver = true;
                timer.stop();
                return;
            }
        }
    }
    
    private void updateDifficulty() {
        if (score > 0 && score % 5 == 0) {
            difficulty = Math.min(5, score / 5 + 1);
            pipeSpeed = 5 + difficulty;
        }
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE && !gameOver) {
            birdVelocity = -10;
        }
        if (e.getKeyCode() == KeyEvent.VK_R && gameOver) {
            restartGame();
        }
    }
    
    private void restartGame() {
        birdY = 250;
        birdVelocity = 0;
        gameOver = false;
        pipes.clear();
        score = 0;
        difficulty = 1;
        pipeSpeed = 5;
        generatePipes();
        timer.start();
    }
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird");
        FlappyBird game = new FlappyBird();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}
