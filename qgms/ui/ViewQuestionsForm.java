package qgms.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

//  QGMS - View Questions Form
 
public class ViewQuestionsForm extends JFrame {

    private static final Color PRIMARY = new Color(76, 61, 201);
    private static final Color PRIMARY_DARK = new Color(44, 48, 112);
    private static final Color SIDEBAR_BUTTON = new Color(35, 111, 191);
    private static final Color SIDEBAR_ACTIVE = new Color(39, 49, 100);
    private static final Color PAGE_BG = new Color(245, 247, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT = new Color(40, 44, 52);
    private static final Color MUTED = new Color(118, 124, 136);
    private static final Color BORDER = new Color(222, 226, 234);
    private static final Color DANGER = new Color(211, 69, 73);

    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MEDIUM = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 27);

    private JTextField searchField;
    private JComboBox<String> typeComboBox;
    private JTable questionsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JLabel teacherNameLabel;
    private CircularProfilePanel profileAvatar;
    private JPopupMenu profileMenu;
    private JButton profileMenuButton;
    private JFrame dashboardWindow;
    private boolean updatingTable = false;
    private boolean confirmBeforeDelete = true;
    private String teacherDisplayName = "Hamid Momand";

    // This form currently uses sample records, not a MySQL connection.
    // Keep edits between runs without changing the existing screen layout.
    private final File localQuestionsFile = new File(
            new File(System.getProperty("user.home"), "QGMS"), "view-questions.properties");

    private static final String SEARCH_HINT = "Search question text...";

    public ViewQuestionsForm() {
        setTitle("QGMS - View Questions");
        setSize(1000, 650);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        loadSavedSettings();
        initializeUI();
        loadStoredQuestionsOrSample();
    }

