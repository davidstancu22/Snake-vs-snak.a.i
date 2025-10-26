import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Main game window for Snake vs Snak.a.i.
 * Shows the start and quit.
 */
public class GameFrame extends JFrame {
    // panels for the menu and the actual game
    private JPanel menu;
    private GamePanel game;
    //constructor that sets up the frame
    public GameFrame() {
        setTitle("Snake vs Snak.a.i"); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        showMenu();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    // creates the menu screen with buttons
    private void showMenu() {
        //panel for menu
        menu = new JPanel();
        menu.setLayout(new GridBagLayout());
        menu.setBackground(Color.BLACK);
        menu.setPreferredSize(new Dimension(600, 600));
        //constraints for positioning components
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(15, 15, 15, 15);
        c.gridx = 0;
        c.gridy = 0;
        // create the title label
        JLabel titleLabel = new JLabel();
        titleLabel.setText("Snake vs Snak.a.i");
        Font f = new Font("Arial", Font.BOLD, 36);
        titleLabel.setFont(f);
        titleLabel.setForeground(Color.GREEN);
        titleLabel.setForeground(new Color(50, 205, 50));
        menu.add(titleLabel, c);
        GridBagConstraints c2 = new GridBagConstraints();
        c2.gridx = 0;
        c2.gridy = 1;
        c2.insets = new Insets(15, 15, 15, 15);
        // start button to launch the game
        JButton startBtn = new JButton("Start Game");
        startBtn.setFont(new Font("Arial", Font.PLAIN, 20));
        startBtn.setFocusPainted(false);
        startBtn.addActionListener((ActionEvent e) -> startGame());
        menu.add(startBtn, c2);
        GridBagConstraints c3 = new GridBagConstraints();
        c3.gridx = 0;
        c3.gridy = 2;
        c3.insets = new Insets(15, 15, 15, 15);
        // quit button to exit the game
        JButton quitBtn = new JButton("Quit");
        quitBtn.setFont(new Font("Arial", Font.PLAIN, 20));
        quitBtn.addActionListener((ActionEvent e) -> {
            System.out.println("Exiting..."); // just to see something in console
            System.exit(0);
        });
        menu.add(quitBtn, c3);
        Container pane = getContentPane();
        pane.removeAll();
        pane.add(menu);
        pane.validate();
        pane.revalidate();
        pane.repaint();
        menu.revalidate();
        menu.repaint();
    }
    // helper to make buttons
    private JButton makeButton(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.PLAIN, 20));
        b.setFocusPainted(false);
        b.addActionListener(action);
        return b;
    }
    // removes the menu and starts the actual game panel
    private void startGame() {
        getContentPane().remove(menu);
        game = new GamePanel();
        getContentPane().add(game);
        revalidate();
        repaint();
        game.requestFocusInWindow();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameFrame::new);
    }
}