package qgms.ui;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class LoginForm extends JFrame {

    private static final Color BG = new Color(29, 54, 105);
    private static final Color LEFT_BG = new Color(25, 62, 132);
    private static final Color BUTTON = new Color(52, 105, 235);
    private static final Color BORDER = new Color(61, 111, 190);
    private static final Color TEXT = Color.WHITE;
    private static final Color MUTED = new Color(185, 200, 230);
    private static final Color ACCENT = new Color(145, 190, 255);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;

    public LoginForm() {
        setTitle("QGMS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 760);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setIconImage(loadImage("/qgms/ui/qgms_icon.png", 64, 64));
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2, 0, 0));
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
        c.insets = new Insets(25, 40, 5, 40);
        JLabel logo = imageLabel("/qgms/ui/qgms_logo.png", 120, 120);
        panel.add(logo, c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 2, 40);
        panel.add(label("New to", 27, ACCENT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 5, 40);
        panel.add(label("QGMS", 48, TEXT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 60, 14, 60);
        panel.add(horizontalLine(), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 20, 40);
        panel.add(htmlLabel("Secure, smart, seamless<br>manage quizzes & grades<br>effortlessly with QGMS", 21, TEXT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 40, 12, 40);
        panel.add(imageLabel("/qgms/ui/graduation.png", 210, 210), c);

        c.gridy = row++;
        c.insets = new Insets(5, 40, 25, 40);
        JButton create = button("Create new account   →", 360, 58);
        create.addActionListener(e -> {
            new RegisterForm().setVisible(true);
            dispose();
        });
        panel.add(create, c);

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
        c.insets = new Insets(5, 25, 8, 25);
        content.add(imageLabel("/qgms/ui/qgms_icon.png", 72, 72), c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 3, 25);
        content.add(label("Welcome Back", 36, TEXT, true), c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 14, 25);
        content.add(label("Please sign in to your account", 21, TEXT, false), c);

        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = row++;
        c.insets = new Insets(0, 25, 5, 25);
        content.add(label("user name", 20, TEXT, true), c);

        usernameField = textField("please enter your user name");
        c.gridy = row++;
        c.insets = new Insets(0, 25, 12, 25);
        content.add(usernameField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 5, 25);
        content.add(label("user password", 20, TEXT, true), c);

        passwordField = passwordField("please enter your password");
        c.gridy = row++;
        c.insets = new Insets(0, 25, 12, 25);
        content.add(passwordField, c);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 5, 25);
        content.add(label("Select role", 20, TEXT, true), c);

        roleCombo = new JComboBox<>(new String[]{"select role", "Teacher", "Student"});
        styleCombo(roleCombo);
        c.gridy = row++;
        c.insets = new Insets(0, 25, 13, 25);
        content.add(roleCombo, c);

        JPanel options = new JPanel(new BorderLayout());
        options.setOpaque(false);
        JCheckBox remember = new JCheckBox("Remember me");
        remember.setOpaque(false);
        remember.setForeground(TEXT);
        remember.setFont(new Font("Arial", Font.PLAIN, 17));

        JLabel forgot = label("Forgot password?", 17, new Color(100, 170, 255), false);
        options.add(remember, BorderLayout.WEST);
        options.add(forgot, BorderLayout.EAST);

        c.gridy = row++;
        c.insets = new Insets(0, 25, 14, 25);
        content.add(options, c);

        JButton login = button("Log in", 500, 55);
        login.addActionListener(e -> login());
        c.gridy = row++;
        c.insets = new Insets(0, 25, 13, 25);
        content.add(login, c);

        JLabel createText = label("Do not have any account?  create a new account", 17, TEXT, false);
        c.gridy = row;
        c.insets = new Insets(0, 25, 0, 25);
        content.add(createText, c);

        panel.add(content);
        return panel;
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = realPassword(passwordField, "please enter your password");
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || username.equals("please enter your user name")) {
            showMessage("Please enter your username.");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showMessage("Please enter your password.");
            passwordField.requestFocus();
            return;
        }
        if (role == null || role.equals("select role")) {
            showMessage("Please select your role.");
            return;
        }

        if (role.equals("Teacher") && username.equals("teacher") && password.equals("1234")) {
            showMessage("Teacher login successful!\nTeacher Dashboard will be connected here.");
            return;
        }

        if (role.equals("Student") && username.equals("student") && password.equals("1234")) {
            showMessage("Student login successful!\nStart Quiz screen will be connected here.");
            return;
        }

        showMessage("Invalid username, password or role.");
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "QGMS", JOptionPane.INFORMATION_MESSAGE);
    }

    private JTextField textField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(new Font("Arial", Font.PLAIN, 19));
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
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(MUTED);
                }
            }
        });
        return field;
    }

    private JPasswordField passwordField(String placeholder) {
        JPasswordField field = new JPasswordField(placeholder);
        field.setFont(new Font("Arial", Font.PLAIN, 19));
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
                if (new String(field.getPassword()).isEmpty()) {
                    field.setEchoChar((char) 0);
                    field.setText(placeholder);
                    field.setForeground(MUTED);
                }
            }
        });
        return field;
    }

    private String realPassword(JPasswordField field, String placeholder) {
        String value = new String(field.getPassword());
        return value.equals(placeholder) ? "" : value;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Arial", Font.PLAIN, 19));
        combo.setForeground(MUTED);
        combo.setBackground(BG);
        combo.setBorder(new LineBorder(BORDER, 1));
        combo.setPreferredSize(new Dimension(500, 52));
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
