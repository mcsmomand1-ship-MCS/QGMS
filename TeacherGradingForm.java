package qgms.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * QGMS - Teacher Grading Screen
 *
 * Manual grading screen for Short Answer and Descriptive questions.
 * MCQ answers are auto-marked by the system and are not shown here.
 *
 * Current version uses sample data. Database integration can replace
 * loadSampleData() and saveGrade() later without changing the UI.
 */
public class TeacherGradingForm extends JFrame {

    // =========================================================
    // QGMS COLORS
    // =========================================================
    private static final Color BLUE = new Color(76, 59, 198);      // Group A purple
    private static final Color BLUE_DARK = new Color(40, 39, 113); // Deep purple
    private static final Color BLUE_LIGHT = new Color(79, 61, 205); // Primary action
    private static final Color BG = new Color(244, 246, 251);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(225, 230, 239);
    private static final Color TEXT = new Color(36, 46, 66);
    private static final Color MUTED = new Color(120, 133, 155);
    private static final Color PENDING_BG = new Color(255, 244, 177);
    private static final Color PENDING_FG = new Color(169, 126, 0);
    private static final Color GRADED_BG = new Color(210, 247, 220);
    private static final Color GRADED_FG = new Color(35, 151, 77);
    private static final Color NAV_BUTTON = new Color(39, 110, 194);
    private static final Color NAV_ACTIVE = new Color(39, 38, 110);

    // =========================================================
    // DATA
    // =========================================================
    private final List<AnswerRecord> allAnswers = new ArrayList<>();
    private final List<AnswerRecord> visibleAnswers = new ArrayList<>();
    private AnswerRecord selectedAnswer;
    private int currentPage = 1;
    private static final int PAGE_SIZE = 5;

    // =========================================================
    // MAIN COMPONENTS
    // =========================================================
    private JPanel answerCardsContainer;
    private JLabel answerCountLabel;
    private JLabel listTitleLabel;
    private JTextField searchField;
    private JToggleButton pendingToggle;
    private JPanel paginationPanel;
    private JScrollPane answerListScroll;
    private JLabel profileNameLabel;
    private Runnable dashboardNavigation;
    private Runnable logoutNavigation;
    private final List<JButton> sidebarButtons = new ArrayList<>();
    private JPanel sidebarPanel, sidebarNavPanel, sidebarBrand;
    private JLabel brandNameLabel, brandSubtitleLabel, sidebarFooterLabel;
    private JPanel headerPanel, profileCard, profileNames;
    private JLabel headerTitleLabel, headerSubtitleLabel;
    private JPanel filterBarPanel, filterLeftPanel, filterRightPanel;
    private JLabel searchLabel;
    private JPanel centerContent, answerListPanel, detailsPanel, summaryPanel;
    private JPanel bottomButtonPanel, bottomRightPanel;
    private JButton backButton, nextAnswerButton;
    private JScrollPane mainScroll, detailsScroll;
    private JScrollPane questionAreaScroll, studentAreaScroll, commentAreaScroll;
    private int layoutMode = -1;
    private AWTEventListener clickAwayListener;

    private JLabel studentIdValue;
    private JLabel studentNameValue;
    private JLabel quizTitleValue;
    private JLabel questionTypeValue;
    private JLabel maximumMarksValue;
    private JLabel statusBadge;
    private JLabel marksRangeLabel;

    private JTextArea questionTextArea;
    private JTextArea studentAnswerArea;
    private JTextArea teacherCommentArea;
    private JTextField marksField;

