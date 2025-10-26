import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class GameFrame extends JFrame {

    private JPanel menuPanel;
    private GamePanel gamePanel;

    public GameFrame() {
        setTitle("Snake vs Snak.a.i");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Build and show the main menu when the frame starts
        showMainMenu();

        pack();
        setVisible(true);
        setLocationRelativeTo(null);
    }

    private void showMainMenu() {
        menuPanel = new JPanel(new GridBagLayout());
        menuPanel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel title = new JLabel("Snake vs Snak.a.i");
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(new Color(50, 205, 50));
        menuPanel.add(title, gbc);

        gbc.gridy++;
        JButton startButton = new JButton("Start Game");
        startButton.setFont(new Font("Arial", Font.PLAIN, 20));
        startButton.setFocusPainted(false);
        startButton.addActionListener((ActionEvent e) -> startGame());
        menuPanel.add(startButton, gbc);

        gbc.gridy++;
        JButton quitButton = new JButton("Quit");
        quitButton.setFont(new Font("Arial", Font.PLAIN, 20));
        quitButton.setFocusPainted(false);
        quitButton.addActionListener((ActionEvent e) -> System.exit(0));
        menuPanel.add(quitButton, gbc);

        add(menuPanel);
        menuPanel.setPreferredSize(new Dimension(600, 600));
    }

    private void startGame() {
        remove(menuPanel);          // remove the main menu
        gamePanel = new GamePanel(); // create and add the game panel
        add(gamePanel);
        revalidate();
        repaint();
        gamePanel.requestFocusInWindow();
    }
}
