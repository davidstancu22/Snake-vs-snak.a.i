import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// start menu
// restart
// pause menu

public class ui implements ActionListener {
    void demo() {
        JFrame frame = new JFrame("component");
        JButton button = new JButton("Ok");
        frame.add(button, BorderLayout.SOUTH);
        JPanel panel = new JPanel();
        frame.add(panel);
        Color green = new Color(0, 100, 0);
        panel.setBackground(green);
        frame.setSize(400, 300);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    public static void main(String[] args) {
        new ui().demo();
    }
}
