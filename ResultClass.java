
package com.mycompany.qgms;

import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.kordamp.ikonli.swing.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

public class ResultClass extends JFrame {

    // ================= COLORS =================
    private final Color PURPLE = new Color(72, 61, 196);
    private final Color DARK_PURPLE = new Color(25, 18, 145);
    private final Color BLUE = new Color(47, 107, 206);
    private final Color TEXT = new Color(35, 43, 55);
    private final Color LIGHT_BG = new Color(247, 248, 252);
    private final Color BORDER = new Color(215, 218, 226);
    private final Color GREEN = new Color(22, 160, 75);
    private final Color ORANGE = new Color(245, 166, 25);
    private final Color RED = new Color(220, 55, 55);

    private JTextField studentId, studentName, quizTitle, quizDate, resultId;
    private JLabel totalValue, obtainedValue, percentValue, gradeValue;

    private DefaultTableModel model;
    private JTable table;

    private JButton teacherButton;
    private JButton[] sideButtons;

    // ================= CONSTRUCTOR =================
    public ResultClass() {

        setTitle("QGMS - Result / Grade Report");

        // ================= FRAME SIZE =================
        // Fixed size so the complete design is visible.
        setSize(1050, 689);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Window can still be resized/maximized
        setResizable(true);

        // ================= ROOT =================
        JPanel root = new JPanel(null);
        root.setBackground(LIGHT_BG);
        setContentPane(root);

        // ================= HEADER =================
        JPanel header = new JPanel(null);
        header.setBackground(PURPLE);

        // Header height = 70
        header.setBounds(0, 0, 1050, 70);

        root.add(header);

        // ================= LOGO =================

  JLabel logo = new JLabel();

ImageIcon icon = new ImageIcon(
        "C:\\Users\\Dell\\Documents\\NetBeansProjects\\QGMS\\src\\main\\java\\Image\\logo.png"
        
);

Image image = icon.getImage().getScaledInstance(
    58, 58, Image.SCALE_SMOOTH
);

logo.setIcon(new ImageIcon(image));

logo.setBounds(10, 6, 58, 58);

header.add(logo);

        // ================= QGMS TITLE =================
        JLabel qgms = new JLabel("QGMS");

        qgms.setForeground(Color.WHITE);
        qgms.setFont(new Font("Arial", Font.BOLD, 31));
        qgms.setBounds(88, 12, 105, 35);

        header.add(qgms);

        // ================= SUB TITLE =================
        JLabel sub =
                new JLabel("Quiz & Grade Management System");

        sub.setForeground(new Color(225, 225, 255));
        sub.setFont(new Font("Arial", Font.PLAIN, 15));
        sub.setBounds(195, 22, 300, 25);

        header.add(sub);

        // ================= TEACHER BUTTON =================
        teacherButton =
                new JButton(
                        "<html>Student<br><b>Sima Naseri</b></html>    ▾"
                );
teacherButton.setIcon(FontIcon.of(FontAwesomeSolid.USER_CIRCLE,28,  Color.WHITE
   )  );              
teacherButton.setIconTextGap(10);                        
 teacherButton.setHorizontalAlignment(SwingConstants.LEFT ); 
  teacherButton.setForeground(Color.WHITE);
  teacherButton.setBackground(PURPLE);
  teacherButton.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        teacherButton.setBorderPainted(false);
        teacherButton.setFocusPainted(false);

        // Moved slightly to fit 1050 width
        teacherButton.setBounds(815, 8, 220, 54);
        teacherButton.addActionListener(e -> showTeacherList());
        header.add(teacherButton);        
    
        // ================= SIDEBAR =================
        JPanel sidebar = new JPanel(null);

        sidebar.setBackground(PURPLE);

        // Sidebar starts below header
        sidebar.setBounds(0, 70, 90, 619);

        root.add(sidebar);

        sideButtons = new JButton[6];

        sideButtons[0] =sideButton(sidebar,"Dashboard",FontAwesomeSolid.HOME,20);
        sideButtons[1] = sideButton(sidebar,"Quizzes",FontAwesomeSolid.CLIPBOARD_LIST,100 );       
        sideButtons[2] =sideButton(sidebar,"Students",FontAwesomeSolid.USERS,180 );
        sideButtons[3] = sideButton(sidebar,"Results",FontAwesomeSolid.CHART_BAR,260 );        
        sideButtons[4] =sideButton(sidebar,"Setting",FontAwesomeSolid.COG,340  );
        sideButtons[5] =sideButton(sidebar,"Logout",FontAwesomeSolid.SIGN_OUT_ALT,420 );
        selectSide(3);        
        // ================= CONTENT =================
        JPanel content = new JPanel(null);

        content.setBackground(LIGHT_BG);

        // Width = 960 because sidebar = 90
        // Height = 619 because header = 70
        content.setBounds(90, 70, 960, 619);

        root.add(content);

        // ================= PAGE TITLE =================
        JLabel title =new JLabel("Result / Grade Report");
        title.setForeground(TEXT);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setBounds(38, 18, 400, 35);
        content.add(title);

        // ================= DESCRIPTION =================
        JLabel description =new JLabel("View student quiz results and final grades." );
        description.setForeground( new Color(80, 87, 98));
        description.setFont(new Font("Arial", Font.PLAIN, 15));
        description.setBounds(39, 55, 400, 25);
        content.add(description);

        // ================= BREADCRUMB =================
        JLabel text = new JLabel("Home   ›   Result   ›   Result Details" );
         text.setForeground( new Color(80, 87, 98));       
        text.setFont(new Font("Arial", Font.PLAIN, 12));
         text.setBounds(735, 25, 200, 25);       
         content.add(text);
        
        // ================= STUDENT CARD =================
        RoundedPanel studentCard =  new RoundedPanel(12, Color.WHITE);
        studentCard.setLayout(null);
        studentCard.setBounds(40,80,430,200);
        content.add(studentCard);

        JLabel studentHead =sectionTitle("Student Information",FontAwesomeSolid.USER);
        studentHead.setBounds(20,12,390,30);
        studentCard.add(studentHead);
        studentId =field(studentCard,"Student ID","ST001",48 );
        studentName =  field(studentCard,"Student Name", "Raihana Haqyar", 78  );    
        quizTitle = field(studentCard,"Quiz Title","Java Basic Quiz",108 );
        quizDate =field(studentCard,"Quiz Date","04 August 2026",138);
        resultId =field(studentCard,"Result ID","101",168 );
        
        //=======Make Student Information Fields read-only
        studentId.setEditable(false);
        studentName.setEditable(false);
        quizTitle.setEditable(false);
        quizDate.setEditable(false);
        resultId.setEditable(false);
   
        // ================= RESULT SUMMARY =================
        RoundedPanel summaryCard =new RoundedPanel(12,Color.WHITE );
        summaryCard.setLayout(null);
        summaryCard.setBounds(490,80,430,200 );
        content.add(summaryCard);
        JLabel summaryHead =sectionTitle("Result Summary",FontAwesomeSolid.CLIPBOARD_CHECK);
        summaryHead.setBounds(20,12,390,30  );
        summaryCard.add(summaryHead);
        
        //--- total marks , Obtain Values, Percentage value
        totalValue = summaryValue(summaryCard,"Total Marks",48);
        obtainedValue = summaryValue(summaryCard,"Obtained Marks",78 );      
        percentValue =summaryValue(summaryCard,"Percentage",108);
        gradeValue =summaryValue(summaryCard,"Grade",138 );

        // ================= TABLE CARD =================
        // Card height increased so buttons have enough space.
        RoundedPanel tableCard =new RoundedPanel(12,Color.WHITE );
        tableCard.setLayout(null);
        tableCard.setBounds(40,295,880,267);
       content.add(tableCard); 
       //--- Table Header
        JLabel tableHead =sectionTitle("Question Wise Marks",FontAwesomeSolid.CLIPBOARD_LIST );
        tableHead.setBounds(20,10,820,30);
        tableCard.add(tableHead);

        // ================= TABLE COLUMNS =================
        String[] columns = {"Question No.","Question","Total Marks","Obtained Marks","Status"};
        model =new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row,int column){
         return false;                   
                    }
                };

        // ================= QUESTIONS =================
        addQuestion("1","What is Java?",10,10,"Correct");
        addQuestion("2","Explain JVM in detail.",10,10,"Correct");
        addQuestion( "3","What is OOP?",10,8, "Partial" );     
        addQuestion("4","What is Inheritance?",10,10,"Wrong");
        addQuestion("5","What is Polymorphism?",10,7,"Partial"   );
        addQuestion("6","What is difference between JDK, JRE and JVM?",10,10,"Correct" );
        addQuestion( "7","Explain Java Data Types.",10,10,"Correct" );       
        addQuestion("8","What is Exception Handling in Java?",10,10,"Correct");
        addQuestion( "9","Explain File Handling in Java.",10,10,"Correct");      
        addQuestion("10","What is HashMap?",10,10,"Correct");
     
        // ================= TABLE =================
        table = new JTable(model);
        table.setRowHeight(25);
        table.setFont( new Font("Arial", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setGridColor(new Color(225, 225, 225));
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        
        //=================This code centers the numbers and marks in the table
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
    
        // ================= TABLE HEADER =================
        table.getTableHeader().setFont(new Font("Arial",Font.BOLD,11 ));
        table.getTableHeader().setForeground(Color.WHITE );
        table.getTableHeader().setBackground(DARK_PURPLE );
        table.getTableHeader().setPreferredSize(        
        new Dimension(0, 28));

        // ================= COLUMN WIDTHS =================
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1) .setPreferredWidth(330);      
        table.getColumnModel() .getColumn(2).setPreferredWidth(100);       
table.getColumnModel() .getColumn(3).setPreferredWidth(120);
  table.getColumnModel().getColumn(4).setPreferredWidth(120);table.getColumnModel()       
.getColumn(4).setCellRenderer(new StatusRenderer());

  // ================= SCROLL PANE =================
   JScrollPane scroll = new JScrollPane(table);

   // Table is now smaller so buttons are visible.
 scroll.setBounds(12,45,856,155);
 scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
 scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED );
  scroll.getVerticalScrollBar().setUnitIncrement(18);              
  tableCard.add(scroll);    

  // ================= BUTTONS =================
  // Buttons are now inside the visible area.
  // They will NOT go below the frame.


        // ---------- EXPORT ----------
        JButton export = actionButton("Export",FontAwesomeSolid.FILE_EXPORT,DARK_PURPLE );
        export.setBounds(20,215,120,42);
        export.addActionListener(
        e -> JOptionPane.showMessageDialog(this,"Export button clicked.")   );
        tableCard.add(export);

        // ---------- PRINT ----------
        JButton print =actionButton("Print",FontAwesomeSolid.PRINT,DARK_PURPLE);
        print.setBounds(150,215,120,42);
  print.addActionListener(e -> JOptionPane.showMessageDialog(this,"Print button clicked.")
         );       
        tableCard.add(print);

        // ---------- BACK ----------
 JButton back = actionButton("Back",FontAwesomeSolid.ARROW_LEFT,new Color(225, 225, 225));
 back.setBounds(280,215,120,42 );
 back.setForeground(Color.BLACK);
 back.addActionListener(
    e -> dispose()
        );
  tableCard.add(back);

        // ================= UPDATE SUMMARY =================
        updateSummary();
    }

    // ================= TEXT FIELD =================
    private JTextField field(JPanel panel,String name,String value,int y) {
    JLabel label =new JLabel(name);
    label.setFont(new Font( "Arial",Font.PLAIN,12 ));           
    label.setForeground(new Color(65, 70, 80) );
    label.setBounds(25,y,105,25);
    panel.add(label);
    
    JTextField text = new JTextField(value);
     text.setFont(new Font( "Arial",Font.BOLD, 12 )  );        
     text.setForeground(TEXT);
     text.setBackground(Color.WHITE);
     text.setBounds(135,y,270,25 );
     panel.add(text);
     return text;
    }

    // ================= SUMMARY =================
    private JLabel summaryValue(JPanel panel,String name,int y) {
     JLabel label = new JLabel(name);      
     label.setFont( new Font( "Arial", Font.PLAIN, 12 )   );  
     label.setForeground(new Color(65, 70, 80));
     label.setBounds(25,y,115,25 );
     panel.add(label);
     
     JLabel value =new JLabel("-");
     value.setFont(new Font( "Arial", Font.BOLD, 12)    );      
     value.setForeground(TEXT);
      value.setBounds(155, y,190,25 );
      panel.add(value);
        return value;
    }

    // ================= SECTION TITLE =================
    private JLabel sectionTitle( String text,FontAwesomeSolid icon) {
    JLabel label = new JLabel(text);
    label.setFont( new Font("Arial", Font.BOLD, 16  ) );      
     label.setForeground(BLUE);
     label.setIcon(FontIcon.of(icon,20,BLUE ));
     label.setIconTextGap(10);
     return label;
    }

    // ================= SIDEBAR BUTTON =================
    private JButton sideButton( JPanel panel,String text, FontAwesomeSolid icon,int y) {
    JButton button = new JButton( "<html><center>" + text + "</center></html>"  );    
    button.setIcon(FontIcon.of(icon,24,Color.WHITE ));
    button.setHorizontalTextPosition(SwingConstants.CENTER);
    button.setVerticalTextPosition(SwingConstants.BOTTOM );
    button.setIconTextGap(6);
    button.setFont(new Font("Arial",Font.PLAIN,12)  );
  
    button.setForeground(Color.WHITE);

    button.setBackground(PURPLE);

    button.setOpaque(true);

    button.setContentAreaFilled(true);

    button.setBorderPainted(false);

    button.setFocusPainted(false);

     button.setBounds(8,y,74,65);
     button.addActionListener(e -> {
     selectSide(Arrays.asList(sideButtons).indexOf(button) );
     JOptionPane.showMessageDialog(this,text + " clicked." );  
     });
     panel.add(button);

    return button;
    }

    // ================= SELECT SIDEBAR Buttons Color when we clicked =================
    private void selectSide(int selected) {
     for (int i = 0; i < sideButtons.length; i++) {
     if (i == selected) {          
      sideButtons[i].setBackground(DARK_PURPLE);
      } else {
      sideButtons[i].setBackground(PURPLE);
               
            }
        }
    }

    // ================= ACTION BUTTON =================
    private JButton actionButton( String text,FontAwesomeSolid icon,Color background) {
        JButton button =new JButton(text);
        button.setIcon(FontIcon.of(icon,16,Color.WHITE ) );
        button.setIconTextGap(8);
        button.setFont( new Font("Arial",Font.BOLD,12 ));
      
        button.setForeground(Color.WHITE);

        button.setBackground(background);

        button.setOpaque(true);

        button.setContentAreaFilled(true);

        button.setBorderPainted(false);

        button.setFocusPainted(false);

        return button;
    }

    //========STUDENT NAME====
    private void showTeacherList(){
        teacherButton.setText("<html>Student<br><b>Sima Naseri</b></html>");
    }
    // ================= QUESTION =================
    private void addQuestion(String no,String question,int total,int obtained,String status) {
     model.addRow( new Object[]{      
      no,   question,  total, obtained, status }
            
        );
    }

    // ================= SUMMARY CALCULATION =================
    private void updateSummary() {

        int total = 0;
        int obtained = 0;

        for (int i = 0;i < model.getRowCount();
                
                i++) {

            total += Integer.parseInt(
                    model.getValueAt(
                            i,
                            2
                    ).toString()
            );

            obtained += Integer.parseInt(
                    model.getValueAt(
                            i,
                            3
                    ).toString()
            );
        }

        double percentage =total == 0? 0: obtained * 100.0 / total;
        String grade;        
          if (percentage >= 90) {                
                        
grade = "A";
 } else if (percentage >= 80) {       


grade = "B";

} else if (percentage >= 70) {

 grade = "C";

 } else if (percentage >= 60) {

grade = "D";

} else {

grade = "F";
        }
totalValue.setText(
String.valueOf(total)
        );

 obtainedValue.setText(
 String.valueOf(obtained)
        );
        percentValue.setText(String.format("%.0f%%",percentage)  );
   
        gradeValue.setText(grade);

        if (grade.equals("A")) {

            gradeValue.setForeground(
                    GREEN
            );

        } else if (grade.equals("B")|| grade.equals("C")) {
        gradeValue.setForeground(ORANGE);
      
        } else {
        gradeValue.setForeground(RED);
        }
    }

  

    // ================= TABLE RENDERER =================
    private class TableRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,boolean selected,boolean focused,
         int row, int column) {
         Component c =super.getTableCellRendererComponent( table, value, selected,focused,row,  column);    
c.setForeground(TEXT);

c.setFont( new Font("Arial",Font.PLAIN,12) );
if (row % 2 == 0) {

 c.setBackground(Color.WHITE);
 } else {                       
 c.setBackground(new Color(243,244,247) );
                 }  
            
 //-----------
  if (column == 0|| column == 2|| column == 3)  {
           setHorizontalAlignment(SwingConstants.CENTER);
           
            } else {

            setHorizontalAlignment(SwingConstants.LEFT);
            }

            setBorder(new EmptyBorder(0,6,0,6));
           return c;
        }
    }

    // ================= STATUS RENDERER  , wrong , correct , partial=================
    private class StatusRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {

            JLabel label =(JLabel)super.getTableCellRendererComponent(table,
            value,selected,focused,row,column );
            String status =value.toString();
            label.setHorizontalAlignment(SwingConstants.LEFT);
            label.setFont(new Font("Arial",Font.BOLD,12));
            label.setBorder(new EmptyBorder(0,6,0,5));
          
            if (status.equalsIgnoreCase("Correct")) {
            label.setForeground(GREEN);        

            label.setIcon(FontIcon.of(FontAwesomeSolid.CHECK_CIRCLE,12,GREEN) );
        
            } else if (
            status.equalsIgnoreCase( "Partial")) {
            label.setForeground(ORANGE);
            label.setIcon(FontIcon.of(FontAwesomeSolid.CIRCLE,11,ORANGE ));
            
            } else if (status.equalsIgnoreCase("Wrong")) {
             label.setForeground(RED);
             label.setIcon(FontIcon.of(FontAwesomeSolid.TIMES_CIRCLE,12,RED ) );
         
            } else {
             label.setForeground(TEXT);
                label.setIcon(null);
            }

            return label;
        }
    }

    // ================= ROUNDED PANEL =================
    private class RoundedPanel extends JPanel {
       private final int radius;        
      private final Color color;
        RoundedPanel( int radius, Color color) {
        this.radius = radius;
        this.color = color;
        setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
        Graphics2D g2 =(Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setColor(color);
            g2.fillRoundRect(0,0,getWidth() - 1,getHeight() - 1,radius,radius );
            g2.setColor(BORDER);
            g2.drawRoundRect(0,0,getWidth() - 1,getHeight() - 1,radius,radius  );
            g2.dispose();

            super.paintComponent(g);
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                        new ResultClass()
                                .setVisible(true)
        );
    }
}