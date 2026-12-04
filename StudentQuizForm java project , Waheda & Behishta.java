package qgms.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import java.awt.Image;

//یکامپورتیشن جدید 
import javax.swing.plaf.basic.BasicButtonUI;
/**
 * Student Quiz Screen for QGMS
 *
 * Features:
 * - MCQ, Short Answer and Descriptive questions
 * - Previous / Next navigation
 * - Progress display
 * - Answer persistence while moving between questions
 * - Empty-answer validation
 * - Final submission confirmation
 * - Sample questions when database is not ready
 *
 * Database integration can later replace loadSampleQuestions().
 */
public class StudentQuizForm extends JFrame {

    // -------------------- QGMS Theme --------------------
    private static final Color PURPLE = new Color(65, 42, 194);
    private static final Color PURPLE_DARK = new Color(44, 31, 154);
    private static final Color PURPLE_LIGHT = new Color(242, 239, 255);
    private static final Color GREEN = new Color(20, 164, 79);
    private static final Color BG = new Color(247, 248, 252);
    private static final Color TEXT = new Color(28, 28, 34);
    private static final Color MUTED = new Color(102, 105, 116);
    private static final Color BORDER = new Color(224, 226, 234);

    // -------------------- Data --------------------
    private final List<Question> questions = new ArrayList<>();
    private int currentIndex = 0;

    // -------------------- Header / Info --------------------
    private JLabel lblQuizTitle;
    private JLabel lblQuestionCounter;
    private JLabel lblMarks;

    // -------------------- Question Area --------------------
    private JLabel lblQuestionType;
    private JTextArea txtQuestion;

    private JPanel answerCardPanel;
    private CardLayout answerCardLayout;

    // MCQ
    private JRadioButton radioA;
    private JRadioButton radioB;
    private JRadioButton radioC;
    private JRadioButton radioD;
    private ButtonGroup optionGroup;

    // Written answer
    private JTextArea txtWrittenAnswer;
    private JScrollPane writtenScrollPane;

    // -------------------- Progress / Buttons --------------------
    private JLabel lblProgressText;
    private JLabel lblProgressPercent;
    private JProgressBar progressBar;

    private JButton btnPrevious;
    private JButton btnNext;
    private JButton btnSubmit;

    public StudentQuizForm() {
        setTitle("QGMS - Student Quiz");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 700));
        setSize(1180, 780);
        setLocationRelativeTo(null);

        // Current task is GUI-focused.
        // If the database connection is ready later, replace this with loadQuestionsFromDatabase().
        loadSampleQuestions();

        initUI();

        if (!questions.isEmpty()) {
            showQuestion(0);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "No quiz questions are available.",
                    "QGMS",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // =========================================================
    // UI
    // =========================================================
    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 36, 24, 36));

        content.add(createQuizInfoPanel());
        content.add(Box.createVerticalStrut(18));
        content.add(createQuestionPanel());

        JScrollPane mainScroll = new JScrollPane(content);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        mainScroll.setBackground(BG);

        root.add(mainScroll, BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);
    }
// کداین قسمت بخش ادمین ا اضافه شده 
    private JPanel createHeader() {
JPanel header = new JPanel(new BorderLayout()); header.setBackground(PURPLE_DARK); header.setBorder(new EmptyBorder(18, 32, 18, 32));
// Logo
ImageIcon icon = new ImageIcon(
        getClass().getResource("/qgms-logo.png")
);

Image image = icon.getImage().getScaledInstance(
        100, 90, Image.SCALE_SMOOTH
);

JLabel logo = new JLabel(new ImageIcon(image));

// Brand
JPanel brand = new JPanel();
brand.setOpaque(false);
brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));

// Text part
JPanel textBrand = new JPanel();
textBrand.setOpaque(false);
textBrand.setLayout(new BoxLayout(textBrand, BoxLayout.Y_AXIS));

