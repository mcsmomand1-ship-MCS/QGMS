package qgms.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class StudentStartQuizForm extends JFrame {

    private JTextField txtID, txtName;
    private JComboBox<String> quiz;

    Color purple = new Color(69, 58, 190);
    Color blue = new Color(18, 24, 205);
    Color grey = new Color(242, 242, 242);
    Color paleBlue = new Color(235, 241, 255);
    Color paleGreen = new Color(239, 255, 235);

    public StudentStartQuizForm() {

        setTitle("QGMS");
        setSize(850, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(null);
        main.setBackground(new Color(248, 249, 255));
        setContentPane(main);

        // HEADER - PURPLE GRADIENT
        JPanel header = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(76, 57, 200),
                    getWidth(), 0, new Color(66, 49, 185)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        header.setOpaque(false);
        header.setBounds(20, 20, 810, 75);
        main.add(header);


        JLabel logo = new JLabel();
        logo.setBounds(15, 15, 45, 45);
        
        try {
           
            String logoPath = "C:\\Users\\ZIAPC~1\\AppData\\Local\\Temp\\Rar$DIa6556.20324\\qgms-icon.png"; 
            ImageIcon originalIcon = new ImageIcon(logoPath);
            
         
            if (originalIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                Image img = originalIcon.getImage();
                Image scaledImg = img.getScaledInstance(45, 45, Image.SCALE_SMOOTH);
                logo.setIcon(new ImageIcon(scaledImg));
            } else {
           
                logo.setIcon(new DrawIcon("cap", Color.WHITE, 42));
            }
        } catch (Exception ex) {
            logo.setIcon(new DrawIcon("cap", Color.WHITE, 42));
        }
        header.add(logo);

        JLabel title = new JLabel("QGMS", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(Color.WHITE);
        title.setBounds(300, 15, 200, 45);
        header.add(title);


        JLabel headingIcon = new JLabel(
            new DrawIcon("pencil", purple, 27)
        );
        headingIcon.setBounds(310, 105, 35, 35);
        main.add(headingIcon);

        JLabel heading = new JLabel("Start Your Quiz");
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setBounds(345, 105, 230, 35);
        main.add(heading);

        JLabel subtitle = new JLabel(
            "<html><center>Please enter your student information before starting the quiz.<br>"
            + "Make sure your Student ID and name are correct.</center></html>",
            SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitle.setBounds(150, 140, 550, 35);
        main.add(subtitle);

        // STUDENT INFORMATION PANEL
        JPanel student = new JPanel(null);
        student.setBackground(grey);
        student.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        student.setBounds(65, 205, 430, 370);
        main.add(student);

        JLabel studentIcon = new JLabel(
            new DrawIcon("person", new Color(77, 132, 220), 21)
        );

        studentIcon.setBounds(25, 12, 25, 25);
        student.add(studentIcon);

        JLabel studentTitle = new JLabel("Student Information");
        studentTitle.setFont(new Font("Arial", Font.BOLD, 15));
        studentTitle.setForeground(new Color(77, 132, 220));
        studentTitle.setBounds(55, 12, 280, 25);
        student.add(studentTitle);

        addSeparator(student, 18, 40, 394);
        addLabel(student, "Student ID", 25, 49);


        txtID = createField("Enter your Student ID", "id");
        txtID.setBounds(18, 72, 394, 43);
        student.add(txtID);

        addLabel(student, "Student Name", 25, 122);

      
        txtName = createField("Enter your full name", "name");
        txtName.setBounds(18, 145, 394, 43);
        student.add(txtName);

        addLabel(student, "Select Quiz", 25, 195);

        quiz = new JComboBox<>(new String[]{
            "-Choose a quiz-",
            "Computer Science",
            "Mathematics",
            "English",
            "General Knowledge"
        });

        quiz.setFont(new Font("Arial", Font.PLAIN, 14));
        quiz.setBounds(18, 218, 394, 43);
        student.add(quiz);

        // START BUTTON
        JButton start = new JButton("Start Quiz");
        start.setBounds(18, 273, 394, 48);
        start.setFont(new Font("Arial", Font.BOLD, 19));
        start.setForeground(Color.WHITE);
        start.setBackground(blue);
        start.setFocusPainted(false);
        start.setBorderPainted(false);
        student.add(start);
        start.addActionListener(e -> startQuiz());

        // CLEAR BUTTON
        JButton clear = new JButton("Clear");
        clear.setIcon(new DrawIcon("refresh", new Color(200, 160, 50), 19));
        clear.setIconTextGap(8);
        clear.setBounds(32, 325, 170, 40);
        clear.setFont(new Font("Arial", Font.BOLD, 14));
        clear.setBackground(new Color(255, 242, 194));
        clear.setForeground(new Color(200, 160, 50));
        clear.setFocusPainted(false);
        clear.setBorderPainted(false);
        student.add(clear);
        clear.addActionListener(e -> clearForm());

        // BACK BUTTON
        JButton back = new JButton("←  Back");
        back.setBounds(226, 325, 170, 40);
        back.setFont(new Font("Arial", Font.BOLD, 14));
        back.setBackground(new Color(205, 205, 205));
        back.setFocusPainted(false);
        student.add(back);
        back.addActionListener(e -> clearForm());

        // QUIZ INSTRUCTIONS PANEL
        JPanel instructions = new JPanel(null);
        instructions.setBackground(paleBlue);
        instructions.setBorder(new LineBorder(new Color(220, 228, 246), 1, true));
        instructions.setBounds(510, 205, 275, 190);
        main.add(instructions);

        JLabel instructionIcon = new JLabel(
            new DrawIcon("info", new Color(72, 145, 220), 21)
        );

        instructionIcon.setBounds(65, 12, 25, 25);
        instructions.add(instructionIcon);

        JLabel instructionTitle = new JLabel("Quiz Instructions");
        instructionTitle.setFont(new Font("Arial", Font.BOLD, 15));
        instructionTitle.setForeground(new Color(72, 125, 210));
        instructionTitle.setBounds(95, 12, 165, 25);
        instructions.add(instructionTitle);

        addSeparator(instructions, 25, 43, 225);

        JTextArea instructionText = new JTextArea(
            "• Read each question carefully.\n"
            + "• Choose the best answer.\n"
            + "• You cannot return to a question\n"
            + "  after moving to the next one.\n"
            + "• Make sure you submit before\n"
            + "  the time is over."
        );

        instructionText.setFont(new Font("Arial", Font.PLAIN, 12));
        instructionText.setOpaque(false);
        instructionText.setEditable(false);
        instructionText.setBounds(27, 53, 235, 130);
        instructions.add(instructionText);

        // QUIZ DETAILS PANEL
        JPanel details = new JPanel(null);
        details.setBackground(paleGreen);
        details.setBorder(new LineBorder(new Color(225, 245, 220), 1, true));
        details.setBounds(510, 405, 275, 170);
        main.add(details);

        JLabel detailsTitle = new JLabel("Quiz Details", SwingConstants.CENTER);
        detailsTitle.setFont(new Font("Arial", Font.BOLD, 19));
        detailsTitle.setForeground(new Color(105, 180, 90));
        detailsTitle.setBounds(10, 10, 255, 30);
        details.add(detailsTitle);

        addDetail(details, "Total Questions", "10", "question", 49);
        addDetail(details, "Total Marks", "20", "star", 91);
        addDetail(details, "Time Limit", "15 Minutes", "clock", 133);

        setVisible(true);
    }

    // GRAPHIC ICONS
    static class DrawIcon implements Icon {
        private String type;
        private Color color;
        private int size;

        public DrawIcon(String type, Color color, int size) {
            this.type = type;
            this.color = color;
            this.size = size;
        }

        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x, y);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int s = size;

            switch (type) {
                case "person":
                    g2.drawOval(s/3, 2, s/3, s/3);
                    g2.drawArc(s/5, s/2, s*3/5, s/2, 0, 180);
                    break;
                    
  
                case "pencil":
                   
                    g2.drawLine(s/4, s*3/4, s*3/4, s/4);
                    g2.drawLine(s/3, s*4/5, s*4/5, s/3);
              
                    g2.drawLine(s/4, s*3/4, s/5, s*4/5);
                    g2.drawLine(s/3, s*4/5, s/5, s*4/5);
                 
                    g2.drawLine(s/5, s*5/6, s*4/5, s*5/6);
                    break;

                case "info":
                    g2.fillOval(1, 1, s-2, s-2);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(s/2-1, s/4, 3, 3);
                    g2.fillRoundRect(s/2-1, s/2, 3, s/3, 2, 2);
                    break;
                case "question":
                    g2.drawOval(2, 2, s-4, s-4);
                    g2.setFont(new Font("Arial", Font.BOLD, s*2/3));
                    FontMetrics fm = g2.getFontMetrics();
                    String q = "?";
                    g2.drawString(q, (s-fm.stringWidth(q))/2, s*3/4);
                    break;
                case "star":
                    int[] sx = { s/2, s*3/5, s-1, s*2/3, s*4/5, s/2, s/5, s/3, 1, s*2/5 };
                    int[] sy = { 1, s*2/5, s*2/5, s*3/5, s-1, s*4/5, s-1, s*3/5, s*2/5, s*2/5 };
                    g2.fillPolygon(sx, sy, 10);
                    break;
                case "clock":
                    g2.drawOval(2, 2, s-4, s-4);
                    g2.drawLine(s/2, s/5, s/2, s/2);
                    g2.drawLine(s/2, s/2, s*3/4, s*3/5);
                    break;
                case "refresh":
                    g2.drawArc(3, 3, s-6, s-6, 40, 280);
                    g2.drawLine(s*3/4, 1, s-2, s/4);
                    g2.drawLine(s*3/4, 1, s*3/4, s/3);
                    break;
                case "cap":
                    int[] cx = { 1, s/2, s-1, s/2 };
                    int[] cy = { s/3, 1, s/3, s*2/3 };
                    g2.fillPolygon(cx, cy, 4);
                    g2.drawLine(s/5, s/2, s/5, s*3/4);
                    g2.drawArc(s/5, s/2, s*3/5, s/2, 180, 180);
                    break;
            }
            g2.dispose();
        }
    }


    private JTextField createField(String hint, String iconType) {
        JTextField field = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(100, 100, 100));
                g2.setStroke(new BasicStroke(1.8f));

                if ("id".equals(iconType)) {
                 
                    g2.drawRoundRect(12, 14, 22, 15, 3, 3); 
                    g2.drawOval(15, 17, 5, 5); 
                    g2.drawArc(14, 23, 7, 4, 0, 180); 
                    g2.drawLine(23, 18, 30, 18); 
                    g2.drawLine(23, 22, 30, 22); 
                } else if ("name".equals(iconType)) {
                    
                    g2.drawOval(17, 10, 12, 12); 
                    g2.drawArc(12, 24, 22, 12, 0, 180); 
                }

                // PLACEHOLDER
                if (getText().isEmpty()) {
                    g2.setColor(new Color(145, 145, 145));
                    g2.setFont(new Font("Arial", Font.PLAIN, 14));
                    Insets insets = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int x = insets.left + 2;
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(hint, x, y);
                }
                g2.dispose();
            }
        };

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(195, 195, 195), 1, true),
            new EmptyBorder(7, 42, 7, 12)
        ));
        return field;
    }

    // LABEL
    private void addLabel(JPanel panel, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setBounds(x, y, 250, 22);
        panel.add(label);
    }

    // SEPARATOR
    private void addSeparator(JPanel panel, int x, int y, int width) {
        JSeparator line = new JSeparator();
        line.setBounds(x, y, width, 1);
        panel.add(line);
    }

    // QUIZ DETAILS
    private void addDetail(JPanel panel, String text, String value, String iconType, int y) {
        addSeparator(panel, 20, y - 5, 235);
        JLabel icon = new JLabel(
            new DrawIcon(iconType, iconType.equals("star") ? new Color(220, 175, 45) : new Color(85, 105, 85), 17)
        );
        icon.setBounds(25, y + 3, 20, 20);
        panel.add(icon);

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setBounds(48, y, 140, 25);
        panel.add(label);

        JLabel result = new JLabel(value, SwingConstants.RIGHT);
        result.setFont(new Font("Arial", Font.BOLD, 13));
        result.setBounds(185, y, 75, 25);
        panel.add(result);
    }

    private void clearForm() {
        txtID.setText("");
        txtName.setText("");
        quiz.setSelectedIndex(0);
    }

    private void startQuiz() {
        String id = txtID.getText().trim();
        String name = txtName.getText().trim();

        if (id.isEmpty() || name.isEmpty() || quiz.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter Student ID, Student Name and select a quiz.",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JOptionPane.showMessageDialog(
            this,
            "Welcome " + name
            + "\nStudent ID: " + id
            + "\nQuiz: " + quiz.getSelectedItem()
            + "\nTotal Questions: 10"
            + "\nTotal Marks: 20"
            + "\nTime Limit: 15 Minutes",
            "QGMS",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StudentStartQuizForm();
        });
    }
}