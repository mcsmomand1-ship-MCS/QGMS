package qgms.ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class RegisterForm extends JFrame {

    private static final Color BG = new Color(29, 54, 105);
    private static final Color LEFT_BG = new Color(25, 62, 132);
    private static final Color BUTTON = new Color(52, 105, 235);
    private static final Color BORDER = new Color(61, 111, 190);
    private static final Color TEXT = Color.WHITE;
    private static final Color MUTED = new Color(185, 200, 230);
    private static final Color ACCENT = new Color(145, 190, 255);

    private JTextField fullNameField;
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public RegisterForm() {
        setTitle("QGMS - Create New Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 760);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setIconImage(loadImage("/qgms/ui/qgms_icon.png", 64, 64));
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(BG);
        root.add(buildLeftPanel());
        root.add(buildRightPanel());
        setContentPane(root);
    }

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LEFT_BG);
        panel.setBorder(new LineBorder(BORDER, 1));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.anchor = GridBagConstraints.CENTER;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 40, 0, 40);

        int row = 0;

        c.gridy = row++;
        c.insets = new Insets(18, 40, 2, 40);
        panel.add(imageLabel("/qgms/ui/qgms_logo.png", 100, 100), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 0, 40);
        panel.add(label("WELCOME BACK TO", 20, ACCENT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 0, 40);
        panel.add(label("QGMS", 48, TEXT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 3, 40);
        panel.add(label("Quiz & Grade Management System", 21, TEXT, false), c);

        c.gridy = row++;
        c.insets = new Insets(0, 55, 18, 55);
        panel.add(horizontalLine(), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 18, 40);
        panel.add(htmlLabel("Sign in to access your account and<br>seamlessly resume where you left", 21, TEXT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 15, 40);
        panel.add(imageLabel("/qgms/ui/graduation.png", 180, 180), c);

        c.gridy = row++;
        c.insets = new Insets(5, 40, 20, 40);
        JButton back = button("Back to Sign in   ←", 360, 58);
        back.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
        panel.add(back, c);

        return panel;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);
        panel.setBorder(new LineBorder(BORDER, 1));

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setPreferredSize(new Dimension(560, 650));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 25, 0, 25);

        int row = 0;

        c.gridy = row++;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(0, 25, 5, 25);
        content.add(imageLabel("/qgms/ui/qgms_icon.png", 60, 60), c);

        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = row++;
        c.insets = new Insets(0, 25, 2, 25);
        content.add(label("create new account", 34, TEXT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 8, 25);
        content.add(label("Please fill in the details to register", 21, TEXT, false), c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 4, 25);
        content.add(label("full name", 20, TEXT, false), c);
        fullNameField = textField("Enter your full name");
        c.gridy = row++;
        c.insets = new Insets(0, 25, 7, 25);
        content.add(fullNameField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 4, 25);
        content.add(label("User name", 20, TEXT, false), c);
        usernameField = textField("Choose a User name");
        c.gridy = row++;
        c.insets = new Insets(0, 25, 7, 25);
        content.add(usernameField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 4, 25);
        content.add(label("Email", 20, TEXT, false), c);
        emailField = textField("Enter your Email");
        c.gridy = row++;
        c.insets = new Insets(0, 25, 7, 25);
        content.add(emailField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 4, 25);
        content.add(label("Password", 20, TEXT, false), c);
        passwordField = passwordField("Create a password");
        c.gridy = row++;
        c.insets = new Insets(0, 25, 7, 25);
        content.add(passwordField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 4, 25);
        content.add(label("Confirm Password", 20, TEXT, false), c);
        confirmPasswordField = passwordField("Confirm your password");
        c.gridy = row++;
        c.insets = new Insets(0, 25, 12, 25);
        content.add(confirmPasswordField, c);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 30, 0));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(500, 55));

        JButton signup = button("Sign up", 220, 55);
        JButton clear = button("Clear", 220, 55);
        signup.addActionListener(e -> register());
        clear.addActionListener(e -> clearFields());
        buttons.add(signup);
        buttons.add(clear);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 12, 25);
        content.add(buttons, c);

        c.gridy = row;
        c.insets = new Insets(0, 25, 0, 25);
        content.add(label("Already have an account?  Sign In", 17, TEXT, false), c);

        panel.add(content);
        return panel;
    }

    private void register() {
        String fullName = realText(fullNameField, "Enter your full name");
        String username = realText(usernameField, "Choose a User name");
        String email = realText(emailField, "Enter your Email");
        String password = realPassword(passwordField, "Create a password");
        String confirm = realPassword(confirmPasswordField, "Confirm your password");

        if (fullName.isEmpty()) { show("Please enter your full name."); return; }
        if (username.isEmpty()) { show("Please enter a username."); return; }
        if (email.isEmpty()) { show("Please enter your email."); return; }
        if (password.isEmpty()) { show("Please create a password."); return; }
        if (confirm.isEmpty()) { show("Please confirm your password."); return; }
        if (!password.equals(confirm)) { show("Passwords do not match."); return; }

        show("Account created successfully!");
        new LoginForm().setVisible(true);
        dispose();
    }

    private void clearFields() {
        resetText(fullNameField, "Enter your full name");
        resetText(usernameField, "Choose a User name");
        resetText(emailField, "Enter your Email");
        resetPassword(passwordField, "Create a password");
        resetPassword(confirmPasswordField, "Confirm your password");
    }

    private void resetText(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(MUTED);
    }

    private void resetPassword(JPasswordField field, String placeholder) {
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(MUTED);
    }

    private String realText(JTextField field, String placeholder) {
        String value = field.getText().trim();
        return value.equals(placeholder) ? "" : value;
    }

    private String realPassword(JPasswordField field, String placeholder) {
        String value = new String(field.getPassword());
        return value.equals(placeholder) ? "" : value;
    }

    private JTextField textField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(new Font("Arial", Font.PLAIN, 18));
        field.setForeground(MUTED);
        field.setBackground(BG);
        field.setCaretColor(TEXT);
        field.setBorder(new LineBorder(BORDER, 1));
        field.setPreferredSize(new Dimension(500, 52));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) resetText(field, placeholder);
            }
        });
        return field;
    }

    private JPasswordField passwordField(String placeholder) {
        JPasswordField field = new JPasswordField(placeholder);
        field.setFont(new Font("Arial", Font.PLAIN, 18));
        field.setForeground(MUTED);
        field.setBackground(BG);
        field.setCaretColor(TEXT);
        field.setEchoChar((char) 0);
        field.setBorder(new LineBorder(BORDER, 1));
        field.setPreferredSize(new Dimension(500, 52));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (new String(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•');
                    field.setForeground(TEXT);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (new String(field.getPassword()).isEmpty()) resetPassword(field, placeholder);
            }
        });
        return field;
    }

    private JButton button(String text, int width, int height) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 21));
        b.setForeground(TEXT);
        b.setBackground(BUTTON);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(width, height));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel label(String text, int size, Color color, boolean bold) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    private JLabel htmlLabel(String text, int size, Color color, boolean bold) {
        return label("<html><div style='text-align:center;'>" + text + "</div></html>", size, color, bold);
    }

    private JPanel horizontalLine() {
        JPanel line = new JPanel();
        line.setBackground(new Color(65, 120, 205));
        line.setPreferredSize(new Dimension(500, 4));
        return line;
    }

    private JLabel imageLabel(String path, int width, int height) {
        Image image = loadImage(path, width, height);
        JLabel label = new JLabel();
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(width, height));
        if (image == null) {
            label.setText("IMAGE NOT FOUND");
            label.setForeground(TEXT);
            label.setFont(new Font("Arial", Font.BOLD, 14));
        } else {
            label.setIcon(new ImageIcon(image));
        }
        return label;
    }

    private Image loadImage(String path, int width, int height) {
        java.net.URL url = getClass().getResource(path);
        if (url == null) return null;
        return new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message, "QGMS", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterForm().setVisible(true));
    }
}
