package qgms.ui;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

public class QGMS {

 // QGMS - Result / Grade Report Screen
    
    
     private static final Color PRIMARY = new Color(69, 62, 196);
    private static final Color PRIMARY_DARK = new Color(19, 29, 145);
    private static final Color PRIMARY_SELECTED = new Color(18, 25, 130);

    private static final Color BACKGROUND = new Color(246, 247, 250);
    private static final Color WHITE = Color.WHITE;

    private static final Color TEXT_DARK = new Color(31, 36, 48);
    private static final Color TEXT_GRAY = new Color(95, 99, 110);

    private static final Color BORDER = new Color(215, 218, 225);

    private static final Color ROW_EVEN = new Color(248, 248, 250);
    private static final Color ROW_ODD = new Color(235, 236, 239);

    // Grade colors
    private static final Color GRADE_A_BG = new Color(215, 247, 238);
    private static final Color GRADE_A_BORDER = new Color(67, 205, 166);
    private static final Color GRADE_A_TEXT = new Color(32, 145, 112);

    private static final Color GRADE_B_BG = new Color(216, 228, 251);
    private static final Color GRADE_B_BORDER = new Color(81, 111, 191);
    private static final Color GRADE_B_TEXT = new Color(52, 77, 165);

    private static final Color GRADE_C_BG = new Color(253, 232, 197);
    private static final Color GRADE_C_BORDER = new Color(232, 176, 88);
    private static final Color GRADE_C_TEXT = new Color(187, 122, 29);

    private static final Color GRADE_D_BG = new Color(255, 249, 198);
    private static final Color GRADE_D_BORDER = new Color(230, 215, 74);
    private static final Color GRADE_D_TEXT = new Color(164, 145, 17);

    private static final Color GRADE_F_BG = new Color(250, 204, 209);
    private static final Color GRADE_F_BORDER = new Color(224, 110, 119);
    private static final Color GRADE_F_TEXT = new Color(191, 57, 67);

public static class ResultReportForm extends JFrame {

    // COMPONENTS

    private JTextField txtSearch;
    private JComboBox<String> cmbQuiz;

    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnExport;
    private JButton btnViewDetails;
    private JButton btnBack;

    private JTable resultTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private final List<Object[]> sampleResults = new ArrayList<>();

    
    // CONSTRUCTOR
   

    public ResultReportForm() {

        setTitle("QGMS - Result / Grade Report");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setSize(1450, 860);
        setMinimumSize(new Dimension(1100, 700));

        setLocationRelativeTo(null);

        initializeSampleData();
        initializeUI();
        loadSampleData();
    }

   
    // INITIALIZE UI

    private void initializeUI() {

        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);
    }

    
    // HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setPreferredSize(new Dimension(0, 88));
        header.setBorder(new EmptyBorder(10, 20, 10, 30));

        // Left logo/title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 4));
        leftPanel.setOpaque(false);

