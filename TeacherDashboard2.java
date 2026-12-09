package com.mycompany.QGMS;

import javax.swing.*;
import java.awt.Cursor;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import org.kordamp.ikonli.swing.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

public class    TeacherDashboard2 extends JFrame {

    // Colors
    Color purple = Color.decode("#483DC4");
    Color darkPurple = Color.decode("#192B55");
    Color blue = Color.decode("#4169E1");
    Color lightBlue = Color.decode("#EEF4FF");
    Color bg = Color.decode("#F7F8FC");
    Color text = Color.decode("#20283A");
    Color border = Color.decode("#E3E7EF");
    Color white = Color.WHITE;
    
    private JButton[] sidebuttons;

    public TeacherDashboard2() {

        setTitle("QGMS - Teacher Dashboard");
        setSize(1000, 690);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(bg);
        setContentPane(root);

        // Sidebar
        JPanel sidebar = new JPanel(null);
        sidebar.setBackground(purple);
        sidebar.setBounds(0, 0, 200, 690);
        root.add(sidebar);

        // Logo
        JLabel logo = new JLabel(new ImageIcon(
            new ImageIcon("C:\\Users\\DELL\\Documents\\NetBeansProjects\\mavenproject1\\src\\main\\java\\images\\qgms-logo.png")
            .getImage().getScaledInstance(140, 115, Image.SCALE_SMOOTH)
        ));
        logo.setBounds(35, 35, 140, 115);
        sidebar.add(logo);

        // Sidebar buttons  

sidebuttons= new JButton[6];
sidebuttons[0]=sidebutton(sidebar,"DashBoard",FontAwesomeSolid.HOME,240 );
sidebuttons[1]=sidebutton(sidebar,"Add Questions",FontAwesomeSolid.PLUS_CIRCLE,290);
sidebuttons[2]=sidebutton(sidebar,"View Questions",FontAwesomeSolid.CLIPBOARD_LIST,340);
sidebuttons[3]=sidebutton(sidebar,"Grade Answer",FontAwesomeSolid.CLIPBOARD_CHECK,390);
sidebuttons[4]=sidebutton(sidebar,"View Result",FontAwesomeSolid.CHART_BAR,440);
sidebuttons[5]=sidebutton(sidebar,"Log out",FontAwesomeSolid.SIGN_OUT_ALT,490);



        // Main content
        JPanel content = new JPanel(null);
        content.setBackground(bg);
        content.setBounds(200, 0, 800, 690);
        root.add(content);

        // Header
        JLabel title = new JLabel("Teacher Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(text);
        title.setBounds(30, 25, 350, 32);
        content.add(title);
        
        //---------- Description

        JLabel subtitle = new JLabel(
            "Manage quizzes, grade answers and track student performance"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitle.setForeground(text);
        subtitle.setBounds(30, 60, 480, 22);
        content.add(subtitle);
        
        //------------- user Icon

        
        JLabel UserLabel = new JLabel();

        FontIcon userIcon =
                FontIcon.of(FontAwesomeSolid.USER_CIRCLE, 35);

        userIcon.setIconColor(Color.decode("#15275C")); 
        UserLabel.setIcon(userIcon);
        UserLabel.setBounds(540, 12, 70, 70);
        content.add(UserLabel);

        
        //---------- Teacher name Label

        JLabel teacherName = new JLabel("Hamid Momand");
        teacherName.setFont(new Font("Arial", Font.BOLD, 13));
        teacherName.setBounds(580, 27, 150, 22);
        content.add(teacherName);
        
        //----------- Teacher Label

        JLabel role = new JLabel("Teacher");
        role.setForeground(blue);
        role.setBounds(580, 49, 100, 20);
        content.add(role);



        // Welcome panel
        JPanel welcomePanel = new JPanel(null);
        welcomePanel.setBackground(lightBlue);
        welcomePanel.setBorder(BorderFactory.createLineBorder(border));
        welcomePanel.setBounds(30, 125, 710, 150);
        content.add(welcomePanel);

JLabel welcomeTeacher = new JLabel() {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(Color.WHITE);
        g2.fillOval(0, 0, getWidth(), getHeight());

        g2.setClip(new java.awt.geom.Ellipse2D.Double(
            0, 0, getWidth(), getHeight()
        ));

        ImageIcon original = new ImageIcon(
            "C:\\Users\\DELL\\Documents\\NetBeansProjects\\mavenproject1\\src\\main\\java\\images\\Teacher.png"
        );

        g2.drawImage(
            original.getImage(),
            0, 0, getWidth(), getHeight(), this
        );

        g2.dispose();
    }
};

welcomeTeacher.setBounds(20, 20, 110, 110);
welcomePanel.add(welcomeTeacher);


        JLabel welcome = new JLabel(
            "<html>Welcome back, <font color='#294DA8'>Hamid Momand !</font></html>"
        );
        welcome.setFont(new Font("Arial", Font.BOLD, 20));
        welcome.setBounds(130, 30, 380, 35);
        welcomePanel.add(welcome);
        
        //--------- Disrcription

        JLabel description = new JLabel(
            "<html>Use the menu options below to access all<br>features of the system.</html>"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 13));
        description.setBounds(130, 75, 360, 45);
        welcomePanel.add(description);
        //------ computer picture
JLabel computer= new JLabel();
ImageIcon computericon= new ImageIcon("C:\\Users\\DELL\\Documents\\NetBeansProjects\\mavenproject1\\src\\main\\java\\images\\computer.png");
Image computerimage=computericon.getImage().getScaledInstance(200, 130,Image.SCALE_SMOOTH);
computer.setIcon(new ImageIcon(computerimage));
computer.setBounds(505, 10, 200, 130);
welcomePanel.add(computer);

        
makeCard(content,FontAwesomeSolid.FILE_ALT,Color.decode("#2465C8"),Color.decode("#E4EEFF"),
    
    "Add Question","Create new questions<br>for quizzes easily.",30);

makeCard(content,FontAwesomeSolid.LIST_ALT,Color.decode("#389969"),Color.decode("#E1F6E9"),
 "View Questions","Browse, search and<br>manage all questions.",210 );  
    
  makeCard( content, FontAwesomeSolid.CLIPBOARD_CHECK,Color.decode("#7E4CBE"),Color.decode("#F0E6FF"),
    "Grade Answers","Review and grade<br>student answers.",390);

makeCard(content,FontAwesomeSolid.CHART_LINE,Color.decode("#31A6B4"),Color.decode("#DCF4F7"),
"View Results","View student results<br>and performance reports.",570 );   

//        // System Overview
        JPanel overview = new JPanel(null);
        overview.setBackground(white);
        overview.setBorder(BorderFactory.createLineBorder(border));
        overview.setBounds(30, 485, 710, 125);
        content.add(overview);
        
JLabel overviewTitle = new JLabel("System Overview");
overviewTitle.setFont(new Font("Arial", Font.BOLD, 14));
overviewTitle.setBounds(18, 8, 200, 23);
overview.add(overviewTitle);

overview(
    overview, "80", "Total Students",
    FontAwesomeSolid.USERS, Color.decode("#2465C8"),
    18, 76, 10
);

overview(
    overview, "120", "Total Questions",
    FontAwesomeSolid.GRADUATION_CAP, Color.decode("#389969"),
    190, 248, 10
);

overview(
    overview, "35", "Pending Answers",
    FontAwesomeSolid.CLOCK, Color.decode("#7E4CBE"),
    365, 423, 10
);

overview(
    overview, "12", "Total Quizzes",
    FontAwesomeSolid.FILE_ALT, Color.decode("#31A6B4"),
    540, 598, 10
);


        // Footer
        JPanel footer = new JPanel(null);
        footer.setBackground(lightBlue);
        footer.setBounds(0, 620, 800, 40);
        content.add(footer);

        JLabel dateTime = new JLabel();
        dateTime.setFont(new Font("Arial", Font.PLAIN, 11));
        dateTime.setBounds(20, 8, 450, 24);
        footer.add(dateTime);

        DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy     |     hh:mm:ss a");

        dateTime.setText(LocalDateTime.now().format(formatter));

        Timer timer = new Timer(1000, e ->
            dateTime.setText(LocalDateTime.now().format(formatter))
        );
        timer.start();
    }