JLabel title = new JLabel("QGMS");
title.setForeground(Color.WHITE);
title.setFont(new Font("SansSerif", Font.BOLD, 26));

JLabel subtitle = new JLabel("Quiz & Grade Management System");
subtitle.setForeground(new Color(225, 222, 255));
subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

textBrand.add(title);
textBrand.add(Box.createVerticalStrut(2));
textBrand.add(subtitle);

// Add logo and text together
brand.add(logo);
brand.add(Box.createHorizontalStrut(12));
brand.add(textBrand);


// قسمت ادمین 
JPanel adminCard = new JPanel(new BorderLayout(12, 0));
adminCard.setBackground(Color.WHITE);
adminCard.setLayout(new BorderLayout(12, 0));
adminCard.setBorder(new EmptyBorder(8, 12, 8, 14));
adminCard.setPreferredSize(new Dimension(225, 54));

// Admin Icon
JLabel adminIcon = new JLabel("👤");
adminIcon.setHorizontalAlignment(SwingConstants.CENTER);
adminIcon.setPreferredSize(new Dimension(38, 38));

// Admin Name and Role
JPanel adminInfo = new JPanel();
adminInfo.setOpaque(false);
adminInfo.setLayout(new BoxLayout(adminInfo, BoxLayout.Y_AXIS));

JLabel adminName = new JLabel("Hamid Momand");
adminName.setForeground(TEXT);
adminName.setFont(new Font("SansSerif", Font.BOLD,10));



JLabel adminRole = new JLabel("Administrator");
adminRole.setForeground(MUTED);
adminRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));

adminInfo.add(Box.createVerticalGlue());
adminInfo.add(adminName);
adminInfo.add(Box.createVerticalStrut(2));
adminInfo.add(adminRole);
adminInfo.add(Box.createVerticalGlue());

// Dropdown Arrow
JLabel arrow = new JLabel("▾");
arrow.setForeground(PURPLE_DARK);
arrow.setFont(new Font("SansSerif", Font.BOLD, 16));

// Add to Card
adminCard.add(adminIcon, BorderLayout.WEST);
adminCard.add(adminInfo, BorderLayout.CENTER);
adminCard.add(arrow, BorderLayout.EAST);

// Admin Position on Right
JPanel adminHolder = new JPanel(
    new FlowLayout(FlowLayout.RIGHT, 20, 0)
);
adminHolder.setOpaque(false);
adminHolder.add(adminCard);

header.add(brand, BorderLayout.WEST);
header.add(adminHolder, BorderLayout.EAST);

