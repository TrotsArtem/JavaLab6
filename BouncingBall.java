import javax.swing.*;
import java.awt.*;

public class BouncingBall extends JFrame {

    static class BallPanel extends JPanel {
        private static final int RADIUS = 25;
        private double x = 100, y = 100;
        private double vx = 4, vy = 3;

        BallPanel() {
            setBackground(Color.WHITE);
            new Timer(16, e -> { step(); repaint(); }).start();
        }

        private void step() {
            x += vx;
            y += vy;

            int w = getWidth(), h = getHeight();

            if (x - RADIUS < 0) {
                x = RADIUS;
                vx = -vx;
            } else if (x + RADIUS > w) {
                x = w - RADIUS;
                vx = -vx;
            }
            if (y - RADIUS < 0) {
                y = RADIUS;
                vy = -vy;
            } else if (y + RADIUS > h) {
                y = h - RADIUS;
                vy = -vy;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0x2980B9));
            g2.fillOval((int) (x - RADIUS), (int) (y - RADIUS), RADIUS * 2, RADIUS * 2);
            g2.setColor(Color.DARK_GRAY);
            g2.drawOval((int) (x - RADIUS), (int) (y - RADIUS), RADIUS * 2, RADIUS * 2);
        }
    }

    public BouncingBall() {
        super("Пружний відскок кола");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(new BallPanel());
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BouncingBall().setVisible(true));
    }
}