    private JPanel statusCard;
    private JLabel statusCardTitle;
    private JLabel statusCardMessage;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================
    public TeacherGradingForm() {
        setTitle("QGMS - Teacher Grading");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        // Respect the usable display area; on smaller laptops the inner panels scroll.
        GraphicsConfiguration screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration();
        Rectangle screenBounds = screen.getBounds();
        Insets systemBars = Toolkit.getDefaultToolkit().getScreenInsets(screen);
        int usableWidth = Math.max(640, screenBounds.width - systemBars.left - systemBars.right - 18);
        int usableHeight = Math.max(480, screenBounds.height - systemBars.top - systemBars.bottom - 18);
        setSize(Math.min(1530, usableWidth), Math.min(910, usableHeight));
        setMinimumSize(new Dimension(Math.min(720, usableWidth), Math.min(510, usableHeight)));
        setLocationRelativeTo(null);

        initUI();
        installClickAwayFocusHandling();
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { scheduleResponsiveLayout(); }
        });
        loadSampleData();
        refreshAnswerList();
        clearDetails();
    }

    // =========================================================
    // UI ROOT
    // =========================================================
    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        root.add(createSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(BG);
        right.add(createHeader(), BorderLayout.NORTH);
        mainScroll = new JScrollPane(createMainContent(),
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.setBorder(null);
        mainScroll.getViewport().setBackground(BG);
        mainScroll.getVerticalScrollBar().setUnitIncrement(22);
        styleScrollBar(mainScroll);
        mainScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { scheduleResponsiveLayout(); }
        });
        right.add(mainScroll, BorderLayout.CENTER);

        root.add(right, BorderLayout.CENTER);
        SwingUtilities.invokeLater(this::updateResponsiveLayout);
    }

    // =========================================================
    // SIDEBAR - BASED ON PROVIDED DESIGN
    // =========================================================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebarPanel = sidebar;
        sidebar.setPreferredSize(new Dimension(242, 0));
        sidebar.setBackground(BLUE);

        // Brand matches the QGMS logo and spacing of the approved purple reference.
        JPanel brand = new JPanel();
        sidebarBrand = brand;
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(28, 12, 30, 12));

        JLabel q = new JLabel("Q", SwingConstants.CENTER);
        q.setFont(new Font("Segoe UI", Font.BOLD, 53));
        q.setForeground(Color.WHITE);
        q.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel qgms = new JLabel("QGMS", SwingConstants.CENTER);
        brandNameLabel = qgms;
        qgms.setFont(new Font("Segoe UI", Font.BOLD, 24));
        qgms.setForeground(Color.WHITE);
        qgms.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Quiz & Grade System", SwingConstants.CENTER);
        brandSubtitleLabel = subtitle;
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(224, 218, 255));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.add(q);
        brand.add(Box.createVerticalStrut(1));
        brand.add(qgms);
        brand.add(Box.createVerticalStrut(2));
        brand.add(subtitle);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        sidebarNavPanel = nav;
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(8, 17, 5, 17));
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        // Keep all original navigation entries; other screens belong to other groups.
        String[] names = { "Dashboard", "Quizzes", "Students", "Submissions",
                           "Grade Answers", "Reports", "Settings" };
        for (String name : names) {
            nav.add(createSidebarButton(name, "Grade Answers".equals(name)));
            nav.add(Box.createVerticalStrut(9));
        }
        JScrollPane navScroll = new JScrollPane(nav,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setBackground(BLUE);
        navScroll.setBorder(null);
        navScroll.setViewportBorder(null);
        navScroll.getVerticalScrollBar().setUnitIncrement(16);
        navScroll.setWheelScrollingEnabled(true);
        styleScrollBar(navScroll);
        sidebar.add(navScroll, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout(0, 12));
        foot.setOpaque(false);
        foot.setBorder(new EmptyBorder(7, 17, 19, 17));
        JLabel panelLabel = new JLabel("Teacher Panel", SwingConstants.CENTER);
        sidebarFooterLabel = panelLabel;
        panelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panelLabel.setForeground(new Color(224, 218, 255));
        foot.add(panelLabel, BorderLayout.NORTH);
        foot.add(createSidebarButton("Log Out", false), BorderLayout.SOUTH);
        sidebar.add(foot, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createSidebarButton(String text, boolean active) {
        JButton button = new RoundedNavButton(text, new NavigationIcon(text));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(14);
        button.putClientProperty("fullText", text);
        button.setToolTipText(text);
        sidebarButtons.add(button);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(206, 45));
        button.setMinimumSize(new Dimension(160, 45));
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(active ? NAV_ACTIVE : NAV_BUTTON);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(0, 16, 0, 10));
        button.addActionListener(e -> {
            if ("Grade Answers".equals(text)) return;
            if ("Dashboard".equals(text)) {
                handleBack();
            } else if ("Log Out".equals(text)) {
                handleLogOut();
            } else {
                info(text + " is not connected to this grading window.");
            }
        });
        return button;
    }

    /** Rounded navigation and action buttons that work across Windows look-and-feels. */
    private static class RoundedNavButton extends JButton {
        RoundedNavButton(String text, Icon icon) {
            super(text, icon);
            setContentAreaFilled(false);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D d = (Graphics2D) g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = getBackground();
            if (getModel().isRollover() && !"Grade Answers".equals(getClientProperty("fullText"))) {
                fill = fill.brighter();
            }
            d.setColor(fill);
            d.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
            d.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedActionButton extends JButton {
        RoundedActionButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D d = (Graphics2D) g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            d.setColor(isEnabled() ? getBackground() : new Color(237, 239, 245));
            d.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            d.dispose();
            super.paintComponent(g);
        }
    }

    private static class FlatToggleButton extends JToggleButton {
        FlatToggleButton(String text, boolean selected) {
            super(text, selected);
            setContentAreaFilled(false);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D d = (Graphics2D) g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            d.setColor(getBackground());
            d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            d.dispose();
            super.paintComponent(g);
        }
    }

    /** Draw clean icons in Java2D: avoids missing-font squares on Windows. */
    private static class NavigationIcon implements Icon {
        private final String type;
        NavigationIcon(String type) { this.type = type; }
        @Override public int getIconWidth() { return 19; }
        @Override public int getIconHeight() { return 19; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D d = (Graphics2D) g.create();
            d.translate(x, y);
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            d.setColor(Color.WHITE);
            d.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (type) {
                case "Dashboard":
                    for (int r = 0; r < 2; r++) for (int col = 0; col < 2; col++)
                        d.drawRoundRect(2 + col * 9, 2 + r * 9, 7, 7, 1, 1);
                    break;
                case "Quizzes":
                    d.drawOval(2, 2, 15, 15);
                    d.drawLine(9, 5, 9, 14); d.drawLine(5, 9, 14, 9); break;
                case "Students":
                    d.drawOval(7, 2, 5, 5); d.drawArc(3, 9, 13, 8, 0, 180); break;
                case "Submissions":
                    d.drawRoundRect(3, 2, 13, 15, 2, 2);
                    d.drawLine(6, 7, 13, 7); d.drawLine(6, 11, 13, 11); break;
                case "Grade Answers":
                    d.drawRoundRect(2, 2, 15, 15, 2, 2);
                    d.drawLine(5, 9, 8, 12); d.drawLine(8, 12, 14, 5); break;
                case "Reports":
                    d.drawLine(3, 15, 3, 9); d.drawLine(7, 15, 7, 4);
                    d.drawLine(11, 15, 11, 7); d.drawLine(15, 15, 15, 2); break;
                case "Settings":
                    d.drawOval(4, 4, 11, 11); d.drawOval(7, 7, 5, 5);
                    d.drawLine(9, 1, 9, 4); d.drawLine(9, 15, 9, 18);
                    d.drawLine(1, 9, 4, 9); d.drawLine(15, 9, 18, 9); break;
                default: // Log Out
                    d.drawLine(3, 3, 3, 16); d.drawLine(3, 3, 10, 3);
                    d.drawLine(3, 16, 10, 16); d.drawLine(8, 9, 17, 9);
                    d.drawLine(13, 5, 17, 9); d.drawLine(13, 13, 17, 9);
            }
            d.dispose();
        }
    }

    // =========================================================
    // TOP HEADER
    // =========================================================

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        headerPanel = header;
        header.setPreferredSize(new Dimension(0, 126));
        header.setBackground(BLUE);
        header.setBorder(new EmptyBorder(16, 34, 16, 33));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Teacher Grading");
        headerTitleLabel = title;
        title.setFont(new Font("Segoe UI", Font.BOLD, 31));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Review and grade student answers");
        headerSubtitleLabel = sub;
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(229, 226, 255));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(Box.createVerticalGlue());
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);
        titles.add(Box.createVerticalGlue());
        header.add(titles, BorderLayout.WEST);

        JPanel user = new JPanel(new BorderLayout(14, 0));
        profileCard = user;
        user.setBackground(Color.WHITE);
        user.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(12, Color.WHITE),
                new EmptyBorder(9, 15, 9, 16)));
        user.setPreferredSize(new Dimension(272, 74));

        JLabel avatar = new JLabel(new AvatarIcon());
        user.add(avatar, BorderLayout.WEST);
        JPanel userName = new JPanel();
        profileNames = userName;
        userName.setOpaque(false);
        userName.setLayout(new BoxLayout(userName, BoxLayout.Y_AXIS));
        profileNameLabel = new JLabel("Hamid Momand");  // Sample teacher until login integration.
        JLabel name = profileNameLabel;
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(TEXT);
        JLabel role = new JLabel("Teacher");
        role.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        role.setForeground(MUTED);
        userName.add(Box.createVerticalGlue());
        userName.add(name);
        userName.add(Box.createVerticalStrut(3));
        userName.add(role);
        userName.add(Box.createVerticalGlue());
        user.add(userName, BorderLayout.CENTER);
        JLabel downArrow = new JLabel("▼", SwingConstants.CENTER);
        downArrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        downArrow.setForeground(BLUE_DARK);
        user.add(downArrow, BorderLayout.EAST);

        final JPopupMenu profileMenu = createProfileMenu();
        profileMenu.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                downArrow.setText("▲");
            }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                downArrow.setText("▼");
            }
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                downArrow.setText("▼");
            }
        });
        Runnable toggleMenu = () -> {
            if (profileMenu.isVisible()) {
                profileMenu.setVisible(false);
            } else {
                profileMenu.show(user, 0, user.getHeight() + 3);
            }
        };
        MouseAdapter profileClick = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                user.requestFocusInWindow();
                toggleMenu.run();
            }
        };
        attachProfileClick(user, profileClick);
        user.setFocusable(true);
        user.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "openProfileMenu");
        user.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "openProfileMenu");
        user.getActionMap().put("openProfileMenu", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { toggleMenu.run(); }
        });
        user.setToolTipText("Open teacher account menu");
        JPanel userAlign = new JPanel(new GridBagLayout());
        userAlign.setOpaque(false);
        userAlign.add(user);
        header.add(userAlign, BorderLayout.EAST);
        return header;
    }

    private void attachProfileClick(Component component, MouseAdapter listener) {
        component.addMouseListener(listener);
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                attachProfileClick(child, listener);
            }
        }
    }

    private JPopupMenu createProfileMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, BORDER), new EmptyBorder(6, 5, 6, 5)));
        menu.setBackground(Color.WHITE);
        addProfileMenuItem(menu, "My Profile", () -> JOptionPane.showMessageDialog(
                this, "Name: " + profileNameLabel.getText() + "\nRole: Teacher\nSystem: QGMS",
                "Teacher Profile", JOptionPane.INFORMATION_MESSAGE));
        menu.addSeparator();
        addProfileMenuItem(menu, "Pending Answers Only", () -> setPendingFilter(true));
        addProfileMenuItem(menu, "Show All Manual Answers", () -> setPendingFilter(false));
        menu.addSeparator();
        addProfileMenuItem(menu, "Log Out", () -> handleLogOut());
        Dimension naturalSize = menu.getPreferredSize();
        menu.setPreferredSize(new Dimension(272, naturalSize.height));
        return menu;
    }

    private void addProfileMenuItem(JPopupMenu menu, String title, Runnable action) {
        JMenuItem item = new JMenuItem(title);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setForeground(TEXT);
        item.setBackground(Color.WHITE);
        item.setOpaque(true);
        item.setBorder(new EmptyBorder(10, 15, 10, 10));
        item.addActionListener(e -> action.run());
        menu.add(item);
    }

    /** A name from the real login session can be injected later, without changing the UI. */
    public void setTeacherName(String teacherName) {
        if (teacherName != null && !teacherName.trim().isEmpty()) {
            profileNameLabel.setText(teacherName.trim());
        }
    }

    // Optional callbacks let the other QGMS groups connect the existing screens later.
    public void setDashboardNavigation(Runnable navigation) { dashboardNavigation = navigation; }
    public void setLogoutNavigation(Runnable navigation) { logoutNavigation = navigation; }

    private void handleLogOut() {
        if (!confirmDiscardChanges()) return;
        int result = JOptionPane.showConfirmDialog(this,
                "Close Teacher Grading?",
                "Log Out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            dispose();
            if (logoutNavigation != null) SwingUtilities.invokeLater(logoutNavigation);
        }
    }

    private void setPendingFilter(boolean enabled) {
        if (pendingToggle.isSelected() == enabled) return;
        if (!confirmDiscardChanges()) return;
        pendingToggle.setSelected(enabled);
        pendingToggle.setText(enabled ? "ON" : "OFF");
        pendingToggle.setBackground(enabled ? BLUE_LIGHT : new Color(165, 171, 187));
        currentPage = 1;
        refreshAnswerList();
        clearDetails();
    }

    private static class AvatarIcon implements Icon {
        @Override public int getIconWidth() { return 48; }
        @Override public int getIconHeight() { return 48; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D d = (Graphics2D) g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            d.setColor(new Color(239, 238, 250));
            d.fillOval(x, y, 48, 48);
            d.setColor(new Color(42, 45, 111));
            d.fillOval(x + 19, y + 10, 11, 11);
            d.fillRoundRect(x + 12, y + 24, 25, 17, 11, 11);
            d.dispose();
        }
    }

    // =========================================================
    // MAIN CONTENT
    // =========================================================

    private JPanel createMainContent() {
        ResponsiveMainPanel main = new ResponsiveMainPanel();
        main.setLayout(new BorderLayout(0, 16));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(17, 24, 16, 24));

        JPanel top = new JPanel(new BorderLayout(0, 13));
        top.setOpaque(false);
        JLabel breadcrumb = new JLabel("Dashboard  >  Teacher Grading");
        breadcrumb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        breadcrumb.setForeground(MUTED);
        top.add(breadcrumb, BorderLayout.NORTH);
        top.add(createFilterBar(), BorderLayout.CENTER);
        main.add(top, BorderLayout.NORTH);

        centerContent = new JPanel(new BorderLayout(17, 0));
        centerContent.setOpaque(false);
        answerListPanel = createAnswerListPanel();
        detailsPanel = createDetailsPanel();
        centerContent.add(answerListPanel, BorderLayout.WEST);
        centerContent.add(detailsPanel, BorderLayout.CENTER);
        main.add(centerContent, BorderLayout.CENTER);
        return main;
    }

    /** Only layout and scroll behaviour are responsive; desktop colours and design stay intact. */
    private static class ResponsiveMainPanel extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 22; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return Math.max(70, r.height - 36);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport
                    && getPreferredSize().height <= getParent().getHeight();
        }
    }

    /** Reflow at small sizes without rebuilding data or resetting user input. */
    private void scheduleResponsiveLayout() {
        SwingUtilities.invokeLater(this::updateResponsiveLayout);
    }

    private void updateResponsiveLayout() {
        if (mainScroll == null || centerContent == null || !isDisplayable()) return;
        int windowWidth = getWidth();
        boolean sidebarCompact = windowWidth < 950;
        int sidebarWidth = sidebarCompact ? 72 : 242;
        if (sidebarPanel.getPreferredSize().width != sidebarWidth) {
            sidebarPanel.setPreferredSize(new Dimension(sidebarWidth, 0));
            sidebarNavPanel.setBorder(new EmptyBorder(8, sidebarCompact ? 12 : 17, 5,
                    sidebarCompact ? 12 : 17));
            sidebarBrand.setBorder(new EmptyBorder(sidebarCompact ? 8 : 28, 0,
                    sidebarCompact ? 12 : 30, 0));
            brandNameLabel.setVisible(!sidebarCompact);
            brandSubtitleLabel.setVisible(!sidebarCompact);
            sidebarFooterLabel.setVisible(!sidebarCompact);
            for (JButton button : sidebarButtons) {
                String full = String.valueOf(button.getClientProperty("fullText"));
                button.setText(sidebarCompact ? "" : full);
                button.setHorizontalAlignment(sidebarCompact ? SwingConstants.CENTER : SwingConstants.LEFT);
                button.setIconTextGap(sidebarCompact ? 0 : 14);
                button.setBorder(new EmptyBorder(0, sidebarCompact ? 0 : 16, 0,
                        sidebarCompact ? 0 : 10));
                button.setPreferredSize(new Dimension(sidebarCompact ? 48 : 206, 45));
                button.setMinimumSize(new Dimension(sidebarCompact ? 48 : 160, 45));
            }
            sidebarPanel.revalidate();
        }

        int width = mainScroll.getViewport().getWidth();
        if (width <= 0) return;
        boolean stackMain = width < 990;
        boolean stackFilter = width < 780;
        boolean smallHeader = width < 680;
        boolean tinyHeader = width < 470;
        int newMode = (stackMain ? 1 : 0) | (stackFilter ? 2 : 0)
                | (smallHeader ? 4 : 0) | (tinyHeader ? 8 : 0);
        if (layoutMode != newMode) {
            centerContent.removeAll();
            if (stackMain) {
                centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));
                answerListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                detailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                answerListPanel.setPreferredSize(new Dimension(0, 320));
                answerListPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
                // Allow the complete details form to expand, so a compact window needs
                // just the main vertical scroll instead of two competing scrollbars.
                detailsPanel.setPreferredSize(new Dimension(0, innerDetailsHeight(width)));
                detailsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
                centerContent.add(answerListPanel);
                centerContent.add(Box.createVerticalStrut(16));
                centerContent.add(detailsPanel);
            } else {
                centerContent.setLayout(new BorderLayout(17, 0));
                answerListPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
                answerListPanel.setPreferredSize(new Dimension(385, 0));
                detailsPanel.setPreferredSize(null);
                centerContent.add(answerListPanel, BorderLayout.WEST);
                centerContent.add(detailsPanel, BorderLayout.CENTER);
            }

            filterBarPanel.removeAll();
            if (stackFilter) {
                filterBarPanel.setLayout(new GridLayout(2, 1, 0, 2));
                ((FlowLayout) filterRightPanel.getLayout()).setAlignment(FlowLayout.LEFT);
                filterBarPanel.setPreferredSize(new Dimension(0, 113));
                filterBarPanel.add(filterLeftPanel);
                filterBarPanel.add(filterRightPanel);
            } else {
                filterBarPanel.setLayout(new BorderLayout(10, 0));
                ((FlowLayout) filterRightPanel.getLayout()).setAlignment(FlowLayout.RIGHT);
                filterBarPanel.setPreferredSize(new Dimension(0, 72));
                filterBarPanel.add(filterLeftPanel, BorderLayout.WEST);
                filterBarPanel.add(filterRightPanel, BorderLayout.EAST);
            }
            headerPanel.setBorder(new EmptyBorder(16, smallHeader ? 16 : 34, 16,
                    smallHeader ? 16 : 33));
            headerTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, smallHeader ? 22 : 31));
            headerSubtitleLabel.setVisible(!smallHeader);
            profileNames.setVisible(!tinyHeader);
            profileCard.setPreferredSize(new Dimension(tinyHeader ? 85 : smallHeader ? 215 : 272, 74));
            layoutMode = newMode;
        }

        int innerWidth = Math.max(280, width - 48);
        if (stackMain) {
            int height = innerDetailsHeight(width);
            if (detailsPanel.getPreferredSize().height != height) {
                detailsPanel.setPreferredSize(new Dimension(0, height));
            }
        }
        if (!stackMain) {
            int leftWidth = Math.max(300, Math.min(385, Math.round(innerWidth * 0.32f)));
            if (answerListPanel.getPreferredSize().width != leftWidth) {
                answerListPanel.setPreferredSize(new Dimension(leftWidth, 0));
            }
        }
        searchField.setPreferredSize(new Dimension(stackFilter
                ? Math.max(155, Math.min(285, innerWidth - 210)) : 285, 36));
        // A 2-column summary and compact buttons avoid text being cut on narrow windows.
        int detailWidth = stackMain ? innerWidth : innerWidth - answerListPanel.getPreferredSize().width - 17;
        int summaryColumns = detailWidth < 500 ? 1 : detailWidth < 800 ? 2 : 3;
        int currentColumns = ((GridLayout) summaryPanel.getLayout()).getColumns();
        if (currentColumns != summaryColumns) {
            summaryPanel.setLayout(new GridLayout(0, summaryColumns, 13, 12));
        }
        boolean compactBottom = detailWidth < 560;
        boolean wasCompact = bottomButtonPanel.getLayout() instanceof GridLayout;
        if (compactBottom != wasCompact) {
            bottomButtonPanel.removeAll();
            if (compactBottom) {
                bottomButtonPanel.setLayout(new GridLayout(2, 1, 0, 8));
                bottomButtonPanel.add(backButton);
                bottomButtonPanel.add(bottomRightPanel);
            } else {
                bottomButtonPanel.setLayout(new BorderLayout());
                bottomButtonPanel.add(backButton, BorderLayout.WEST);
                bottomButtonPanel.add(bottomRightPanel, BorderLayout.EAST);
            }
        }
        centerContent.revalidate();
        filterBarPanel.revalidate();
        summaryPanel.revalidate();
        bottomButtonPanel.revalidate();
        mainScroll.getViewport().revalidate();
        mainScroll.getViewport().repaint();
    }

    /** Enough vertical room for summary, answer fields, remarks, and marks in stacked view. */
    private int innerDetailsHeight(int availableWidth) {
        return availableWidth < 570 ? 1190 : 1010;
    }

    /** Clicking empty parts of the window really releases field focus, so hints return. */
    private void installClickAwayFocusHandling() {
        clickAwayListener = event -> {
            if (!(event instanceof MouseEvent)) return;
            MouseEvent mouse = (MouseEvent) event;
            if (mouse.getID() != MouseEvent.MOUSE_PRESSED) return;
            if (!(mouse.getSource() instanceof Component)) return;
            Component clicked = (Component) mouse.getSource();
            if (!SwingUtilities.isDescendingFrom(clicked, getContentPane())) return;
            if (clicked instanceof JTextComponent) return;
            SwingUtilities.invokeLater(() -> {
                Component focused = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (focused instanceof JTextComponent &&
                        SwingUtilities.isDescendingFrom(focused, getContentPane())) {
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().clearGlobalFocusOwner();
                }
            });
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(clickAwayListener, AWTEvent.MOUSE_EVENT_MASK);
    }

    @Override public void dispose() {
        if (clickAwayListener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(clickAwayListener);
            clickAwayListener = null;
        }
        super.dispose();
    }

    // =========================================================
    // FILTER / SEARCH BAR
    // =========================================================
    private JPanel createFilterBar() {
        JPanel panel = roundedPanel(CARD, 14);
        filterBarPanel = panel;
        panel.setLayout(new BorderLayout(10, 0));
        panel.setBorder(new EmptyBorder(13, 18, 13, 18));
        panel.setPreferredSize(new Dimension(0, 72));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 11, 5));
        filterLeftPanel = left;
        left.setOpaque(false);
        JLabel filterLabel = new JLabel("Pending answers only");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(TEXT);
        pendingToggle = new FlatToggleButton("ON", true);
        pendingToggle.setPreferredSize(new Dimension(65, 32));
        pendingToggle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pendingToggle.setFocusPainted(false);
        pendingToggle.setForeground(Color.WHITE);
        pendingToggle.setBackground(BLUE_LIGHT);
        pendingToggle.setOpaque(false);
        pendingToggle.setBorder(new RoundedBorder(8, BLUE_LIGHT));
        pendingToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pendingToggle.addActionListener(e -> {
            boolean enabled = pendingToggle.isSelected();
            if (!confirmDiscardChanges()) {
                pendingToggle.setSelected(!enabled);
                return;
            }
            pendingToggle.setText(enabled ? "ON" : "OFF");
            pendingToggle.setBackground(enabled ? BLUE_LIGHT : new Color(165, 171, 187));
            currentPage = 1;
            refreshAnswerList();
            clearDetails();
        });
        left.add(filterLabel);
        left.add(pendingToggle);
        panel.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 5));
        filterRightPanel = right;
        right.setOpaque(false);
        searchLabel = new JLabel("Search by Student ID");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchLabel.setForeground(TEXT);
        searchField = new HintTextField("Enter student ID...");
        searchField.setPreferredSize(new Dimension(285, 36));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setToolTipText("Enter Student ID");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, BORDER), new EmptyBorder(5, 11, 5, 11)));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                currentPage = 1;
                refreshAnswerList();
                // Do not discard a teacher's unsaved marks or comment while typing a search.
                if (selectedAnswer != null && !visibleAnswers.contains(selectedAnswer)
                        && !hasUnsavedChanges()) {
                    SwingUtilities.invokeLater(() -> {
                        if (selectedAnswer != null && !visibleAnswers.contains(selectedAnswer)
                                && !hasUnsavedChanges()) clearDetails();
                    });
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });
        right.add(searchLabel);
        right.add(searchField);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    // =========================================================
    // ANSWER LIST
    // =========================================================

    private JPanel createAnswerListPanel() {
        JPanel panel = roundedPanel(CARD, 14);
        panel.setPreferredSize(new Dimension(385, 0));
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(17, 16, 12, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleGroup.setOpaque(false);

        listTitleLabel = new JLabel("Pending Answers");
        listTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        listTitleLabel.setForeground(TEXT);

        answerCountLabel = createPill("0", new Color(236, 241, 249), TEXT);
        titleGroup.add(listTitleLabel);
        titleGroup.add(answerCountLabel);

        JButton refresh = createSmallButton("Refresh");
        refresh.addActionListener(e -> handleRefresh());

        top.add(titleGroup, BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        answerCardsContainer = new WidthTrackingPanel();
        answerCardsContainer.setOpaque(false);
        answerCardsContainer.setLayout(new BoxLayout(answerCardsContainer, BoxLayout.Y_AXIS));

        answerListScroll = new JScrollPane(answerCardsContainer,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        answerListScroll.setBorder(null);
        answerListScroll.getVerticalScrollBar().setUnitIncrement(16);
        styleScrollBar(answerListScroll);
        answerListScroll.getViewport().setBackground(CARD);
        installScrollChaining(answerListScroll, () -> mainScroll);
        panel.add(answerListScroll, BorderLayout.CENTER);

        paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        paginationPanel.setOpaque(false);
        panel.add(paginationPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAnswerCard(AnswerRecord answer) {
        JPanel card = roundedPanel(CARD, 10);
        card.setLayout(new BorderLayout(8, 5));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 109));
        card.setPreferredSize(new Dimension(265, 101));
        card.setBorder(new EmptyBorder(13, 13, 11, 13));

        boolean selected = answer == selectedAnswer;
        card.setBackground(selected ? new Color(245, 242, 255) : CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, selected ? BLUE_LIGHT : BORDER),
                new EmptyBorder(12, 12, 10, 12)
        ));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel id = new JLabel(answer.studentId);
        id.setFont(new Font("Segoe UI", Font.BOLD, 12));
        id.setForeground(TEXT);

        JLabel name = new JLabel(answer.studentName);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        name.setForeground(TEXT);

        JLabel quiz = new JLabel(answer.quizTitle);
        quiz.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        quiz.setForeground(MUTED);

        info.add(id);
        info.add(Box.createVerticalStrut(3));
        info.add(name);
        info.add(Box.createVerticalStrut(7));
        info.add(quiz);

        JLabel status = createStatusPill(answer.status);
        JPanel statusWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        statusWrap.setOpaque(false);
        statusWrap.add(status);

        card.add(info, BorderLayout.CENTER);
        card.add(statusWrap, BorderLayout.EAST);

        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectAnswer(answer);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (selectedAnswer != answer) {
                    card.setBackground(new Color(248, 246, 255));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (selectedAnswer != answer) {
                    card.setBackground(CARD);
                }
            }
        };

        card.addMouseListener(click);
        info.addMouseListener(click);
        statusWrap.addMouseListener(click);
        id.addMouseListener(click);
        name.addMouseListener(click);
        quiz.addMouseListener(click);
        status.addMouseListener(click);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return card;
    }

    // =========================================================
    // DETAILS / GRADING PANEL
    // =========================================================
    private JPanel createDetailsPanel() {
        JPanel outer = roundedPanel(CARD, 14);
        outer.setLayout(new BorderLayout(0, 10));
        outer.setBorder(new EmptyBorder(18, 19, 14, 19));
        outer.add(createStudentSummary(), BorderLayout.NORTH);

        WidthTrackingPanel body = new WidthTrackingPanel();
        body.setBackground(CARD);
        JPanel answers = createAnswerDetailsColumn();
        JPanel marks = createMarksColumn();
        // At smaller widths the marks/status section moves beneath the text areas.
        // A vertical scrollbar reveals all sections without chopping off any field.
        final boolean[] stacked = {false};
        Runnable setTwoColumns = () -> {
            body.removeAll();
            body.setLayout(new BorderLayout(19, 12));
            body.add(answers, BorderLayout.CENTER);
            body.add(marks, BorderLayout.EAST);
            stacked[0] = false;
            body.revalidate();
            body.repaint();
        };
        setTwoColumns.run();
        detailsScroll = new JScrollPane(body,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        detailsScroll.setBorder(null);
        detailsScroll.setOpaque(false);
        detailsScroll.getViewport().setBackground(CARD);
        detailsScroll.getVerticalScrollBar().setUnitIncrement(18);
        styleScrollBar(detailsScroll);
        installScrollChaining(detailsScroll, () -> mainScroll);
        installScrollChaining(questionAreaScroll, () -> detailsScroll);
        installScrollChaining(studentAreaScroll, () -> detailsScroll);
        installScrollChaining(commentAreaScroll, () -> detailsScroll);
        detailsScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                boolean needStack = detailsScroll.getViewport().getWidth() < 745;
                if (needStack == stacked[0]) return;
                body.removeAll();
                if (needStack) {
                    body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
                    answers.setAlignmentX(Component.LEFT_ALIGNMENT);
                    marks.setAlignmentX(Component.LEFT_ALIGNMENT);
                    body.add(answers);
                    body.add(Box.createVerticalStrut(18));
                    body.add(marks);
                } else {
                    body.setLayout(new BorderLayout(19, 12));
                    body.add(answers, BorderLayout.CENTER);
                    body.add(marks, BorderLayout.EAST);
                }
                stacked[0] = needStack;
                body.revalidate();
                body.repaint();
                detailsScroll.revalidate();
            }
        });
        outer.add(detailsScroll, BorderLayout.CENTER);
        outer.add(createBottomButtons(), BorderLayout.SOUTH);
        return outer;
    }

    /** Scroll vertically, but always fit the available width (no hidden columns). */
    private static class WidthTrackingPanel extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) { return Math.max(60, visibleRect.height - 30); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private JPanel createStudentSummary() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 13, 12));
        summaryPanel = panel;
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(0, 4, 14, 4)));

        studentIdValue = new JLabel("-");
        studentNameValue = new JLabel("-");
        quizTitleValue = new JLabel("-");
        questionTypeValue = new JLabel("-");
        statusBadge = createPill("No Selection", new Color(235, 239, 245), MUTED);

        panel.add(createInfoCell("Student ID", studentIdValue));
        panel.add(createInfoCell("Student Name", studentNameValue));
        panel.add(createInfoCell("Quiz Title", quizTitleValue));
        panel.add(createInfoCell("Question Type", questionTypeValue));
        panel.add(createInfoCell("Status", statusBadge));

        JLabel blank = new JLabel("");
        panel.add(blank);
        return panel;
    }

    private JPanel createInfoCell(String title, JComponent value) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.setForeground(MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (value instanceof JLabel) {
            JLabel label = (JLabel) value;
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(TEXT);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(value);
        return p;
    }

    private JPanel createAnswerDetailsColumn() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(sectionLabel("Question Text"));
        panel.add(Box.createVerticalStrut(5));
        questionTextArea = readOnlyArea(3);
        JScrollPane questionScroll = areaScroll(questionTextArea, 80);
        questionAreaScroll = questionScroll;
        panel.add(questionScroll);

        panel.add(Box.createVerticalStrut(12));
        panel.add(sectionLabel("Student Answer"));
        panel.add(Box.createVerticalStrut(5));
        studentAnswerArea = readOnlyArea(5);
        JScrollPane answerScroll = areaScroll(studentAnswerArea, 108);
        studentAreaScroll = answerScroll;
        panel.add(answerScroll);

        panel.add(Box.createVerticalStrut(12));
        panel.add(sectionLabel("Teacher Comment  (optional)"));
        panel.add(Box.createVerticalStrut(5));
        teacherCommentArea = new HintTextArea("Write an optional comment for the student...");
        teacherCommentArea.setLineWrap(true);
        teacherCommentArea.setWrapStyleWord(true);
        teacherCommentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        teacherCommentArea.setForeground(TEXT);
        teacherCommentArea.setBackground(Color.WHITE);
        teacherCommentArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane commentScroll = areaScroll(teacherCommentArea, 95);
        commentAreaScroll = commentScroll;
        panel.add(commentScroll);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createMarksColumn() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(184, 332));
        panel.setMaximumSize(new Dimension(184, 332));
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel maxTitle = sectionLabel("Maximum Marks");
        maximumMarksValue = new JLabel("-");
        maximumMarksValue.setFont(new Font("Segoe UI", Font.BOLD, 19));
        maximumMarksValue.setForeground(TEXT);
        maximumMarksValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(maxTitle);
        panel.add(Box.createVerticalStrut(7));
        panel.add(maximumMarksValue);
        panel.add(Box.createVerticalStrut(21));

        JLabel marksTitle = sectionLabel("Marks Given");
        panel.add(marksTitle);
        panel.add(Box.createVerticalStrut(7));
        marksField = new HintTextField("Enter marks...");
        marksField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        marksField.setPreferredSize(new Dimension(170, 38));
        marksField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        marksField.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(9, BORDER), new EmptyBorder(6, 10, 6, 10)));
        panel.add(marksField);
        panel.add(Box.createVerticalStrut(5));
        marksRangeLabel = new JLabel("0 - 0");
        marksRangeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        marksRangeLabel.setForeground(MUTED);
        marksRangeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(marksRangeLabel);
        panel.add(Box.createVerticalStrut(20));

        statusCard = roundedPanel(PENDING_BG, 10);
        statusCard.setMaximumSize(new Dimension(184, 128));
        statusCard.setPreferredSize(new Dimension(184, 128));
        statusCard.setLayout(new BoxLayout(statusCard, BoxLayout.Y_AXIS));
        statusCard.setBorder(new EmptyBorder(13, 12, 10, 12));
        statusCardTitle = new JLabel("Pending");
        statusCardTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusCardTitle.setForeground(PENDING_FG);
        statusCardTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusCardMessage = new JLabel("<html>This answer is waiting<br>for manual grading.</html>");
        statusCardMessage.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusCardMessage.setForeground(PENDING_FG);
        statusCardMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusCard.add(statusCardTitle);
        statusCard.add(Box.createVerticalStrut(8));
        statusCard.add(statusCardMessage);
        panel.add(statusCard);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createBottomButtons() {
        JPanel panel = new JPanel(new BorderLayout());
        bottomButtonPanel = panel;
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(13, 0, 0, 0)));

        JButton back = createSecondaryButton("← Back", 109);
        backButton = back;
        back.addActionListener(e -> handleBack());
        panel.add(back, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomRightPanel = right;
        right.setOpaque(false);

        JButton next = createSecondaryButton("Next Answer  →", 139);
        nextAnswerButton = next;
        next.addActionListener(e -> selectNextPendingAnswer());

        JButton save = createPrimaryButton("Save Grade", 138);
        save.addActionListener(e -> saveGrade());

        right.add(next);
        right.add(save);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    // =========================================================
    // DATA + FILTERING
    // =========================================================
    private void loadSampleData() {
        allAnswers.clear();

        allAnswers.add(new AnswerRecord(
                1, "STU03745", "Ahmad", "Short Answer Quiz",
                "Explain the importance of Object-Oriented Programming in software development.",
                "Short Answer",
                "Object-Oriented Programming is important because it helps in organizing code using classes and objects. It improves reusability, maintainability and makes large software systems easier to manage.",
                10, null, "", "Pending"));

        allAnswers.add(new AnswerRecord(
                2, "STU02114", "Fatima", "Java Fundamentals Quiz",
                "What is inheritance in Java? Explain briefly.",
                "Short Answer",
                "Inheritance allows one class to use the fields and methods of another class, helping developers reuse code.",
                5, 4.0, "Good answer.", "Graded"));

        allAnswers.add(new AnswerRecord(
                3, "STU04581", "Zahra", "Database Concepts",
                "Explain why database normalization is important.",
                "Descriptive",
                "Normalization reduces unnecessary duplication, improves consistency and divides data into related tables.",
                10, null, "", "Pending"));

        allAnswers.add(new AnswerRecord(
                4, "STU05892", "Omid", "Software Engineering Quiz",
                "Describe the main stages of the Software Development Life Cycle.",
                "Descriptive",
                "The stages include planning, requirements analysis, design, implementation, testing, deployment and maintenance.",
                15, null, "", "Pending"));

        allAnswers.add(new AnswerRecord(
                5, "STU06333", "Maryam", "OOP Concepts",
                "Explain polymorphism with a simple example.",
                "Short Answer",
                "Polymorphism means the same method name can behave differently depending on the object or implementation.",
                10, 8.0, "Clear explanation.", "Graded"));

        allAnswers.add(new AnswerRecord(
                6, "STU07121", "Sami", "Programming Basics",
                "Describe the difference between a compiler and an interpreter.",
                "Descriptive",
                "A compiler translates the whole program before execution while an interpreter translates and executes instructions step by step.",
                8, null, "", "Pending"));

        // Additional realistic sample submissions make multiple pages testable.
        // These are illustrative, not records from the actual QGMS database.
        allAnswers.add(new AnswerRecord(8, "STU08230", "Amina", "Java Fundamentals Quiz",
                "What is encapsulation, and why is it useful in Java?", "Short Answer",
                "Encapsulation groups fields and methods in one class. Private fields and public methods protect the data and make the program easier to update.",
                10, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(9, "STU08341", "Farid", "Networking Quiz",
                "Explain how TCP differs from UDP.", "Descriptive",
                "TCP provides reliable ordered delivery and resends lost data. UDP sends packets without guaranteeing delivery and is often used for real-time traffic.",
                15, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(10, "STU08452", "Laila", "Database Concepts",
                "What is a primary key in a database table?", "Short Answer",
                "A primary key uniquely identifies each record in the table. It must not contain duplicates or null values.",
                5, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(11, "STU08563", "Sahar", "Software Engineering Quiz",
                "Describe two benefits of software testing.", "Short Answer",
                "Testing helps detect defects before release and checks that the software behaves as users expect.",
                8, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(12, "STU08674", "Naveed", "Java OOP Concepts",
                "Explain method overriding using an example.", "Descriptive",
                "A child class can provide its own version of a method it inherits. For example, Dog can override Animal.makeSound to return bark.",
                10, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(13, "STU08785", "Nadia", "HTML Basics Quiz",
                "What is the purpose of the HTML form element?", "Short Answer",
                "A form groups input fields, labels, and buttons so users can submit information to a server.",
                5, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(14, "STU08896", "Hussain", "Data Structure Quiz",
                "Compare an ArrayList and a linked list.", "Descriptive",
                "An ArrayList stores elements using a resizable array and allows quick index access. A linked list connects nodes and can add or remove nodes without shifting many elements.",
                15, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(15, "STU09017", "Zubair", "Database Concepts",
                "Why are foreign keys important?", "Short Answer",
                "Foreign keys connect related tables and help maintain referential integrity.",
                10, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(16, "STU09128", "Mina", "Networking Quiz",
                "Explain the role of a router in a network.", "Descriptive",
                "A router forwards packets between different networks using IP addresses and routing rules.",
                10, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(17, "STU09239", "Jawad", "Programming Basics",
                "What is the difference between a for loop and a while loop?", "Short Answer",
                "Both repeat code. A for loop is commonly used when the number of iterations is known, while a while loop uses a condition.",
                8, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(18, "STU09340", "Maryam", "Java Fundamentals Quiz",
                "Describe the use of exceptions in Java programs.", "Descriptive",
                "Exceptions represent problems that occur while running code. try and catch blocks can handle them, while finally is useful for cleanup.",
                12, null, "", "Pending"));
        allAnswers.add(new AnswerRecord(19, "STU09451", "Hamza", "Software Engineering Quiz",
                "What is the purpose of version control?", "Short Answer",
                "Version control tracks changes and allows developers to collaborate, review history, and restore older versions.",
                5, null, "", "Pending"));

        // Example MCQ record deliberately included in the raw sample list.
        // It will NOT appear on this screen because MCQ must be auto-marked.
        allAnswers.add(new AnswerRecord(
                7, "STU09999", "Example Student", "MCQ Demo Quiz",
                "Which keyword is used to inherit a class in Java?",
                "MCQ", "extends", 1, 1.0, "Auto-marked by system.", "Graded"));
    }

    private boolean isManualGradingType(AnswerRecord answer) {
        return "Short Answer".equalsIgnoreCase(answer.questionType)
                || "Descriptive".equalsIgnoreCase(answer.questionType);
    }

    private void refreshAnswerList() {
        visibleAnswers.clear();
        String search = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        boolean pendingOnly = pendingToggle == null || pendingToggle.isSelected();

        for (AnswerRecord answer : allAnswers) {
            if (!isManualGradingType(answer)) {
                continue;
            }
            if (pendingOnly && !"Pending".equalsIgnoreCase(answer.status)) {
                continue;
            }
            if (!search.isEmpty() && !answer.studentId.toLowerCase().contains(search)) {
                continue;
            }
            visibleAnswers.add(answer);
        }

        int totalPages = Math.max(1, (int) Math.ceil(visibleAnswers.size() / (double) PAGE_SIZE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }
        if (currentPage < 1) {
            currentPage = 1;
        }

        answerCountLabel.setText(String.valueOf(visibleAnswers.size()));
        listTitleLabel.setText(pendingOnly ? "Pending Answers" : "Manual Answers");
        renderCurrentPage();
        renderPagination();
        updateNextAnswerState();
    }

    private void renderCurrentPage() {
        answerCardsContainer.removeAll();

        if (visibleAnswers.isEmpty()) {
            JLabel empty = new JLabel("No answers found", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            empty.setForeground(MUTED);
            empty.setBorder(new EmptyBorder(30, 10, 30, 10));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            answerCardsContainer.add(empty);
        } else {
            int start = (currentPage - 1) * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, visibleAnswers.size());
            for (int i = start; i < end; i++) {
                answerCardsContainer.add(createAnswerCard(visibleAnswers.get(i)));
                answerCardsContainer.add(Box.createVerticalStrut(8));
            }
        }

        answerCardsContainer.revalidate();
        answerCardsContainer.repaint();
    }

    private void selectAnswer(AnswerRecord answer) {
        if (answer == selectedAnswer) return;
        if (!confirmDiscardChanges()) return;
        selectedAnswer = answer;
        showSelectedAnswer();
        renderCurrentPage();
        updateNextAnswerState();
        if (detailsScroll != null) {
            SwingUtilities.invokeLater(() -> detailsScroll.getVerticalScrollBar().setValue(0));
        }
    }

    private boolean hasUnsavedChanges() {
        if (selectedAnswer == null) return false;
        String shownMarks = marksField.getText().trim();
        String savedMarks = selectedAnswer.marksGiven == null ? "" : formatNumber(selectedAnswer.marksGiven);
        String shownComment = teacherCommentArea.getText().trim();
        String savedComment = selectedAnswer.teacherComment == null ? "" : selectedAnswer.teacherComment;
        return !shownMarks.equals(savedMarks) || !shownComment.equals(savedComment);
    }

    private boolean confirmDiscardChanges() {
        return !hasUnsavedChanges() || JOptionPane.showConfirmDialog(this,
                "You have unsaved marks or comments. Discard changes?",
                "Unsaved Changes", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void navigateToPage(int page) {
        int totalPages = Math.max(1, (int) Math.ceil(visibleAnswers.size() / (double) PAGE_SIZE));
        if (page < 1 || page > totalPages || page == currentPage) return;
        if (!confirmDiscardChanges()) return;
        currentPage = page;
        clearDetails();
        renderPagination();
        updateNextAnswerState();
        if (answerListScroll != null) {
            SwingUtilities.invokeLater(() -> answerListScroll.getVerticalScrollBar().setValue(0));
        }
    }

    private void renderPagination() {
        paginationPanel.removeAll();
        int totalPages = Math.max(1, (int) Math.ceil(visibleAnswers.size() / (double) PAGE_SIZE));

        JButton previous = pageButton("‹", currentPage > 1);
        previous.setToolTipText("Previous page");
        previous.addActionListener(e -> navigateToPage(currentPage - 1));
        paginationPanel.add(previous);

        // Show a compact page window if data grows; the adjacent arrows remain functional.
        int first = totalPages <= 5 ? 1 : Math.max(1, Math.min(currentPage - 2, totalPages - 4));
        int last = Math.min(totalPages, first + 4);
        for (int page = first; page <= last; page++) {
            final int p = page;
            JButton b = pageNumberButton(String.valueOf(page), page == currentPage);
            b.setToolTipText("Page " + page + " of " + totalPages);
            b.addActionListener(e -> navigateToPage(p));
            paginationPanel.add(b);
        }

        JButton next = pageButton("›", currentPage < totalPages);
        next.setToolTipText("Next page");
        next.addActionListener(e -> navigateToPage(currentPage + 1));
        paginationPanel.add(next);
        paginationPanel.revalidate();
        paginationPanel.repaint();
    }

    // =========================================================
    // SHOW / CLEAR SELECTED ANSWER
    // =========================================================
    private void showSelectedAnswer() {
        if (selectedAnswer == null) {
            clearDetails();
            return;
        }

        studentIdValue.setText(selectedAnswer.studentId);
        studentNameValue.setText(selectedAnswer.studentName);
        quizTitleValue.setText(selectedAnswer.quizTitle);
        questionTypeValue.setText(selectedAnswer.questionType);
        questionTextArea.setText(selectedAnswer.questionText);
        questionTextArea.setCaretPosition(0);
        studentAnswerArea.setText(selectedAnswer.studentAnswer);
        studentAnswerArea.setCaretPosition(0);
        maximumMarksValue.setText(formatNumber(selectedAnswer.maximumMarks));
        marksRangeLabel.setText("0 - " + formatNumber(selectedAnswer.maximumMarks));
        marksField.setText(selectedAnswer.marksGiven == null ? "" : formatNumber(selectedAnswer.marksGiven));
        teacherCommentArea.setText(selectedAnswer.teacherComment == null ? "" : selectedAnswer.teacherComment);
        updateStatusUI(selectedAnswer.status);
        updateNextAnswerState();
    }

    private void clearDetails() {
        selectedAnswer = null;
        if (studentIdValue == null) {
            return;
        }
        studentIdValue.setText("-");
        studentNameValue.setText("-");
        quizTitleValue.setText("-");
        questionTypeValue.setText("-");
        questionTextArea.setText("");
        studentAnswerArea.setText("");
        maximumMarksValue.setText("-");
        marksRangeLabel.setText("0 - 0");
        marksField.setText("");
        teacherCommentArea.setText("");
        updateStatusUI("No Selection");
        renderCurrentPage();
        updateNextAnswerState();
    }

    private void updateStatusUI(String status) {
        boolean graded = "Graded".equalsIgnoreCase(status);
        boolean pending = "Pending".equalsIgnoreCase(status);

        statusBadge.setText(status);
        statusBadge.setOpaque(true);
        if (graded) {
            statusBadge.setBackground(GRADED_BG);
            statusBadge.setForeground(GRADED_FG);
            statusCard.setBackground(GRADED_BG);
            statusCardTitle.setText("Graded");
            statusCardTitle.setForeground(GRADED_FG);
            statusCardMessage.setText("<html>This answer has<br>been graded.</html>");
            statusCardMessage.setForeground(GRADED_FG);
        } else if (pending) {
            statusBadge.setBackground(PENDING_BG);
            statusBadge.setForeground(PENDING_FG);
            statusCard.setBackground(PENDING_BG);
            statusCardTitle.setText("Pending");
            statusCardTitle.setForeground(PENDING_FG);
            statusCardMessage.setText("<html>This answer is waiting<br>for manual grading.</html>");
            statusCardMessage.setForeground(PENDING_FG);
        } else {
            statusBadge.setBackground(new Color(235, 239, 245));
            statusBadge.setForeground(MUTED);
            statusCard.setBackground(new Color(240, 243, 248));
            statusCardTitle.setText("No Selection");
            statusCardTitle.setForeground(MUTED);
            statusCardMessage.setText("<html>Select an answer<br>from the list.</html>");
            statusCardMessage.setForeground(MUTED);
        }
        statusBadge.repaint();
        statusCard.repaint();
    }

    // =========================================================
    // VALIDATION + SAVE
    // =========================================================
    private void saveGrade() {
        // 1) Teacher must select an answer before grading.
        if (selectedAnswer == null) {
            warning("Please select an answer before grading.");
            return;
        }

        // 2) Marks field is required.
        String marksText = marksField.getText().trim();
        if (marksText.isEmpty()) {
            warning("Marks field is required.");
            marksField.requestFocusInWindow();
            return;
        }

        // 3) Marks must be a number.
        double marks;
        try {
            marks = Double.parseDouble(marksText);
        } catch (NumberFormatException ex) {
            warning("Marks must be a number.");
            marksField.requestFocusInWindow();
            return;
        }

        if (Double.isNaN(marks) || Double.isInfinite(marks)) {
            warning("Please enter a valid number for marks.");
            marksField.requestFocusInWindow();
            return;
        }

        // 4) Marks cannot be less than 0.
        if (marks < 0) {
            warning("Marks cannot be less than 0.");
            marksField.requestFocusInWindow();
            return;
        }

        // 5) Marks cannot be greater than maximum marks.
        if (marks > selectedAnswer.maximumMarks) {
            warning("Marks cannot be greater than maximum marks ("
                    + formatNumber(selectedAnswer.maximumMarks) + ").");
            marksField.requestFocusInWindow();
            return;
        }

        // Sample save. Replace this block later with DB UPDATE.
        selectedAnswer.marksGiven = marks;
        selectedAnswer.teacherComment = teacherCommentArea.getText().trim();
        selectedAnswer.status = "Graded";

        JOptionPane.showMessageDialog(
                this,
                "Grade saved successfully.",
                "QGMS",
                JOptionPane.INFORMATION_MESSAGE
        );

        AnswerRecord gradedAnswer = selectedAnswer;
        refreshAnswerList();

        // If pending filter is ON, the graded answer disappears from the list.
        // Clear the detail panel to avoid showing a record that is no longer visible.
        if (pendingToggle.isSelected()) {
            clearDetails();
        } else {
            selectedAnswer = gradedAnswer;
            showSelectedAnswer();
            renderCurrentPage();
        }

        /*
         * DATABASE INTEGRATION LATER
         * -----------------------------------------------------
         * Load pending Short Answer / Descriptive records from:
         * users
         * quizzes
         * questions
         * quiz_attempts
         * student_answers
         *
         * Save marks/comment/status using the exact real column names
         * from database/qgms_schema.sql and database/er-diagram.png.
         */
    }

    // =========================================================
    // NEXT / REFRESH / BACK
    // =========================================================
    private void selectNextPendingAnswer() {
        // Honour the active filter and the search instead of unexpectedly resetting them.
        if (visibleAnswers.isEmpty()) return;
        int index = selectedAnswer == null ? ((currentPage - 1) * PAGE_SIZE) - 1
                : visibleAnswers.indexOf(selectedAnswer);
        int nextIndex = index + 1;
        if (nextIndex >= visibleAnswers.size()) return;
        if (!confirmDiscardChanges()) return;

        AnswerRecord target = visibleAnswers.get(nextIndex);
        currentPage = nextIndex / PAGE_SIZE + 1;
        selectedAnswer = target;
        showSelectedAnswer();
        renderCurrentPage();
        renderPagination();
        SwingUtilities.invokeLater(() -> answerListScroll.getVerticalScrollBar().setValue(0));
    }

    private void updateNextAnswerState() {
        if (nextAnswerButton == null) return;
        int index = selectedAnswer == null ? (currentPage - 1) * PAGE_SIZE - 1
                : visibleAnswers.indexOf(selectedAnswer);
        nextAnswerButton.setEnabled(index + 1 < visibleAnswers.size());
    }

    private void handleRefresh() {
        if (!confirmDiscardChanges()) return;
        // Sample version: rebuilds list from current in-memory data.
        // Database version: this is where you would reload records from DB.
        currentPage = 1;
        refreshAnswerList();
        clearDetails();
        info("Answer list refreshed successfully.");
    }

    private void handleBack() {
        if (!confirmDiscardChanges()) return;
        int result = JOptionPane.showConfirmDialog(
                this,
                "Return to Teacher Dashboard?",
                "Back",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            dispose();
            if (dashboardNavigation != null) SwingUtilities.invokeLater(dashboardNavigation);
        }
    }

    // =========================================================
    // REUSABLE UI HELPERS
    // =========================================================
    /**
     * Placeholder is rendered only when the field is empty and unfocused.
     * Unlike setText(hint), the placeholder is never part of saved data.
     */
    private static class HintTextField extends JTextField {
        private final String hint;
        HintTextField(String hint) {
            this.hint = hint;
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!getText().isEmpty() || isFocusOwner()) return;
            Graphics2D d = (Graphics2D) g.create();
            d.setColor(new Color(151, 158, 176));
            d.setFont(getFont().deriveFont(Font.PLAIN));
            Insets i = getInsets();
            FontMetrics fm = d.getFontMetrics();
            d.drawString(hint, i.left + 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            d.dispose();
        }
    }

    private static class HintTextArea extends JTextArea {
        private final String hint;
        HintTextArea(String hint) {
            super(4, 20);
            this.hint = hint;
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!getText().isEmpty() || isFocusOwner()) return;
            Graphics2D d = (Graphics2D) g.create();
            d.setColor(new Color(151, 158, 176));
            d.setFont(getFont().deriveFont(Font.PLAIN));
            Insets i = getInsets();
            d.drawString(hint, i.left + 2, i.top + d.getFontMetrics().getAscent());
            d.dispose();
        }
    }

    private JPanel roundedPanel(Color background, int radius) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            public boolean isOpaque() {
                return false;
            }
        };
        panel.setBackground(background);
        return panel;
    }

    private JLabel createPill(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setBorder(new EmptyBorder(5, 11, 5, 11));
        return label;
    }

    private JLabel createStatusPill(String status) {
        if ("Graded".equalsIgnoreCase(status)) {
            return createPill("Graded", GRADED_BG, GRADED_FG);
        }
        return createPill("Pending", PENDING_BG, PENDING_FG);
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextArea readOnlyArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setForeground(TEXT);
        area.setBackground(new Color(250, 252, 255));
        area.setBorder(new EmptyBorder(9, 10, 9, 10));
        return area;
    }

    private JScrollPane areaScroll(JTextArea area, int height) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new RoundedBorder(9, BORDER));
        scroll.setBackground(Color.WHITE);
        styleScrollBar(scroll);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        scroll.setMinimumSize(new Dimension(120, height));
        scroll.setPreferredSize(new Dimension(500, height));
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        return scroll;
    }

    private JButton createPrimaryButton(String text, int width) {
        JButton button = new RoundedActionButton(text);
        button.setPreferredSize(new Dimension(width, 40));
        button.setBackground(BLUE_LIGHT);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createSecondaryButton(String text, int width) {
        JButton button = new RoundedActionButton(text);
        button.setPreferredSize(new Dimension(width, 40));
        button.setBackground(Color.WHITE);
        button.setForeground(TEXT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new RoundedBorder(9, BORDER));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createSmallButton(String text) {
        JButton button = new RoundedActionButton(text);
        button.setPreferredSize(new Dimension(82, 30));
        button.setBackground(Color.WHITE);
        button.setForeground(BLUE_LIGHT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorder(new RoundedBorder(9, BORDER));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton pageButton(String text, boolean enabled) {
        JButton button = new RoundedActionButton(text);
        button.setPreferredSize(new Dimension(35, 32));
        button.setEnabled(enabled);
        button.setBackground(enabled ? Color.WHITE : new Color(237, 239, 245));
        button.setForeground(enabled ? TEXT : new Color(161, 169, 184));
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setFocusPainted(false);
        button.setBorder(new RoundedBorder(8, BORDER));
        return button;
    }

    private JButton pageNumberButton(String text, boolean active) {
        JButton button = new RoundedActionButton(text);
        button.setPreferredSize(new Dimension(35, 32));
        button.setBackground(active ? BLUE_LIGHT : Color.WHITE);
        button.setForeground(active ? Color.WHITE : TEXT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new RoundedBorder(8, active ? BLUE_LIGHT : BORDER));
        return button;
    }

    private void warning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "QGMS", JOptionPane.INFORMATION_MESSAGE);
    }

    private String formatNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((int) value);
        }
        return String.valueOf(value);
    }

    /** Move a wheel to the parent scrollbar when the inner field reaches its edge. */
    private void installScrollChaining(JScrollPane inner,
            java.util.function.Supplier<JScrollPane> parentSupplier) {
        inner.setWheelScrollingEnabled(false);
        inner.addMouseWheelListener(e -> {
            JScrollPane target = inner;
            int direction = e.getWheelRotation();
            if (direction == 0) return;
            while (target != null) {
                JScrollBar bar = target.getVerticalScrollBar();
                if (bar != null) {
                    int min = bar.getMinimum();
                    int max = bar.getMaximum() - bar.getVisibleAmount();
                    int val = bar.getValue();
                    boolean canMove = direction > 0 ? val < max : val > min;
                    if (canMove) {
                        int step = Math.max(12, bar.getUnitIncrement(direction))
                                * Math.max(1, e.getScrollAmount()) * direction;
                        bar.setValue(Math.max(min, Math.min(max, val + step)));
                        e.consume();
                        return;
                    }
                }
                if (target == mainScroll) break;
                target = target == inner ? parentSupplier.get() : mainScroll;
            }
            e.consume();
        });
    }

    /** Consistent slim scrollbar, without the bulky Nimbus arrow buttons. */
    private void styleScrollBar(JScrollPane scroll) {
        JScrollBar vertical = scroll.getVerticalScrollBar();
        vertical.setPreferredSize(new Dimension(9, 0));
        vertical.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(206, 202, 229);
                trackColor = new Color(249, 249, 252);
            }
            @Override protected JButton createDecreaseButton(int orientation) {
                return hiddenArrowButton();
            }
            @Override protected JButton createIncreaseButton(int orientation) {
                return hiddenArrowButton();
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.width < 2 || r.height < 2) return;
                Graphics2D d = (Graphics2D) g.create();
                d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                d.setColor(thumbColor);
                d.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 9, 9);
                d.dispose();
            }
            private JButton hiddenArrowButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }
        });
    }

    // =========================================================
    // ROUNDED BORDER
    // =========================================================
    private static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    // =========================================================
    // MODEL
    // =========================================================
    private static class AnswerRecord {
        final int answerId;
        final String studentId;
        final String studentName;
        final String quizTitle;
        final String questionText;
        final String questionType;
        final String studentAnswer;
        final double maximumMarks;
        Double marksGiven;
        String teacherComment;
        String status;

        AnswerRecord(int answerId,
                     String studentId,
                     String studentName,
                     String quizTitle,
                     String questionText,
                     String questionType,
                     String studentAnswer,
                     double maximumMarks,
                     Double marksGiven,
                     String teacherComment,
                     String status) {
            this.answerId = answerId;
            this.studentId = studentId;
            this.studentName = studentName;
            this.quizTitle = quizTitle;
            this.questionText = questionText;
            this.questionType = questionType;
            this.studentAnswer = studentAnswer;
            this.maximumMarks = maximumMarks;
            this.marksGiven = marksGiven;
            this.teacherComment = teacherComment;
            this.status = status;
        }
    }

    // =========================================================
    // MAIN - FOR DIRECT TESTING IN NETBEANS
    // =========================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new TeacherGradingForm().setVisible(true));
    }
}