return header;
}

    

    private JPanel createQuizInfoPanel() {
        JPanel panel = createWhitePanel();
        panel.setLayout(new GridLayout(1, 3, 0, 0));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        JPanel quizBox = createInfoBox("Quiz Title");
        lblQuizTitle = createInfoValueLabel("-");
        quizBox.add(lblQuizTitle);

        JPanel questionBox = createInfoBox("Question");
        lblQuestionCounter = createInfoValueLabel("-");
        questionBox.add(lblQuestionCounter);

        JPanel marksBox = createInfoBox("Marks");
        lblMarks = createInfoValueLabel("-");
        marksBox.add(lblMarks);

        panel.add(quizBox);
        panel.add(questionBox);
        panel.add(marksBox);

        return panel;
    }

    private JPanel createInfoBox(String label) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, BORDER),
                new EmptyBorder(18, 28, 18, 28)
        ));

        JLabel small = new JLabel(label);
        small.setForeground(PURPLE_DARK);
        small.setFont(new Font("SansSerif", Font.BOLD, 13));

        box.add(small);
        box.add(Box.createVerticalStrut(8));

        return box;
    }

    private JLabel createInfoValueLabel(String value) {
        JLabel label = new JLabel(value);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        return label;
    }

    private JPanel createQuestionPanel() {
        JPanel panel = createWhitePanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(24, 28, 22, 28)
        ));

        lblQuestionType = new JLabel("Question");
        lblQuestionType.setForeground(PURPLE_DARK);
        lblQuestionType.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblQuestionType.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtQuestion = new JTextArea();
        txtQuestion.setEditable(false);
        txtQuestion.setFocusable(false);
        txtQuestion.setLineWrap(true);
        txtQuestion.setWrapStyleWord(true);
        txtQuestion.setOpaque(false);
        txtQuestion.setForeground(TEXT);
        txtQuestion.setFont(new Font("SansSerif", Font.BOLD, 21));
        txtQuestion.setRows(2);
        txtQuestion.setBorder(new EmptyBorder(6, 0, 10, 0));
        txtQuestion.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lblQuestionType);
        panel.add(txtQuestion);
        panel.add(Box.createVerticalStrut(12));

        answerCardLayout = new CardLayout();
        answerCardPanel = new JPanel(answerCardLayout);
        answerCardPanel.setOpaque(false);
        answerCardPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        answerCardPanel.add(createMCQPanel(), "MCQ");
        answerCardPanel.add(createWrittenAnswerPanel(), "WRITTEN");

        panel.add(answerCardPanel);
        panel.add(Box.createVerticalStrut(22));
        panel.add(createProgressPanel());
        panel.add(Box.createVerticalStrut(20));
        panel.add(createNavigationPanel());

        return panel;
    }

    private JPanel createMCQPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        optionGroup = new ButtonGroup();

        radioA = createOptionRadio();
        radioB = createOptionRadio();
        radioC = createOptionRadio();
        radioD = createOptionRadio();

        optionGroup.add(radioA);
        optionGroup.add(radioB);
        optionGroup.add(radioC);
        optionGroup.add(radioD);

        panel.add(wrapOption(radioA));
        panel.add(Box.createVerticalStrut(10));
        panel.add(wrapOption(radioB));
        panel.add(Box.createVerticalStrut(10));
        panel.add(wrapOption(radioC));
        panel.add(Box.createVerticalStrut(10));
        panel.add(wrapOption(radioD));

        return panel;
    }

    private JRadioButton createOptionRadio() {
        JRadioButton radio = new JRadioButton();
        radio.setOpaque(false);
        radio.setForeground(TEXT);
        radio.setFont(new Font("SansSerif", Font.PLAIN, 16));
        radio.setFocusPainted(false);
        return radio;
    }

    private JPanel wrapOption(JRadioButton radio) {
        JPanel option = new JPanel(new BorderLayout());
        option.setBackground(Color.WHITE);
        option.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));
        option.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        option.add(radio, BorderLayout.CENTER);
        return option;
    }

    private JPanel createWrittenAnswerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel hint = new JLabel("Write your answer in the space below.");
        hint.setOpaque(true);
        hint.setBackground(PURPLE_LIGHT);
        hint.setForeground(PURPLE_DARK);
        hint.setFont(new Font("SansSerif", Font.BOLD, 13));
        hint.setBorder(new CompoundBorder(
                new LineBorder(new Color(218, 211, 252), 1, true),
                new EmptyBorder(12, 15, 12, 15)
        ));

        txtWrittenAnswer = new JTextArea();
        txtWrittenAnswer.setFont(new Font("SansSerif", Font.PLAIN, 16));
        txtWrittenAnswer.setLineWrap(true);
        txtWrittenAnswer.setWrapStyleWord(true);
        txtWrittenAnswer.setBorder(new EmptyBorder(12, 12, 12, 12));

        writtenScrollPane = new JScrollPane(txtWrittenAnswer);
        writtenScrollPane.setBorder(new LineBorder(BORDER, 1, true));
        writtenScrollPane.setPreferredSize(new Dimension(700, 210));

        panel.add(hint, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(10), BorderLayout.CENTER);

        JPanel textHolder = new JPanel(new BorderLayout());
        textHolder.setOpaque(false);
        textHolder.setBorder(new EmptyBorder(12, 0, 0, 0));
        textHolder.add(writtenScrollPane, BorderLayout.CENTER);

        panel.add(textHolder, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createProgressPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);

        lblProgressText = new JLabel("Question 1 of 1");
        lblProgressText.setForeground(TEXT);
        lblProgressText.setFont(new Font("SansSerif", Font.BOLD, 13));

        lblProgressPercent = new JLabel("0%");
        lblProgressPercent.setForeground(TEXT);
        lblProgressPercent.setFont(new Font("SansSerif", Font.BOLD, 13));

        labels.add(lblProgressText, BorderLayout.WEST);
        labels.add(lblProgressPercent, BorderLayout.EAST);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setForeground(PURPLE);
        progressBar.setBackground(new Color(232, 233, 240));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(100, 10));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

        panel.add(labels);
        panel.add(Box.createVerticalStrut(9));
        panel.add(progressBar);

        return panel;
    }

    private JPanel createNavigationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