    private void initializeUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);
        root.setFocusable(true);
        setContentPane(root);

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);

        installPlaceholderRestoreOnClicks(root);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBackground(PRIMARY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 14, 20, 14));

        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logoMark = new JLabel();
        ImageIcon logoIcon = loadScaledIcon("/qgms/assets/qgms-logo.png", 58, 58);

        if (logoIcon != null) {
            logoMark.setIcon(logoIcon);
        } else {
            logoMark.setText("Q");
            logoMark.setFont(new Font("Segoe UI", Font.BOLD, 36));
            logoMark.setForeground(Color.WHITE);
        }

        logoMark.setHorizontalAlignment(SwingConstants.CENTER);
        logoMark.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("QGMS");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appSub = new JLabel("Quiz & Grade System");
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        appSub.setForeground(new Color(225, 225, 245));
        appSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoPanel.add(logoMark);
        logoPanel.add(Box.createVerticalStrut(5));
        logoPanel.add(appName);
        logoPanel.add(Box.createVerticalStrut(3));
        logoPanel.add(appSub);

        sidebar.add(logoPanel);
        sidebar.add(Box.createVerticalStrut(44));

        sidebar.add(createSidebarButton("Dashboard", false, NavIconType.DASHBOARD));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createSidebarButton("Add Question", false, NavIconType.ADD));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createSidebarButton("View Questions", true, NavIconType.VIEW));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createSidebarButton("Grade Answers", false, NavIconType.GRADE));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createSidebarButton("View Results", false, NavIconType.RESULT));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createSidebarButton("Settings", false, NavIconType.SETTINGS));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Teacher Panel");
        footer.setForeground(new Color(225, 225, 245));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(footer);

        return sidebar;
    }

    private JButton createSidebarButton(String text, boolean active, NavIconType iconType) {
        RoundedButton button = new RoundedButton(text, 12);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(160, 42));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(0, 14, 0, 12));
        button.setFont(FONT_MEDIUM);
        button.setForeground(Color.WHITE);
        button.setBackground(active ? SIDEBAR_ACTIVE : SIDEBAR_BUTTON);
        button.setFocusPainted(false);
        button.setIcon(new NavIcon(iconType, 18, Color.WHITE));
        button.setIconTextGap(10);

        if ("Dashboard".equals(text)) {
            button.addActionListener(e -> goToDashboard());
        } else if ("Settings".equals(text)) {
            button.addActionListener(e -> showSettingsDialog());
        } else if (!active) {
            button.addActionListener(e -> JOptionPane.showMessageDialog(
                    this,
                    text + " navigation will be connected later.",
                    "Navigation",
                    JOptionPane.INFORMATION_MESSAGE
            ));
        }

        return button;
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(PAGE_BG);
        main.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.add(createBreadcrumbRow());
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(createToolbar());

        content.add(topSection, BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);
        content.add(createBottomActions(), BorderLayout.SOUTH);

        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("View Questions");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage and review saved quiz questions");
        subtitle.setFont(FONT_REGULAR);
        subtitle.setForeground(new Color(230, 228, 250));

        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);

        RoundedPanel teacherCard = new RoundedPanel(16);
        teacherCard.setBackground(Color.WHITE);
        teacherCard.setLayout(new BorderLayout(12, 0));
        teacherCard.setBorder(new EmptyBorder(8, 12, 8, 14));
        teacherCard.setPreferredSize(new Dimension(225, 54));

        profileAvatar = new CircularProfilePanel(38);

        Image defaultProfile = loadImage("/qgms/assets/teacher-profile.png");
        if (defaultProfile != null) {
            profileAvatar.setProfileImage(defaultProfile);
        }

        JPanel teacherText = new JPanel();
        teacherText.setOpaque(false);
        teacherText.setLayout(new BoxLayout(teacherText, BoxLayout.Y_AXIS));

        teacherNameLabel = new JLabel(teacherDisplayName);
        teacherNameLabel.setForeground(TEXT);
        teacherNameLabel.setFont(FONT_MEDIUM);

        JLabel teacherRole = new JLabel("Teacher");
        teacherRole.setForeground(MUTED);
        teacherRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        teacherText.add(Box.createVerticalGlue());
        teacherText.add(teacherNameLabel);
        teacherText.add(Box.createVerticalStrut(2));
        teacherText.add(teacherRole);
        teacherText.add(Box.createVerticalGlue());

        teacherCard.add(profileAvatar, BorderLayout.WEST);
        teacherCard.add(teacherText, BorderLayout.CENTER);

        // Small toggle on the RIGHT of the existing teacher card.
        profileMenuButton = new JButton("^");
        profileMenuButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        profileMenuButton.setForeground(PRIMARY_DARK);
        profileMenuButton.setBackground(Color.WHITE);
        profileMenuButton.setBorder(new EmptyBorder(0, 2, 0, 0));
        profileMenuButton.setPreferredSize(new Dimension(18, 30));
        profileMenuButton.setFocusable(false);
        profileMenuButton.setContentAreaFilled(false);
        profileMenuButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profileMenu = buildProfileMenu();
        profileMenuButton.addActionListener(e -> {
            if (profileMenu.isVisible()) {
                profileMenu.setVisible(false);
            } else {
                profileMenu.show(profileMenuButton, -160,
                        profileMenuButton.getHeight() + 8);
            }
        });
        teacherCard.add(profileMenuButton, BorderLayout.EAST);

        header.add(titles, BorderLayout.WEST);
        header.add(teacherCard, BorderLayout.EAST);
        return header;
    }

    public void setTeacherProfile(String teacherName, Image uploadedImage) {
        if (teacherName != null && !teacherName.trim().isEmpty()) {
            teacherDisplayName = teacherName.trim();
            teacherNameLabel.setText(teacherDisplayName);
        }

        if (uploadedImage != null) {
            profileAvatar.setProfileImage(uploadedImage);
        }
    }

    private JPanel createBreadcrumbRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JPanel breadcrumbs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        breadcrumbs.setOpaque(false);
        JLabel dashboardLink = new JLabel("Dashboard");
        dashboardLink.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dashboardLink.setForeground(MUTED);
        dashboardLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dashboardLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                goToDashboard();
            }
        });
        JLabel currentPage = new JLabel(" > View Questions");
        currentPage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        currentPage.setForeground(MUTED);
        breadcrumbs.add(dashboardLink);
        breadcrumbs.add(currentPage);
        row.add(breadcrumbs, BorderLayout.WEST);
        return row;
    }

    private JPanel createToolbar() {
        RoundedPanel toolbar = new RoundedPanel(16);
        toolbar.setBackground(CARD_BG);
        toolbar.setLayout(new GridBagLayout());
        toolbar.setBorder(new EmptyBorder(12, 12, 12, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        RoundedButton backButton = new RoundedButton("Back", 10);
        styleLightButton(backButton);
        backButton.setPreferredSize(new Dimension(90, 38));
        backButton.setIcon(new ArrowBackIcon(16, PRIMARY_DARK));
        backButton.setIconTextGap(7);
        backButton.addActionListener(e -> goToDashboard());

        gbc.gridx = 0;
        gbc.weightx = 0;
        toolbar.add(backButton, gbc);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setBackground(Color.WHITE);
        searchBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(0, 11, 0, 8)
        ));

        JLabel searchIcon = new JLabel(new SearchIcon(16, MUTED));
        searchIcon.setBorder(new EmptyBorder(0, 2, 0, 0));

        searchField = new JTextField(SEARCH_HINT);
        searchField.setFont(FONT_REGULAR);
        searchField.setForeground(MUTED);
        searchField.setBackground(Color.WHITE);
        searchField.setBorder(new EmptyBorder(9, 0, 9, 8));
        searchField.addActionListener(e -> applyFilters());

        installSearchHintBehavior();

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 1;
        toolbar.add(searchBox, gbc);

        typeComboBox = new JComboBox<>(new String[]{
            "All", "MCQ", "Short Answer", "Descriptive"
        });
        typeComboBox.setFont(FONT_REGULAR);
        typeComboBox.setBackground(Color.WHITE);
        typeComboBox.setPreferredSize(new Dimension(155, 38));
        typeComboBox.setFocusable(false);
        typeComboBox.addActionListener(e -> applyFilters());

        gbc.gridx = 2;
        gbc.weightx = 0;
        toolbar.add(typeComboBox, gbc);

        RoundedButton searchButton = new RoundedButton("Search", 10);
        stylePrimaryButton(searchButton);
        searchButton.setPreferredSize(new Dimension(92, 38));
        searchButton.addActionListener(e -> applyFilters());

        gbc.gridx = 3;
        toolbar.add(searchButton, gbc);

        RoundedButton refreshButton = new RoundedButton("Refresh", 10);
        styleLightButton(refreshButton);
        refreshButton.setPreferredSize(new Dimension(105, 38));
        refreshButton.setIcon(new RefreshIcon(15, PRIMARY_DARK));
        refreshButton.setIconTextGap(6);
        refreshButton.addActionListener(e -> refreshTable());

        gbc.gridx = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        toolbar.add(refreshButton, gbc);

        return toolbar;
    }

    private void installSearchHintBehavior() {
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                clearSearchHintIfNeeded();
            }

            @Override
            public void focusLost(FocusEvent e) {
                restoreSearchHintIfEmpty();
            }
        });

        searchField.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                clearSearchHintIfNeeded();
            }
        });
    }

    private void clearSearchHintIfNeeded() {
        if (SEARCH_HINT.equals(searchField.getText())) {
            searchField.setText("");
            searchField.setForeground(TEXT);
        }
    }

    private void restoreSearchHintIfEmpty() {
        if (searchField != null && searchField.getText().trim().isEmpty()) {
            searchField.setText(SEARCH_HINT);
            searchField.setForeground(MUTED);
        }
    }

    private void installPlaceholderRestoreOnClicks(Component component) {
        if (component != searchField) {
            component.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    restoreSearchHintIfEmpty();
                }
            });
        }

        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                installPlaceholderRestoreOnClicks(child);
            }
        }
    }

    private JPanel createTableCard() {
        RoundedPanel card = new RoundedPanel(16);
        card.setBackground(CARD_BG);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        String[] columns = {
            "Question NO",
            "Quiz Title",
            "Question Type",
            "Question Text",
            "Marks",
            "Correct Answer"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Double-click Marks to edit; all other fields use the Edit dialog.
                return column == 4;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 4) {
                    return Integer.class;
                }
                return String.class;
            }
        };

        questionsTable = new JTable(tableModel);
        questionsTable.setFont(FONT_REGULAR);
        questionsTable.setForeground(TEXT);
        questionsTable.setBackground(Color.WHITE);
        questionsTable.setRowHeight(42);
        questionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        questionsTable.setShowVerticalLines(false);
        questionsTable.setShowHorizontalLines(true);
        questionsTable.setGridColor(new Color(236, 238, 243));
        questionsTable.setIntercellSpacing(new Dimension(0, 1));
        questionsTable.setSelectionBackground(new Color(232, 230, 252));
        questionsTable.setSelectionForeground(TEXT);
        questionsTable.setFillsViewportHeight(true);
        questionsTable.setAutoCreateRowSorter(false);
        questionsTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        JTableHeader header = questionsTable.getTableHeader();
        header.setFont(FONT_MEDIUM);
        header.setForeground(new Color(62, 66, 76));
        header.setBackground(new Color(235, 237, 242));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);

        sorter = new TableRowSorter<>(tableModel);
        questionsTable.setRowSorter(sorter);

        questionsTable.setDefaultRenderer(Object.class, new AlternatingRowRenderer());
        questionsTable.getColumnModel().getColumn(2).setCellRenderer(new QuestionTypeRenderer());
        questionsTable.getColumnModel().getColumn(4).setCellEditor(new MarksCellEditor());
        tableModel.addTableModelListener(e -> {
            if (!updatingTable && e.getType() == javax.swing.event.TableModelEvent.UPDATE
                    && e.getColumn() == 4) {
                saveQuestions();
            }
        });

        questionsTable.getColumnModel().getColumn(0).setPreferredWidth(98);
        questionsTable.getColumnModel().getColumn(0).setMinWidth(90);
        questionsTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        questionsTable.getColumnModel().getColumn(2).setPreferredWidth(115);
        questionsTable.getColumnModel().getColumn(3).setPreferredWidth(270);
        questionsTable.getColumnModel().getColumn(4).setPreferredWidth(65);
        questionsTable.getColumnModel().getColumn(5).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(questionsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tableHeading = new JPanel(new BorderLayout());
        tableHeading.setOpaque(false);
        tableHeading.setBorder(new EmptyBorder(0, 2, 10, 2));

        JLabel heading = new JLabel("Saved Questions");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        heading.setForeground(TEXT);

        JLabel helper = new JLabel("Select a row to edit or delete");
        helper.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        helper.setForeground(MUTED);

        tableHeading.add(heading, BorderLayout.WEST);
        tableHeading.add(helper, BorderLayout.EAST);

        card.add(tableHeading, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JPanel createBottomActions() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JLabel note = new JLabel("Sample data is displayed for GUI testing only.");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(MUTED);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        RoundedButton editButton = new RoundedButton("Edit", 10);
        stylePrimaryButton(editButton);
        editButton.setPreferredSize(new Dimension(92, 38));
        editButton.addActionListener(e -> editSelectedQuestion());

        RoundedButton deleteButton = new RoundedButton("Delete", 10);
        deleteButton.setBackground(DANGER);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(FONT_MEDIUM);
        deleteButton.setPreferredSize(new Dimension(92, 38));
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> deleteSelectedQuestion());

        actions.add(editButton);
        actions.add(deleteButton);

        wrapper.add(note, BorderLayout.WEST);
        wrapper.add(actions, BorderLayout.EAST);
        return wrapper;
    }

    private void loadSampleData() {
        tableModel.setRowCount(0);

        Object[][] sampleData = {
            {1, "Java Basics Quiz", "MCQ", "What is Java?", 10, "Programming Language"},
            {2, "Java Basics Quiz", "MCQ", "What is JVM?", 10, "Java Virtual Machine"},
            {3, "Data Structure Quiz", "Descriptive", "Explain the purpose of an ArrayList.", 10, "Sample answer"},
            {4, "Java Basics Quiz", "Short Answer", "What is file handling in Java?", 10, "Reading and writing files"},
            {5, "Database Quiz", "Short Answer", "What is a database?", 10, "Collection of related data"},
            {6, "Networking Quiz", "Short Answer", "What is TCP?", 10, "Transmission Control Protocol"},
            {7, "Web Quiz", "MCQ", "What is CSS?", 10, "Cascading Style Sheets"}
        };

        for (Object[] row : sampleData) {
            tableModel.addRow(row);
        }
    }

    private void applyFilters() {
        String query = searchField.getText().trim();

        if (SEARCH_HINT.equals(query)) {
            query = "";
        }

        String selectedType = (String) typeComboBox.getSelectedItem();
        List<RowFilter<DefaultTableModel, Object>> filters = new ArrayList<>();

        if (!query.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(query), 3));
        }

        if (selectedType != null && !"All".equals(selectedType)) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedType) + "$", 2));
        }

        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void refreshTable() {
        searchField.setText(SEARCH_HINT);
        searchField.setForeground(MUTED);
        typeComboBox.setSelectedItem("All");
        sorter.setRowFilter(null);
        // Preserve edited questions and marks. Refresh clears filters only.
        questionsTable.clearSelection();
    }

    private void editSelectedQuestion() {
        if (questionsTable.isEditing()
                && !questionsTable.getCellEditor().stopCellEditing()) {
            return;
        }

        int selectedViewRow = questionsTable.getSelectedRow();
        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a question first, then click Edit.",
                    "No Question Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = questionsTable.convertRowIndexToModel(selectedViewRow);
        String questionNo = tableModel.getValueAt(modelRow, 0).toString();

        JComboBox<String> quizField = new JComboBox<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String title = String.valueOf(tableModel.getValueAt(i, 1));
            boolean exists = false;
            for (int k = 0; k < quizField.getItemCount(); k++) {
                if (title.equals(quizField.getItemAt(k))) {
                    exists = true;
                    break;
                }
            }
            if (!exists) quizField.addItem(title);
        }
        quizField.setEditable(true);
        quizField.setSelectedItem(tableModel.getValueAt(modelRow, 1));
        quizField.setFont(FONT_REGULAR);

        JComboBox<String> questionTypeField = new JComboBox<>(
                new String[]{"MCQ", "Short Answer", "Descriptive"});
        questionTypeField.setSelectedItem(tableModel.getValueAt(modelRow, 2));
        questionTypeField.setFont(FONT_REGULAR);

        JTextArea questionField = createEditTextArea(
                String.valueOf(tableModel.getValueAt(modelRow, 3)));
        JTextArea answerField = createEditTextArea(
                String.valueOf(tableModel.getValueAt(modelRow, 5)));
        int currentMarks = ((Number) tableModel.getValueAt(modelRow, 4)).intValue();
        JSpinner marksField = new JSpinner(new SpinnerNumberModel(
                Math.max(1, currentMarks), 1, 1000, 1));
        marksField.setFont(FONT_REGULAR);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(12, 12, 8, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 6, 7, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0;
        addEditField(form, c, "Question NO", new JLabel(questionNo));
        addEditField(form, c, "Quiz Title", quizField);
        addEditField(form, c, "Question Type", questionTypeField);
        addEditField(form, c, "Question Text", new JScrollPane(questionField));
        addEditField(form, c, "Marks", marksField);
        addEditField(form, c, "Correct Answer", new JScrollPane(answerField));

        while (true) {
            int selected = JOptionPane.showConfirmDialog(this, form,
                    "Edit Question " + questionNo,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (selected != JOptionPane.OK_OPTION) return;

            String quizTitle = String.valueOf(quizField.getEditor().getItem()).trim();
            String questionText = questionField.getText().trim();
            String correctAnswer = answerField.getText().trim();
            int marks;
            try {
                marksField.commitEdit();
                marks = ((Number) marksField.getValue()).intValue();
            } catch (java.text.ParseException | ClassCastException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid number of marks.",
                        "Invalid Marks", JOptionPane.WARNING_MESSAGE);
                continue;
            }

            if (quizTitle.isEmpty() || questionText.isEmpty()
                    || correctAnswer.isEmpty() || marks < 1 || marks > 1000) {
                JOptionPane.showMessageDialog(this,
                        "Fill in Quiz Title, Question Text, Correct Answer, "
                                + "and Marks (1-1000).",
                        "Missing or Invalid Details", JOptionPane.WARNING_MESSAGE);
                continue;
            }

            updatingTable = true;
            try {
                tableModel.setValueAt(quizTitle, modelRow, 1);
                tableModel.setValueAt(questionTypeField.getSelectedItem(), modelRow, 2);
                tableModel.setValueAt(questionText, modelRow, 3);
                tableModel.setValueAt(marks, modelRow, 4);
                tableModel.setValueAt(correctAnswer, modelRow, 5);
            } finally {
                updatingTable = false;
            }
            saveQuestions();
            break;
        }
    }

    private JTextArea createEditTextArea(String value) {
        JTextArea area = new JTextArea(value, 3, 30);
        area.setFont(FONT_REGULAR);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(5, 6, 5, 6));
        return area;
    }

    private void addEditField(JPanel form, GridBagConstraints c,
                              String label, JComponent field) {
        c.gridx = 0;
        c.weightx = 0;
        JLabel textLabel = new JLabel(label);
        textLabel.setFont(FONT_MEDIUM);
        textLabel.setForeground(TEXT);
        form.add(textLabel, c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(field, c);
        c.gridy++;
    }

    private void deleteSelectedQuestion() {
        if (questionsTable.isEditing()
                && !questionsTable.getCellEditor().stopCellEditing()) return;

        int selectedViewRow = questionsTable.getSelectedRow();
        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a question to delete.",
                    "No Question Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = questionsTable.convertRowIndexToModel(selectedViewRow);
        Object questionNo = tableModel.getValueAt(modelRow, 0);
        if (confirmBeforeDelete) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete Question NO " + questionNo + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
        }
        updatingTable = true;
        try {
            tableModel.removeRow(modelRow);
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(i + 1, i, 0);
            }
        } finally {
            updatingTable = false;
        }
        saveQuestions();
        JOptionPane.showMessageDialog(this, "Question removed from the table.",
                "Deleted", JOptionPane.INFORMATION_MESSAGE);
    }

    // Editable marks in the existing table. Invalid values never reach the model.
    private static class MarksCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JSpinner spinner = new JSpinner(
                new SpinnerNumberModel(10, 1, 1000, 1));

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            int current = value instanceof Number ? ((Number) value).intValue() : 10;
            spinner.setValue(Math.max(1, Math.min(current, 1000)));
            return spinner;
        }

        @Override
        public Object getCellEditorValue() {
            return ((Number) spinner.getValue()).intValue();
        }

        @Override
        public boolean stopCellEditing() {
            try {
                spinner.commitEdit();
                return super.stopCellEditing();
            } catch (java.text.ParseException ex) {
                return false;
            }
        }
    }

    private JPopupMenu buildProfileMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createLineBorder(BORDER));
        JMenuItem profile = new JMenuItem("My Profile");
        JMenuItem settings = new JMenuItem("Settings");
        JMenuItem help = new JMenuItem("Help");
        JMenuItem about = new JMenuItem("About QGMS");
        JMenuItem logout = new JMenuItem("Log Out");
        JMenuItem[] all = {profile, settings, help, about, logout};
        for (JMenuItem item : all) item.setFont(FONT_REGULAR);
        profile.addActionListener(e -> showProfileDialog());
        settings.addActionListener(e -> showSettingsDialog());
        help.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Select a row and click Edit to update the question.\n"
                + "You can also double-click a Marks cell to update the mark.\n"
                + "Use Search or the question-type filter to find questions.",
                "Help", JOptionPane.INFORMATION_MESSAGE));
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "QGMS - Quiz & Grade System\nTeacher Question Manager",
                "About QGMS", JOptionPane.INFORMATION_MESSAGE));
        logout.addActionListener(e -> logOut());
        menu.add(profile);
        menu.add(settings);
        menu.add(help);
        menu.add(about);
        menu.addSeparator();
        menu.add(logout);
        return menu;
    }

    private void showProfileDialog() {
        JOptionPane.showMessageDialog(this,
                "Teacher: " + teacherNameLabel.getText() + "\nRole: Teacher\n\n"
                + "Use Settings to change the display name.",
                "My Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showSettingsDialog() {
        JTextField nameField = new JTextField(teacherNameLabel.getText(), 22);
        nameField.setFont(FONT_REGULAR);
        JCheckBox deleteCheck = new JCheckBox(
                "Ask for confirmation before deleting a question", confirmBeforeDelete);
        deleteCheck.setFont(FONT_REGULAR);
        JPanel settings = new JPanel(new GridLayout(0, 1, 0, 10));
        settings.add(new JLabel("Teacher display name:"));
        settings.add(nameField);
        settings.add(deleteCheck);
        int choice = JOptionPane.showConfirmDialog(this, settings,
                "Settings", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.OK_OPTION) {
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Teacher name cannot be empty.",
                        "Invalid Name", JOptionPane.WARNING_MESSAGE);
                return;
            }
            setTeacherProfile(nameField.getText().trim(), null);
            confirmBeforeDelete = deleteCheck.isSelected();
            saveQuestions();
        }
    }

    private void logOut() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Do you want to leave the Teacher Panel?", "Log Out",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        // Only navigation can be handled here: the actual authentication
        // session must be ended by the application's login/session manager.
        if (navigateToExistingWindow("login")) return;
        if (openWindowByClassNames("qgms.ui.LoginForm", "qgms.ui.LoginFrame",
                "qgms.ui.Login", "qgms.LoginForm")) return;
        dispose();
    }

    /** Optional hook for the existing Dashboard to give this form a return target. */
    public void setDashboardWindow(JFrame dashboardWindow) {
        this.dashboardWindow = dashboardWindow;
    }

    private void goToDashboard() {
        if (dashboardWindow != null) {
            dashboardWindow.setVisible(true);
            dashboardWindow.toFront();
            dispose();
            return;
        }
        if (navigateToExistingWindow("dashboard")) return;
        if (openWindowByClassNames("qgms.ui.DashboardForm",
                "qgms.ui.TeacherDashboard", "qgms.ui.TeacherDashboardForm",
                "qgms.ui.Dashboard", "qgms.ui.DashboardFrame",
                "qgms.ui.TeacherDashboardFrame", "qgms.ui.MainDashboard")) return;
        JOptionPane.showMessageDialog(this,
                "The Dashboard window is not currently available.\n"
                + "Open View Questions from the Dashboard, or call\n"
                + "setDashboardWindow(yourDashboardFrame) when opening this form.",
                "Dashboard Not Connected", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean navigateToExistingWindow(String titleKeyword) {
        for (Window w : Window.getWindows()) {
            if (w instanceof JFrame && w != this && w.isDisplayable()) {
                JFrame frame = (JFrame) w;
                if (frame.getTitle() != null && frame.getTitle().toLowerCase()
                        .contains(titleKeyword)) {
                    frame.setVisible(true);
                    frame.toFront();
                    dispose();
                    return true;
                }
            }
        }
        return false;
    }

    private boolean openWindowByClassNames(String... classNames) {
        for (String className : classNames) {
            try {
                Class<?> target = Class.forName(className);
                if (!JFrame.class.isAssignableFrom(target)
                        || target == ViewQuestionsForm.class) continue;
                java.lang.reflect.Constructor<?> ctor = target.getDeclaredConstructor();
                ctor.setAccessible(true);
                JFrame destination = (JFrame) ctor.newInstance();
                destination.setVisible(true);
                destination.toFront();
                dispose();
                return true;
            } catch (ReflectiveOperationException | SecurityException ex) {
                // That class is not part of this user's project, try next name.
            }
        }
        return false;
    }

    private void loadSavedSettings() {
        Properties p = readQuestionsFile();
        teacherDisplayName = p.getProperty("teacher.name", "Hamid Momand");
        confirmBeforeDelete = Boolean.parseBoolean(
                p.getProperty("confirm.before.delete", "true"));
    }

    private Properties readQuestionsFile() {
        Properties p = new Properties();
        if (!localQuestionsFile.isFile()) return p;
        try (InputStream in = new FileInputStream(localQuestionsFile)) {
            p.load(in);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not read local question data:\n" + ex.getMessage(),
                    "Data Read Error", JOptionPane.WARNING_MESSAGE);
        }
        return p;
    }

    private void loadStoredQuestionsOrSample() {
        Properties p = readQuestionsFile();
        if (!p.containsKey("question.count")) {
            loadSampleData();
            return;
        }
        updatingTable = true;
        try {
            tableModel.setRowCount(0);
            int count = Integer.parseInt(p.getProperty("question.count", "0"));
            if (count < 0 || count > 100000) throw new NumberFormatException();
            for (int i = 0; i < count; i++) {
                String key = "row." + i + ".";
                int marks = Integer.parseInt(p.getProperty(key + "marks", "10"));
                tableModel.addRow(new Object[]{i + 1,
                    p.getProperty(key + "quiz", ""),
                    p.getProperty(key + "type", "Short Answer"),
                    p.getProperty(key + "text", ""),
                    Math.max(1, Math.min(1000, marks)),
                    p.getProperty(key + "answer", "")});
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Saved question data is invalid. Sample questions were loaded.",
                    "Data Error", JOptionPane.WARNING_MESSAGE);
            loadSampleData();
        } finally {
            updatingTable = false;
        }
    }

    private void saveQuestions() {
        Properties p = new Properties();
        p.setProperty("teacher.name", teacherNameLabel.getText());
        p.setProperty("confirm.before.delete", String.valueOf(confirmBeforeDelete));
        p.setProperty("question.count", String.valueOf(tableModel.getRowCount()));
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String key = "row." + i + ".";
            p.setProperty(key + "quiz", String.valueOf(tableModel.getValueAt(i, 1)));
            p.setProperty(key + "type", String.valueOf(tableModel.getValueAt(i, 2)));
            p.setProperty(key + "text", String.valueOf(tableModel.getValueAt(i, 3)));
            p.setProperty(key + "marks", String.valueOf(tableModel.getValueAt(i, 4)));
            p.setProperty(key + "answer", String.valueOf(tableModel.getValueAt(i, 5)));
        }
        File dir = localQuestionsFile.getParentFile();
        File tmp = new File(dir, "view-questions.properties.tmp");
        try {
            Files.createDirectories(dir.toPath());
            try (OutputStream out = new FileOutputStream(tmp)) {
                p.store(out, "QGMS ViewQuestionsForm - local GUI question data");
            }
            try {
                Files.move(tmp.toPath(), localQuestionsFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(tmp.toPath(), localQuestionsFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Changes could not be saved to local storage:\n" + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Image loadImage(String resourcePath) {
        URL url = getClass().getResource(resourcePath);
        if (url == null) {
            return null;
        }
        return new ImageIcon(url).getImage();
    }

    private ImageIcon loadScaledIcon(String resourcePath, int width, int height) {
        Image image = loadImage(resourcePath);
        if (image == null) {
            return null;
        }

        Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private void stylePrimaryButton(JButton button) {
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(FONT_MEDIUM);
        button.setFocusPainted(false);
    }

    private void styleLightButton(JButton button) {
        button.setBackground(Color.WHITE);
        button.setForeground(PRIMARY_DARK);
        button.setFont(FONT_MEDIUM);
        button.setFocusPainted(false);
    }

    private static class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {

            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            setFont(FONT_REGULAR);
            setBorder(new EmptyBorder(0, 8, 0, 8));

            if (isSelected) {
                c.setBackground(new Color(232, 230, 252));
                c.setForeground(TEXT);
            } else {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 252));
                c.setForeground(TEXT);
            }

            if (column == 0 || column == 4) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            return c;
        }
    }

    private static class QuestionTypeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {

            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));
            label.setBorder(new EmptyBorder(0, 6, 0, 6));
            label.setOpaque(true);

            if (isSelected) {
                label.setBackground(new Color(232, 230, 252));
                label.setForeground(TEXT);
                return label;
            }

            String type = value == null ? "" : value.toString();

            switch (type) {
                case "MCQ":
                    label.setBackground(new Color(238, 235, 252));
                    label.setForeground(PRIMARY_DARK);
                    break;
                case "Short Answer":
                    label.setBackground(new Color(255, 241, 222));
                    label.setForeground(new Color(167, 96, 24));
                    break;
                case "Descriptive":
                    label.setBackground(new Color(227, 243, 250));
                    label.setForeground(new Color(38, 113, 142));
                    break;
                default:
                    label.setBackground(Color.WHITE);
                    label.setForeground(TEXT);
            }

            return label;
        }
    }

    private static class CircularProfilePanel extends JPanel {
        private Image profileImage;

        CircularProfilePanel(int size) {
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setOpaque(false);
        }

        void setProfileImage(Image image) {
            this.profileImage = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight());
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            Shape circle = new java.awt.geom.Ellipse2D.Double(x, y, size, size);

            if (profileImage != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(circle);
                g2.drawImage(profileImage, x, y, size, size, this);
                g2.setClip(oldClip);

                g2.setColor(new Color(220, 223, 235));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(circle);
            } else {
                g2.setColor(new Color(234, 235, 249));
                g2.fill(circle);

                g2.setColor(PRIMARY_DARK);

                int head = Math.max(8, size / 4);
                int headX = x + (size - head) / 2;
                int headY = y + size / 5;
                g2.fillOval(headX, headY, head, head);

                int bodyW = size / 2;
                int bodyH = size / 3;
                int bodyX = x + (size - bodyW) / 2;
                int bodyY = y + size / 2;
                g2.fillRoundRect(bodyX, bodyY, bodyW, bodyH, bodyW / 2, bodyW / 2);
            }

            g2.dispose();
        }
    }

    private enum NavIconType {
        DASHBOARD, ADD, VIEW, GRADE, RESULT, SETTINGS
    }

    private static class NavIcon implements Icon {
        private final NavIconType type;
        private final int size;
        private final Color color;

        NavIcon(NavIconType type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (type) {
                case DASHBOARD:
                    int cell = (size - 4) / 2;
                    g2.drawRoundRect(x + 1, y + 1, cell, cell, 2, 2);
                    g2.drawRoundRect(x + size - cell - 1, y + 1, cell, cell, 2, 2);
                    g2.drawRoundRect(x + 1, y + size - cell - 1, cell, cell, 2, 2);
                    g2.drawRoundRect(x + size - cell - 1, y + size - cell - 1, cell, cell, 2, 2);
                    break;
                case ADD:
                    g2.drawOval(x + 1, y + 1, size - 2, size - 2);
                    g2.drawLine(x + size / 2, y + 5, x + size / 2, y + size - 5);
                    g2.drawLine(x + 5, y + size / 2, x + size - 5, y + size / 2);
                    break;
                case VIEW:
                    g2.drawRoundRect(x + 3, y + 2, size - 6, size - 4, 2, 2);
                    g2.drawLine(x + 6, y + 6, x + size - 5, y + 6);
                    g2.drawLine(x + 6, y + 10, x + size - 5, y + 10);
                    g2.drawLine(x + 6, y + 14, x + size - 8, y + 14);
                    break;
                case GRADE:
                    g2.drawRoundRect(x + 2, y + 2, size - 5, size - 5, 2, 2);
                    g2.drawLine(x + 5, y + size / 2, x + 8, y + size - 6);
                    g2.drawLine(x + 8, y + size - 6, x + size - 4, y + 5);
                    break;
                case RESULT:
                    g2.drawLine(x + 3, y + size - 3, x + 3, y + size - 8);
                    g2.drawLine(x + 7, y + size - 3, x + 7, y + size - 12);
                    g2.drawLine(x + 11, y + size - 3, x + 11, y + size - 16);
                    g2.drawLine(x + 15, y + size - 3, x + 15, y + size - 10);
                    break;
                case SETTINGS:
                    // Draw a small gear in the same white-line icon style.
                    int cx = x + size / 2;
                    int cy = y + size / 2;
                    g2.drawOval(cx - 5, cy - 5, 10, 10);
                    g2.drawOval(cx - 2, cy - 2, 4, 4);
                    for (int k = 0; k < 8; k++) {
                        double angle = Math.PI * k / 4.0;
                        g2.drawLine(cx + (int) (6 * Math.cos(angle)),
                                cy + (int) (6 * Math.sin(angle)),
                                cx + (int) (8 * Math.cos(angle)),
                                cy + (int) (8 * Math.sin(angle)));
                    }
                    break;
            }

            g2.dispose();
        }
    }

    private static class SearchIcon implements Icon {
        private final int size;
        private final Color color;

        SearchIcon(int size, Color color) {
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(x + 1, y + 1, size - 6, size - 6);
            g2.drawLine(x + size - 6, y + size - 6, x + size - 1, y + size - 1);
            g2.dispose();
        }
    }

    private static class RefreshIcon implements Icon {
        private final int size;
        private final Color color;

        RefreshIcon(int size, Color color) {
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.7f));
            g2.drawArc(x + 2, y + 2, size - 5, size - 5, 35, 270);
            g2.drawLine(x + size - 4, y + 2, x + size - 1, y + 5);
            g2.drawLine(x + size - 4, y + 2, x + size - 7, y + 3);
            g2.dispose();
        }
    }

    private static class ArrowBackIcon implements Icon {
        private final int size;
        private final Color color;

        ArrowBackIcon(int size, Color color) {
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 3, y + size / 2, x + size - 2, y + size / 2);
            g2.drawLine(x + 3, y + size / 2, x + 8, y + 3);
            g2.drawLine(x + 3, y + size / 2, x + 8, y + size - 3);
            g2.dispose();
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;

        RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final int radius;

        RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = getBackground();

            if (getModel().isPressed()) {
                bg = bg.darker();
            } else if (getModel().isRollover()) {
                bg = brighten(bg, 8);
            }

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();

            super.paintComponent(g);
        }

        private static Color brighten(Color color, int amount) {
            int r = Math.min(255, color.getRed() + amount);
            int g = Math.min(255, color.getGreen() + amount);
            int b = Math.min(255, color.getBlue() + amount);
            return new Color(r, g, b);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new ViewQuestionsForm().setVisible(true));
    }
}