        JLabel logo = new JLabel("QGMS");
        logo.setForeground(WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 37));

        JLabel systemName =
                new JLabel("Quiz & Grade Management System");
        systemName.setForeground(new Color(235, 235, 245));
        systemName.setFont(new Font("SansSerif", Font.PLAIN, 17));

        leftPanel.add(logo);
        leftPanel.add(systemName);

        // Right teacher information
        JPanel teacherPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        teacherPanel.setOpaque(false);

        JLabel userIcon = new JLabel("\u25CF");
        userIcon.setForeground(Color.WHITE);
        userIcon.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel teacherInfo =
                new JLabel(
                        "<html>"
                        + "<b>Teacher</b><br>"
                        + "Hamid Momand"
                        + "</html>"
                );

        teacherInfo.setForeground(Color.WHITE);
        teacherInfo.setFont(
                new Font("SansSerif", Font.PLAIN, 15)
        );

        JLabel arrow = new JLabel("\u25BE");
        arrow.setForeground(Color.WHITE);
        arrow.setFont(new Font("SansSerif", Font.BOLD, 20));

        teacherPanel.add(userIcon);
        teacherPanel.add(teacherInfo);
        teacherPanel.add(arrow);

        header.add(leftPanel, BorderLayout.WEST);
        header.add(teacherPanel, BorderLayout.EAST);

        return header;
    }

    
    // SIDEBAR
   
    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBackground(PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(135, 0));

        sidebar.setBorder(
                new EmptyBorder(18, 10, 18, 10)
        );

        JButton dashboard =
                createSidebarButton("Dashboard", false);

        JButton quizzes =
                createSidebarButton("Quizzes", false);

        JButton students =
                createSidebarButton("Students", false);

        JButton results =
                createSidebarButton("Results", true);

        JButton setting =
                createSidebarButton("Setting", false);

        JButton logout =
                createSidebarButton("Logout", false);

        sidebar.add(dashboard);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(quizzes);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(students);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(results);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(setting);

        sidebar.add(Box.createVerticalGlue());

        sidebar.add(logout);

        return sidebar;
    }

    private JButton createSidebarButton(
            String text,
            boolean selected
    ) {

        JButton button = new JButton(text);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE,72)
        );

        button.setPreferredSize(
                new Dimension(115, 72)
        );

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setForeground(TEXT_DARK);

        button.setBackground(
                selected ? PRIMARY_SELECTED : PRIMARY
        );

        button.setFont(
                new Font(
                        "SansSerif",
                        selected ? Font.BOLD : Font.PLAIN,
                        16
                )
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

   
    // MAIN CONTENT
    
    private JPanel createMainContent() {

        JPanel outerPanel = new JPanel(new BorderLayout());

        outerPanel.setBackground(BACKGROUND);

        outerPanel.setBorder(
                new EmptyBorder(20, 50, 25, 50)
        );

        JPanel content = new JPanel();

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setOpaque(false);

        // Page title
        JLabel lblTitle =
                new JLabel("Result / Grade Report");

        lblTitle.setFont(
                new Font("SansSerif", Font.BOLD, 30)
        );

        lblTitle.setForeground(TEXT_DARK);

        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle =
                new JLabel(
                        "View student quiz results and final grades."
                );

        lblSubtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 16)
        );

        lblSubtitle.setForeground(TEXT_GRAY);

        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(lblTitle);
        content.add(Box.createVerticalStrut(7));
        content.add(lblSubtitle);
        content.add(Box.createVerticalStrut(15));

        // Search / filter area
        JPanel filterPanel = createFilterPanel();

        filterPanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        content.add(filterPanel);
        content.add(Box.createVerticalStrut(25));

        // Table
        JScrollPane tablePanel = createTable();

        tablePanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        content.add(tablePanel);
        content.add(Box.createVerticalStrut(25));

        // Grade scale
        JPanel gradeScale = createGradeScalePanel();

        gradeScale.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        content.add(gradeScale);

        outerPanel.add(content, BorderLayout.CENTER);

        return outerPanel;
    }

   
    // SEARCH / FILTER PANEL
    

    private JPanel createFilterPanel() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(20, 25, 20, 25)
                )
        );

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 145)
        );

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 7, 5, 7);
        gbc.weighty = 1;

        // Search label
        JLabel lblSearch =
                new JLabel("Search Student");

        lblSearch.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        lblSearch.setForeground(TEXT_DARK);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;

        panel.add(lblSearch, gbc);

        // Quiz filter label
        JLabel lblQuiz =
                new JLabel("Filter by Quiz");

        lblQuiz.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        lblQuiz.setForeground(TEXT_DARK);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.85;

        panel.add(lblQuiz, gbc);

        // Empty area above buttons
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.30;

        panel.add(new JLabel(""), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.30;

        panel.add(new JLabel(""), gbc);

        gbc.gridx = 4;
        gbc.weightx = 0.30;

        panel.add(new JLabel(""), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.30;

        panel.add(new JLabel(""), gbc);

        gbc.gridx = 6;
        gbc.weightx = 0.30;

        panel.add(new JLabel(""), gbc);

        // Search text field
        txtSearch = new JTextField();
        
        txtSearch.setText("Enter Student ID...");

        txtSearch.addFocusListener(new java.awt.event.FocusAdapter() {

    @Override
    public void focusGained(java.awt.event.FocusEvent e) {
        if (txtSearch.getText().equals("Enter Student ID...")) {
            txtSearch.setText("");
        }
    }

    @Override
    public void focusLost(java.awt.event.FocusEvent e) {
        if (txtSearch.getText().trim().isEmpty()) {
            txtSearch.setText("Enter Student ID...");
        }
    }
});
        txtSearch.setFont(
                new Font("SansSerif", Font.PLAIN, 15)
        );

        txtSearch.setToolTipText(
                "Enter Student ID or Student Name"
        );

        txtSearch.setPreferredSize(
                new Dimension(260, 42)
        );

        txtSearch.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(5, 12, 5, 12)
                )
        );

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1;

        panel.add(txtSearch, gbc);

        // Quiz combo box
        cmbQuiz = new JComboBox<>();

        cmbQuiz.setFont(
                new Font("SansSerif", Font.PLAIN, 15)
        );

        cmbQuiz.setPreferredSize(
                new Dimension(230, 42)
        );

        fillQuizComboBox();

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.85;

        panel.add(cmbQuiz, gbc);

        // Search button
        btnSearch =createPrimaryButton("Search");
         
        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.weightx = 0.30;

        panel.add(btnSearch, gbc);

        // Refresh button
        btnRefresh =
                createSecondaryButton("Refresh");

        gbc.gridx = 3;
        gbc.weightx = 0.30;

        panel.add(btnRefresh, gbc);

        // Export
        btnExport =
                createPrimaryButton("Export");

        gbc.gridx = 4;
        gbc.weightx = 0.30;

        panel.add(btnExport, gbc);

        // View details
        btnViewDetails =
                createPrimaryButton("View Details");

        gbc.gridx = 5;
        gbc.weightx = 0.40;

        panel.add(btnViewDetails, gbc);

        // Back
        btnBack =
                createSecondaryButton("Back");

        gbc.gridx = 6;
        gbc.weightx = 0.30;

        panel.add(btnBack, gbc);

        // Button events
        btnSearch.addActionListener(
                e -> searchResults()
        );

        btnRefresh.addActionListener(
                e -> refreshResults()
        );

        btnViewDetails.addActionListener(
                e -> viewSelectedResult()
        );

        btnBack.addActionListener(
                e -> goBack()
        );

        btnExport.addActionListener(
                e -> showExportMenu()
        );

   // Search when Enter is pressed
        txtSearch.addActionListener(
                e -> searchResults()
        );

        return panel;
    }

   
    // BUTTON DESIGN

    private JButton createPrimaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(Color.WHITE);
        button.setForeground(TEXT_DARK);
       

        button.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        button.setPreferredSize(
                new Dimension(120, 42)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JButton createSecondaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(Color.WHITE);
        button.setForeground(TEXT_DARK);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        button.setPreferredSize(
                new Dimension(110, 42)
        );

        button.setFocusPainted(false);

        button.setBorder(
                new LineBorder(BORDER, 1)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    
    // TABLE
    
    private JScrollPane createTable() {

        String[] columns = {
            "Result ID",
            "Student ID",
            "Student Name",
            "Quiz Title",
            "Total Marks",
            "Obtained Marks",
            "Percentage",
            "Grade",
            "Action"
        };

        tableModel =new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return column==8;
            }
        };

        resultTable = new JTable(tableModel);
        
        resultTable.getColumnModel().getColumn(8).setMinWidth(125);
      resultTable.getColumnModel().getColumn(8).setPreferredWidth(135);

        resultTable.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        resultTable.setRowHeight(46);

        resultTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        resultTable.setShowVerticalLines(true);
        resultTable.setShowHorizontalLines(true);

        resultTable.setGridColor(Color.WHITE);

        resultTable.setSelectionBackground(
                new Color(216, 222, 255)
        );

        resultTable.setSelectionForeground(TEXT_DARK);

    JTableHeader header = resultTable.getTableHeader();

      header.setPreferredSize(new Dimension(0, 48));
      header.setReorderingAllowed(false);
      header.setOpaque(true);

   DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();

      headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
      headerRenderer.setVerticalAlignment(SwingConstants.CENTER);
      headerRenderer.setBackground(PRIMARY_DARK);
      headerRenderer.setForeground(Color.WHITE);
      headerRenderer.setFont(new Font("SansSerif", Font.BOLD, 14));
      headerRenderer.setOpaque(true);

   header.setDefaultRenderer(headerRenderer);
       
        // Alternating rows
        resultTable.setDefaultRenderer(
                Object.class,
                new AlternatingRowRenderer()
        );

        // Special grade renderer
        resultTable.getColumnModel()
                .getColumn(7)
                .setCellRenderer(new GradeRenderer());
        
        
        // Action column
        resultTable.getColumnModel().getColumn(8).setMinWidth(135);
        resultTable.getColumnModel().getColumn(8).setPreferredWidth(145);
        resultTable.getColumnModel().getColumn(8).setMaxWidth(160);
        resultTable.getColumnModel().getColumn(8).setCellRenderer(new ButtonRenderer());
        resultTable.getColumnModel().getColumn(8).setCellEditor(new ButtonEditor(new JCheckBox()));

        // Column widths
        resultTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(90);

        resultTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(100);

        resultTable.getColumnModel()
                .getColumn(2)
                .setPreferredWidth(150);

        resultTable.getColumnModel()
                .getColumn(3)
                .setPreferredWidth(170);

        resultTable.getColumnModel()
                .getColumn(4)
                .setPreferredWidth(100);

        resultTable.getColumnModel()
                .getColumn(5)
                .setPreferredWidth(130);

        resultTable.getColumnModel()
                .getColumn(6)
                .setPreferredWidth(100);

        resultTable.getColumnModel()
                .getColumn(7)
                .setPreferredWidth(80);
        
        resultTable.getColumnModel()
                .getColumn(8)
                .setPreferredWidth(130);
        
        resultTable.getColumnModel()
        .getColumn(8)
        .setCellEditor(
                new ButtonEditor(
                        new JCheckBox()
                )
        );
        tableSorter =
                new TableRowSorter<>(tableModel);

        resultTable.setRowSorter(tableSorter);

        JScrollPane scrollPane =
                new JScrollPane(resultTable);

        scrollPane.setBorder(
                new LineBorder(BORDER, 1)
        );

        scrollPane.setPreferredSize(
                new Dimension(1150, 315)
        );

        scrollPane.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 350)
        );

        return scrollPane;
    }

    
  // ACTION BUTTON RENDERER
    private class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {

    public ButtonRenderer() {
        setText("View Details");
        setOpaque(true);
        setContentAreaFilled(true);
        setFocusPainted(false);
        setBorderPainted(true);
        setFont(new Font("SansSerif", Font.BOLD, 12));
        setBackground(Color.WHITE);
        setForeground(TEXT_DARK);
        setBorder(new LineBorder(BORDER, 1));
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        setText("View Details");
        setBackground(Color.WHITE);
        setForeground(TEXT_DARK);
        setOpaque(true);
        setContentAreaFilled(true);
        return this;
    }
}
private class ButtonEditor extends DefaultCellEditor {