//رنگ ها تغییر خوردن
        btnPrevious = createButton("Previous", Color.BLACK, Color.WHITE);
      
        
        //این قسمت حذف شد بخاطر اصلاح نوشته بتن 
//      btnPrevious.setBorder(new CompoundBorder(
//                new LineBorder(BORDER, 1, true),
//                new EmptyBorder(10, 22, 10, 22)
// ));
        
        btnNext = createButton("Next", PURPLE_DARK, Color.WHITE);
        btnSubmit = createButton("Submit Quiz", Color.GREEN, Color.WHITE);

        btnPrevious.addActionListener(e -> goPrevious());
        btnNext.addActionListener(e -> goNext());
        btnSubmit.addActionListener(e -> submitQuiz());

        right.add(btnPrevious);
        right.add(btnNext);
        right.add(btnSubmit);

        panel.add(right, BorderLayout.EAST);

        return panel;
    }
// کد این قسمت مکمل تغییر خورده 
    
private JButton createButton(String text, Color background, Color foreground) {
    JButton button = new JButton(text);

    button.setBackground(background);
    button.setForeground(Color.WHITE);

    button.setFont(new Font("SansSerif", Font.BOLD, 14));
    button.setFocusPainted(false);
    button.setRolloverEnabled(false);
    button.setContentAreaFilled(true);
    button.setOpaque(true);
    button.setBorderPainted(false);

    

    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    button.setPreferredSize(new Dimension(135, 43));
    button.setMargin(new Insets(11, 24, 11, 24));

    return button;
}


    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(BG);
        footer.setBorder(new EmptyBorder(8, 10, 14, 10));

        JLabel label = new JLabel("© 2026 - QGMS Quiz & Grade Management System");
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));

        footer.add(label);
        return footer;
    }

    private JPanel createWhitePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new LineBorder(BORDER, 1, true));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    // =========================================================
    // Question Navigation
    // =========================================================
    private void showQuestion(int index) {
        if (index < 0 || index >= questions.size()) {
            return;
        }

        currentIndex = index;
        Question q = questions.get(index);

        lblQuizTitle.setText(q.quizTitle);
        lblQuestionCounter.setText((index + 1) + " / " + questions.size());
        lblMarks.setText(q.marks + (q.marks == 1 ? " Mark" : " Marks"));

        txtQuestion.setText(q.text);

        if (q.type == QuestionType.MCQ) {
            lblQuestionType.setText("Multiple Choice Question");
            showMCQQuestion(q);
        } else {
            if (q.type == QuestionType.SHORT_ANSWER) {
                lblQuestionType.setText("Short Answer Question");
                writtenScrollPane.setPreferredSize(new Dimension(700, 155));
            } else {
                lblQuestionType.setText("Descriptive Question");
                writtenScrollPane.setPreferredSize(new Dimension(700, 240));
            }
            showWrittenQuestion(q);
        }

        updateProgress();
        updateNavigationButtons();

        answerCardPanel.revalidate();
        answerCardPanel.repaint();
    }
    

    private void showMCQQuestion(Question q) {
        answerCardLayout.show(answerCardPanel, "MCQ");

        radioA.setText("A. " + safe(q.optionA));
        radioB.setText("B. " + safe(q.optionB));
        radioC.setText("C. " + safe(q.optionC));
        radioD.setText("D. " + safe(q.optionD));

        optionGroup.clearSelection();

        if ("A".equals(q.studentAnswer)) radioA.setSelected(true);
        if ("B".equals(q.studentAnswer)) radioB.setSelected(true);
        if ("C".equals(q.studentAnswer)) radioC.setSelected(true);
        if ("D".equals(q.studentAnswer)) radioD.setSelected(true);
    }

    private void showWrittenQuestion(Question q) {
        answerCardLayout.show(answerCardPanel, "WRITTEN");
        txtWrittenAnswer.setText(q.studentAnswer == null ? "" : q.studentAnswer);
        txtWrittenAnswer.setCaretPosition(0);
    }

    private void goPrevious() {
        saveCurrentAnswer();

        if (currentIndex > 0) {
            showQuestion(currentIndex - 1);
        }
    }

    private void goNext() {
        saveCurrentAnswer();

        // Strong validation: student should answer before moving forward.
        if (isAnswerEmpty(questions.get(currentIndex))) {
            showEmptyAnswerWarning();
            return;
        }

        if (currentIndex < questions.size() - 1) {
            showQuestion(currentIndex + 1);
        }
    }

    private void updateNavigationButtons() {
        btnPrevious.setEnabled(currentIndex > 0);
        btnNext.setEnabled(currentIndex < questions.size() - 1);

        // Submit is visible throughout the quiz but is intentionally separated
        // and requires confirmation to avoid accidental final submission.
        btnSubmit.setEnabled(!questions.isEmpty());
    }

    private void updateProgress() {
        int number = currentIndex + 1;
        int total = questions.size();
        int percent = total == 0 ? 0 : (int) Math.round((number * 100.0) / total);

        lblProgressText.setText("Question " + number + " of " + total);
        lblProgressPercent.setText(percent + "%");
        progressBar.setValue(percent);
    }

    // =========================================================
    // Answer Handling / Validation
    // =========================================================
    private void saveCurrentAnswer() {
        if (questions.isEmpty()) {
            return;
        }

        Question q = questions.get(currentIndex);

        if (q.type == QuestionType.MCQ) {
            if (radioA.isSelected()) q.studentAnswer = "A";
            else if (radioB.isSelected()) q.studentAnswer = "B";
            else if (radioC.isSelected()) q.studentAnswer = "C";
            else if (radioD.isSelected()) q.studentAnswer = "D";
            else q.studentAnswer = "";
        } else {
            q.studentAnswer = txtWrittenAnswer.getText().trim();
        }
    }

