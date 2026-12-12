
package qgms.ui;

import javax.swing.*;
import java.awt.*;

public class WelcomePage {

    private static final Color BACKGROUND =
            Color.decode("#15275C");

    private static final Color PANEL_COLOR =
            Color.decode("#143778");

    private static final Color BORDER_COLOR =
            Color.decode("#4B69AA");

    private static final Color BUTTON_COLOR =
            Color.decode("#376EF5");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WelcomePage::createWindow);
    }

    private static void createWindow() {

        JFrame frame = new JFrame("QGMS");

        frame.setSize(1000, 650);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLayout(null);
        frame.getContentPane().setBackground(BACKGROUND);

        // Main Rounded Panel
        RoundedPanel panel = new RoundedPanel();
        panel.setBounds(255, 20, 490, 570);
        panel.setLayout(null);

        frame.add(panel);

        // Logo Image
        JLabel logo = createImage(
                "qgms_logo.png", 150, 110
        );

        logo.setBounds(170, 15, 150, 110);
        panel.add(logo);

        // Main Title
        JLabel title = new JLabel("QGMS");
        title.setBounds(0, 130, 490, 65);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 55));
        title.setForeground(Color.WHITE);

        panel.add(title);

        // Subtitle
        JLabel subtitle = new JLabel(
                "<html><center>"
                + "Quiz and Grade<br>"
                + "Management System"
                + "</center></html>"
        );

        subtitle.setBounds(0, 190, 490, 60);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        subtitle.setFont(new Font("Poppins", Font.BOLD, 18));
        subtitle.setForeground(Color.decode("#D8DEF0"));

        panel.add(subtitle);

        // Graduation Image
        JLabel graduation = createImage(
                "graduation.png", 280, 240
        );

        graduation.setBounds(105, 250, 280, 220);
        panel.add(graduation);

        // Get Started Button
        JButton startButton = new JButton("Get Started") {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(BUTTON_COLOR);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        25, 25
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        startButton.setBounds(125, 490, 240, 50);
        startButton.setFont(new Font("Poppins", Font.BOLD, 18));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorderPainted(false);
        startButton.setContentAreaFilled(false);
        startButton.setOpaque(false);
        startButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        // Open Login Form
        startButton.addActionListener(e -> {

            LoginForm login = new LoginForm();

            login.setLocationRelativeTo(null);
            login.setVisible(true);

            frame.dispose();
        });

        panel.add(startButton);

        frame.setVisible(true);
    }

    // Image Loader
    private static JLabel createImage(
            String path,
            int width,
            int height
    ) {

        JLabel label = new JLabel();

        java.net.URL imageURL =
                WelcomePage.class.getResource(path);

        if (imageURL == null) {
            label.setText("Image not found: " + path);
            label.setForeground(Color.WHITE);
            label.setHorizontalAlignment(
                    SwingConstants.CENTER
            );
            return label;
        }

        ImageIcon original = new ImageIcon(imageURL);

        Image scaledImage = original.getImage()
                .getScaledInstance(
                        width,
                        height,
                        Image.SCALE_SMOOTH
                );

        label.setIcon(new ImageIcon(scaledImage));
        label.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        return label;
    }

    // Rounded Panel
    static class RoundedPanel extends JPanel {

        private final int radius = 30;

        public RoundedPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(PANEL_COLOR);

            g2.fillRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius, radius
            );

            g2.setColor(BORDER_COLOR);

            g2.drawRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius, radius
            );

            g2.dispose();
        }
    }
}