    private final JButton button;
    private int editingRow = -1;

    public ButtonEditor(JCheckBox checkBox) {
        super(checkBox);
        button = new JButton("View Details");
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(Color.WHITE);
        button.setForeground(TEXT_DARK);
        button.setBorder(new LineBorder(BORDER, 1));

        button.addActionListener(e -> {
            fireEditingStopped();
            if (editingRow >= 0 && editingRow < resultTable.getRowCount()) {
                resultTable.setRowSelectionInterval(editingRow, editingRow);
            }
            viewSelectedResult();
        });
    }

    @Override
    public Component getTableCellEditorComponent(
            JTable table, Object value, boolean isSelected, int row, int column) {
        editingRow = row;
        button.setText("View Details");
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        return "View Details";
    }
}
   
    // ALTERNATING ROW RENDERER

private class AlternatingRowRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column
    ) {

        Component component =
                super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

        if (isSelected) {

            component.setBackground(
                    table.getSelectionBackground()
            );

            component.setForeground(
                    table.getSelectionForeground()
            );

        } else {

            if (row % 2 == 0) {
                component.setBackground(ROW_EVEN);
            } else {
                component.setBackground(ROW_ODD);
            }

            component.setForeground(TEXT_DARK);
        }

        setHorizontalAlignment(
                SwingConstants.CENTER
        );

        return component;
    }
}
    
    // GRADE TABLE RENDERER
    
    private class GradeRenderer extends DefaultTableCellRenderer {

        public GradeRenderer() {

            setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            setFont(
                    new Font("SansSerif", Font.BOLD, 16)
            );

            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {

            JLabel label =
                    (JLabel) super
                            .getTableCellRendererComponent(
                                    table,
                                    value,
                                    isSelected,
                                    hasFocus,
                                    row,
                                    column
                            );

            String grade =
                    value == null
                            ? ""
                            : value.toString();

            label.setText(grade);

            label.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            if (isSelected) {

                label.setBackground(
                        new Color(216, 222, 255)
                );

                label.setForeground(TEXT_DARK);

                return label;
            }

            switch (grade) {

                case "A":
                    label.setBackground(GRADE_A_BG);
                    label.setForeground(GRADE_A_TEXT);
                    break;

                case "B":
                    label.setBackground(GRADE_B_BG);
                    label.setForeground(GRADE_B_TEXT);
                    break;

                case "C":
                    label.setBackground(GRADE_C_BG);
                    label.setForeground(GRADE_C_TEXT);
                    break;

                case "D":
                    label.setBackground(GRADE_D_BG);
                    label.setForeground(GRADE_D_TEXT);
                    break;

                case "F":
                    label.setBackground(GRADE_F_BG);
                    label.setForeground(GRADE_F_TEXT);
                    break;

                default:
                    label.setBackground(Color.WHITE);
                    label.setForeground(TEXT_DARK);
                    break;
            }

            return label;
        }
    }

    
    // GRADE SCALE
    
   private JPanel createGradeScalePanel() {
    JPanel mainPanel = new JPanel(new BorderLayout(20, 10));
    mainPanel.setBackground(Color.WHITE);
    mainPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1),
            new EmptyBorder(14, 22, 14, 22)
    ));
    mainPanel.setPreferredSize(new Dimension(0, 190));
    mainPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

    JPanel leftPanel = new JPanel(new BorderLayout(5, 8));
    leftPanel.setOpaque(false);

    JLabel title = new JLabel("Grade Scale (Percentage)");
    title.setFont(new Font("SansSerif", Font.BOLD, 17));
    title.setForeground(new Color(44, 103, 188));
    leftPanel.add(title, BorderLayout.NORTH);

    JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
    cards.setOpaque(false);

    cards.add(createGradeCard("90 - 100", "A", GRADE_A_BG, GRADE_A_BORDER, GRADE_A_TEXT));
    cards.add(createGradeCard("80 - 89",  "B", GRADE_B_BG, GRADE_B_BORDER, GRADE_B_TEXT));
    cards.add(createGradeCard("70 - 79",  "C", GRADE_C_BG, GRADE_C_BORDER, GRADE_C_TEXT));
    cards.add(createGradeCard("60 - 69",  "D", GRADE_D_BG, GRADE_D_BORDER, GRADE_D_TEXT));
    cards.add(createGradeCard("Below 60", "F", GRADE_F_BG, GRADE_F_BORDER, GRADE_F_TEXT));

    leftPanel.add(cards, BorderLayout.CENTER);

    JPanel notesPanel = new JPanel();
    notesPanel.setLayout(new BoxLayout(notesPanel, BoxLayout.Y_AXIS));
    notesPanel.setBackground(Color.WHITE);
    notesPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(230, 230, 230)),
            new EmptyBorder(4, 20, 4, 5)
    ));

    JLabel notesTitle = new JLabel("Notes:");
    notesTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
    notesTitle.setForeground(new Color(44, 103, 188));

    JLabel note1 = new JLabel("<html>• Grades are calculated based on obtained percentage.</html>");
    note1.setFont(new Font("SansSerif", Font.PLAIN, 13));
    note1.setBorder(new EmptyBorder(6, 0, 4, 0));

    JLabel note2 = new JLabel("<html>• Select a result and click View Details for full information.</html>");
    note2.setFont(new Font("SansSerif", Font.PLAIN, 13));
    note2.setBorder(new EmptyBorder(4, 0, 0, 0));

    notesPanel.add(notesTitle);
    notesPanel.add(note1);
    notesPanel.add(note2);

    mainPanel.add(leftPanel, BorderLayout.CENTER);
    mainPanel.add(notesPanel, BorderLayout.EAST);

    return mainPanel;
}
    private JPanel createGradeCard(
            String range,
            String grade,
            Color background,
            Color border,
            Color textColor
    ) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setPreferredSize(
                new Dimension(115, 78)
        );

        card.setBackground(background);

        card.setBorder(
                new LineBorder(border, 2)
        );

        JLabel lblRange =
                new JLabel(range);

        lblRange.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        lblRange.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        lblRange.setForeground(textColor);

        JLabel lblGrade =
                new JLabel(grade);

        lblGrade.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        lblGrade.setFont(
                new Font("SansSerif", Font.BOLD, 18)
        );

        lblGrade.setForeground(textColor);

        card.add(Box.createVerticalGlue());
        card.add(lblRange);
        card.add(Box.createVerticalStrut(5));
        card.add(lblGrade);
        card.add(Box.createVerticalGlue());

        return card;
    }

    
    // SAMPLE DATA
   
    private void initializeSampleData() {

        sampleResults.clear();

        sampleResults.add(
                new Object[]{
                    101,
                    "ST001",
                    "Raihana Haqyar",
                    "Java Basics Quiz",
                    100,
                    95,
                    "95%",
                    "A",
                    "View Details"
                }
        );

        sampleResults.add(
                new Object[]{
                    102,
                    "ST002",
                    "Freshta Sultani",
                    "Database Quiz",
                    100,
                    83,
                    "83%",
                    "B",
                    "View Details"
                }
        );

        sampleResults.add(
                new Object[]{
                    103,
                    "ST003",
                    "Omar Hazem",
                    "JavaScript Quiz",
                    100,
                    72,
                    "72%",
                    "C",
                    "View Details"
                }
        );

        sampleResults.add(
                new Object[]{
                    104,
                    "ST004",
                    "Zainab Ali",
                    "Python Quiz",
                    100,
                    64,
                    "64%",
                    "D",
                    "View Details"
                }
        );

        sampleResults.add(
                new Object[]{
                    105,
                    "ST005",
                    "Ahmad Raza",
                    "CSS Quiz",
                    100,
                    90,
                    "90%",
                    "A",
                    "View Details"
                }
        );

        sampleResults.add(
                new Object[]{
                    106,
                    "ST006",
                    "Fatima Noor",
                    "SQL Quiz",
                    100,
                    55,
                    "55%",
                    "F",
                    "View Details"
                }
        );

        sampleResults.add(
                new Object[]{
                    107,
                    "ST007",
                    "Edris Abdullah",
                    "OOP Quiz",
                    100,
                    78,
                    "78%",
                    "C",
                    "View Details"
                }
        );
    }

    private void loadSampleData() {

        tableModel.setRowCount(0);

        for (Object[] row : sampleResults) {
            tableModel.addRow(row);
        }
    }

    
    // QUIZ COMBO BOX

    private void fillQuizComboBox() {

        cmbQuiz.removeAllItems();

        cmbQuiz.addItem("All Quizzes");

        cmbQuiz.addItem("Java Basics Quiz");
        cmbQuiz.addItem("Database Quiz");
        cmbQuiz.addItem("JavaScript Quiz");
        cmbQuiz.addItem("Python Quiz");
        cmbQuiz.addItem("CSS Quiz");
        cmbQuiz.addItem("SQL Quiz");
        cmbQuiz.addItem("OOP Quiz");
    }

    
    // SEARCH

    private void searchResults() {

        String searchText =
                txtSearch.getText().trim();

        String selectedQuiz =
                cmbQuiz.getSelectedItem() == null
                        ? "All Quizzes"
                        : cmbQuiz.getSelectedItem().toString();

        List<RowFilter<Object, Object>> filters =
                new ArrayList<>();

        // Search by Student ID OR Student Name
        if (!searchText.isEmpty()) {

            List<RowFilter<Object, Object>>
                    searchFilters =
                    new ArrayList<>();

            String safeSearch =
                    Pattern.quote(searchText);

            searchFilters.add(
                    RowFilter.regexFilter(
                            "(?i)" + safeSearch,
                            1
                    )
            );

            searchFilters.add(
                    RowFilter.regexFilter(
                            "(?i)" + safeSearch,
                            2
                    )
            );

            filters.add(
                    RowFilter.orFilter(
                            searchFilters
                    )
            );
        }

        // Quiz filter
        if (!selectedQuiz.equals("All Quizzes")) {

            filters.add(
                    RowFilter.regexFilter(
                            "^"
                            + Pattern.quote(selectedQuiz)
                            + "$",
                            3
                    )
            );
        }

        if (filters.isEmpty()) {

            tableSorter.setRowFilter(null);

        } else {

            tableSorter.setRowFilter(
                    RowFilter.andFilter(filters)
            );
        }

        if (resultTable.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "No result found for the entered search criteria.",
                    "No Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    
    // REFRESH

    private void refreshResults() {

        txtSearch.setText("");
        cmbQuiz.setSelectedIndex(0);

        tableSorter.setRowFilter(null);

        loadSampleData();

        resultTable.clearSelection();
    }

    
    // VIEW DETAILS

    private void viewSelectedResult() {

        int selectedRow =
                resultTable.getSelectedRow();

        // Required validation
        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a result first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Convert selected view row to model row
        int modelRow =
                resultTable.convertRowIndexToModel(
                        selectedRow
                );

        String resultId =
                tableModel.getValueAt(
                        modelRow,
                        0
                ).toString();

        String studentId =
                tableModel.getValueAt(
                        modelRow,
                        1
                ).toString();

        String studentName =
                tableModel.getValueAt(
                        modelRow,
                        2
                ).toString();

        String quizTitle =
                tableModel.getValueAt(
                        modelRow,
                        3
                ).toString();

        String totalMarks =
                tableModel.getValueAt(
                        modelRow,
                        4
                ).toString();

        String obtainedMarks =
                tableModel.getValueAt(
                        modelRow,
                        5
                ).toString();

        String percentage =
                tableModel.getValueAt(
                        modelRow,
                        6
                ).toString();

        String grade =
                tableModel.getValueAt(
                        modelRow,
                        7
                ).toString();

        
        String details =
                "Result ID: "
                + resultId
                + "\n\nStudent ID: "
                + studentId
                + "\nStudent Name: "
                + studentName
                + "\nQuiz Title: "
                + quizTitle
                + "\n\nTotal Marks: "
                + totalMarks
                + "\nObtained Marks: "
                + obtainedMarks
                + "\nPercentage: "
                + percentage
                + "\nGrade: "
                + grade
                + "\n\n"
                + "Result Details screen will be connected later.";

        JOptionPane.showMessageDialog(
                this,
                details,
                "Result Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    
    // BACK

    private void goBack() {

        
        dispose();
    }

    
    // EXPORT / PRINT PLACEHOLDER
    

    private void showExportMenu() {

        JPopupMenu menu =
                new JPopupMenu();

        JMenuItem pdfItem =
                new JMenuItem("Export as PDF");

        JMenuItem docxItem =
                new JMenuItem("Export as DOCX");

        JMenuItem printItem =
                new JMenuItem("Print");

        pdfItem.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        docxItem.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        printItem.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        pdfItem.addActionListener(
                e -> showFutureFeature(
                        "PDF Export"
                )
        );

        docxItem.addActionListener(
                e -> showFutureFeature(
                        "DOCX Export"
                )
        );

        printItem.addActionListener(
                e -> showFutureFeature(
                        "Print"
                )
        );

        menu.add(pdfItem);
        menu.add(docxItem);

        menu.addSeparator();

        menu.add(printItem);

        menu.show(
                btnExport,
                0,
                btnExport.getHeight()
        );
    }

    private void showFutureFeature(
            String featureName
    ) {

        JOptionPane.showMessageDialog(
                this,
                featureName
                + " feature will be available in a future version.",
                "Future Feature",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager
                                .getSystemLookAndFeelClassName()
                );

            } catch (
                    ClassNotFoundException
                    | InstantiationException
                    | IllegalAccessException
                    | UnsupportedLookAndFeelException ex
            ) {

                System.out.println(
                        "Default Look and Feel is being used."
                );
            }

            ResultReportForm form =
                    new ResultReportForm();

            form.setVisible(true);
        });
    }
}
    
}