// این بخش مکمل تغییر داده شد    
private boolean isAnswerEmpty(Question q) {

    String answer = q.studentAnswer;

    if (answer == null || answer.trim().isEmpty()) {
        return true;
    }

    answer = answer.trim();

    // Short Answer: At least 3 words
    if (q.type == QuestionType.SHORT_ANSWER) {
        String[] words = answer.split("\\s+");
        return words.length < 3;
    }

    // Descriptive: At least one paragraph
    if (q.type == QuestionType.DESCRIPTIVE) {
        return answer.isEmpty();
    }

    // MCQ: Must select an option
    return false;
}

    
    private void showEmptyAnswerWarning() {
        Question q = questions.get(currentIndex);

        String message = q.type == QuestionType.MCQ
                ? "Please select one answer before continuing."
                : "Please enter an answer before continuing.";

        JOptionPane.showMessageDialog(
                this,
                message,
                "Answer Required",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void submitQuiz() {
        saveCurrentAnswer();

        // Validate all questions before final submission.
        int firstEmpty = findFirstEmptyQuestion();
        if (firstEmpty != -1) {
            showQuestion(firstEmpty);

            JOptionPane.showMessageDialog(
                    this,
                    "Question " + (firstEmpty + 1) + " has not been answered.\n"
                            + "Please answer all questions before submitting the quiz.",
                    "Incomplete Quiz",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to submit the quiz?\n"
                        + "You will not be able to change your answers after final submission.",
                "Confirm Quiz Submission",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            // TODO DATABASE:
            // Save the quiz attempt and student answers using:
            // quizzes, questions, quiz_attempts, student_answers
            //
            // Example future method:
            // saveAnswersToDatabase();

            JOptionPane.showMessageDialog(
                    this,
                    "Quiz submitted successfully.",
                    "QGMS",
                    JOptionPane.INFORMATION_MESSAGE
            );

            disableQuizAfterSubmission();
        }
    }

    private int findFirstEmptyQuestion() {
        for (int i = 0; i < questions.size(); i++) {
            if (isAnswerEmpty(questions.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private void disableQuizAfterSubmission() {
        radioA.setEnabled(false);
        radioB.setEnabled(false);
        radioC.setEnabled(false);
        radioD.setEnabled(false);
        txtWrittenAnswer.setEditable(false);

        btnPrevious.setEnabled(false);
        btnNext.setEnabled(false);
        btnSubmit.setEnabled(false);
    }

    // =========================================================
    // Sample Data
    // =========================================================
    private void loadSampleQuestions() {
        questions.clear();

        questions.add(new Question(
                1,
                "Java Programming Midterm",
                QuestionType.MCQ,
                "Which keyword is used to inherit a class in Java?",
                2,
                "super",
                "extends",
                "import",
                "implement"
        ));

        questions.add(new Question(
                2,
                "Java Programming Midterm",
                QuestionType.MCQ,
                "Which method is the entry point of a standard Java application?",
                2,
                "start()",
                "run()",
                "main()",
                "init()"
        ));

        questions.add(new Question(
                3,
                "Java Programming Midterm",
                QuestionType.SHORT_ANSWER,
                "What is the difference between ArrayList and LinkedList in Java?",
                4,
                null,
                null,
                null,
                null
        ));

        questions.add(new Question(
                4,
                "Java Programming Midterm",
                QuestionType.DESCRIPTIVE,
                "Explain the concept of Object-Oriented Programming (OOP) in Java.",
                5,
                null,
                null,
                null,
                null
        ));
    }

    /*
     * FUTURE DATABASE METHOD
     *
     * private void loadQuestionsFromDatabase() {
     *     // Query quiz/question records from:
     *     // quizzes
     *     // questions
     *
     *     // Then create Question objects and add them to 'questions'.
     * }
     */

    private String safe(String value) {
        return value == null ? "" : value;
    }

    // =========================================================
    // Model used only for this GUI task
    // =========================================================
    private enum QuestionType {
        MCQ,
        SHORT_ANSWER,
        DESCRIPTIVE
    }

    private static class Question {
        int id;
        String quizTitle;
        QuestionType type;
        String text;
        int marks;

        String optionA;
        String optionB;
        String optionC;
        String optionD;

        String studentAnswer = "";

        Question(
                int id,
                String quizTitle,
                QuestionType type,
                String text,
                int marks,
                String optionA,
                String optionB,
                String optionC,
                String optionD
        ) {
            this.id = id;
            this.quizTitle = quizTitle;
            this.type = type;
            this.text = text;
            this.marks = marks;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.optionD = optionD;
        }
    }

    // =========================================================
    // Run directly for testing
    // =========================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            new StudentQuizForm().setVisible(true);
        });
    }
}

    
    
    