    //==== cards
    
    private void makeCard(JPanel content,FontAwesomeSolid icon,Color iconColor,Color iconBackground,String heading,
        String detail,int x) { 
  
    JPanel card = new JPanel(null);
    card.setBackground(white);
    card.setBorder(BorderFactory.createLineBorder(border));
    card.setBounds(x, 290, 170, 180);
    content.add(card);

    JLabel iconLabel = new JLabel(
        FontIcon.of(icon, 25, iconColor)
    );
    iconLabel.setOpaque(true);
    iconLabel.setBackground(iconBackground);
    iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
    iconLabel.setBounds(60, 15, 50, 50);
    card.add(iconLabel);

    JLabel headingLabel = new JLabel(
        heading, SwingConstants.CENTER
    );
    headingLabel.setFont(new Font("Arial", Font.BOLD, 13));
    headingLabel.setBounds(5, 75, 160, 25);
    card.add(headingLabel);

    JLabel line = new JLabel();
    line.setOpaque(true);
    line.setBackground(iconColor);
    line.setBounds(65, 103, 40, 2);
    card.add(line);

    JLabel detailLabel = new JLabel(
        "<html>" + detail + "</html>",
        SwingConstants.CENTER
    );
    detailLabel.setFont(new Font("Arial", Font.PLAIN, 11));
    detailLabel.setBounds(5, 115, 160, 45);
    card.add(detailLabel);
    
        // Make the card clickable
     card.setCursor(new Cursor(Cursor.HAND_CURSOR));

    card.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            JOptionPane.showMessageDialog(
                card,
                heading + " clicked successfully!"
            );
        }
    });
}
   
    
    //---------- over view properties Method

private void overview(JPanel overview , String number , 
  String description ,FontAwesomeSolid icon ,Color iconcolor , int iconx , int numberx ,int descriptionsize){
    //---- icon properties
    JLabel iconlabel= new JLabel(FontIcon.of(icon ,25 ,iconcolor));
     iconlabel.setOpaque(true);
    iconlabel.setBackground(lightBlue);
    iconlabel.setHorizontalAlignment(SwingConstants.CENTER);
    iconlabel.setBounds(iconx, 42, 48, 48);
    overview.add(iconlabel);
    //-------- number properties
     JLabel numberLabel = new JLabel(number);
    numberLabel.setFont(new Font("Arial", Font.BOLD, 22));
    numberLabel.setForeground(text);
    numberLabel.setBounds(numberx, 35, 100, 30);
    overview.add(numberLabel);
    //---------- description properties
     JLabel descriptionLabel = new JLabel(description);
    descriptionLabel.setFont(
        new Font("Arial", Font.BOLD, descriptionsize)
    );
    descriptionLabel.setBounds(numberx, 65, 110, 20);
    overview.add(descriptionLabel);
}


    
    //----------------- side bar buttons action and Methoods

    private JButton sidebutton(JPanel panel ,String text ,FontAwesomeSolid icon , int y  ){
        JButton button= new JButton("<html><center>"+text+"</center></html>");
    button.setIcon(FontIcon.of(icon, 20, Color.WHITE));
    button.setHorizontalTextPosition(SwingConstants.RIGHT);
    button.setVerticalTextPosition(SwingConstants.CENTER);
    button.setIconTextGap(7);
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 5));
    button.setFont(new Font("Arial",Font.PLAIN,12));
    button.setForeground(Color.WHITE);
    button.setBackground(purple);
    button.setOpaque(true);
    button.setContentAreaFilled(true);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setBounds(14, y, 172, 40);
    
    button.addActionListener(e -> {
     selectSide(Arrays.asList(sidebuttons).indexOf(button) );
     JOptionPane.showMessageDialog(this,text + " clicked." );  
     });
     panel.add(button);

    return button;
    }
     
     private void selectSide(int selected) {
     for (int i = 0; i < sidebuttons.length; i++) {
     if (i == selected) {          
      sidebuttons[i].setBackground(darkPurple);
      } else {
      sidebuttons[i].setBackground(purple);
               
            }
        }
    }
    
    
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
         TeacherDashboard2 dashboard= new TeacherDashboard2();
                 dashboard.setVisible(true);
                });
    }
}

