package com.universityerp.ui;

import com.formdev.flatlaf.FlatLaf;
import com.universityerp.data.SectionDAO;
import com.universityerp.model.Course;
import com.universityerp.model.User;
import com.universityerp.service.CourseService;
import com.universityerp.service.SettingsService;
import com.universityerp.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class AdminPanel extends JFrame {
    private User currentUser;
    private UserService userService;
    private SettingsService settingsService;
    private CourseService courseService;
    private SectionDAO sectionDAO;

    private JLabel maintenanceLabel;
    private Color HEADER_BG, BG_COLOR, CARD_BG, TEXT_PRIMARY, TEXT_SECONDARY, BORDER_COLOR, ACCENT_COLOR;

    public AdminPanel(User user) {
        super("Admin Dashboard | University ERP");
        this.currentUser = user;
        this.userService = new UserService();
        this.settingsService = new SettingsService();
        this.courseService = new CourseService();
        this.sectionDAO = new SectionDAO();

        // 1. THEME SETUP
        if (FlatLaf.isLafDark()) {
            HEADER_BG = new Color(25, 25, 25); BG_COLOR = new Color(45, 45, 45); CARD_BG = new Color(60, 60, 60);
            TEXT_PRIMARY = new Color(230, 230, 230); TEXT_SECONDARY = new Color(170, 170, 170);
            BORDER_COLOR = new Color(80, 80, 80); ACCENT_COLOR = new Color(100, 181, 246);
        } else {
            HEADER_BG = new Color(15, 23, 42); BG_COLOR = new Color(241, 245, 249); CARD_BG = Color.WHITE;
            TEXT_PRIMARY = new Color(30, 41, 59); TEXT_SECONDARY = new Color(100, 116, 139);
            BORDER_COLOR = new Color(226, 232, 240); ACCENT_COLOR = new Color(79, 70, 229);
        }

        setSize(1250, 850); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 2. HEADER
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(HEADER_BG); header.setBorder(new EmptyBorder(20, 40, 20, 40));
        JPanel titleBlock = new JPanel(new GridLayout(2, 1)); titleBlock.setOpaque(false);
        JLabel appName = new JLabel("UNIVERSITY ERP"); appName.setFont(new Font("Segoe UI", Font.BOLD, 12)); appName.setForeground(new Color(148, 163, 184));
        JLabel welcome = new JLabel("Admin Portal"); welcome.setFont(new Font("Segoe UI", Font.BOLD, 26)); welcome.setForeground(Color.WHITE);
        titleBlock.add(appName); titleBlock.add(welcome);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5)); rightHeader.setOpaque(false);
        maintenanceLabel = new JLabel(""); maintenanceLabel.setForeground(new Color(239, 68, 68)); maintenanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JButton themeBtn = ThemeHelper.createThemeButton(this); styleHeaderButton(themeBtn); themeBtn.addActionListener(e -> { this.dispose(); new AdminPanel(currentUser).setVisible(true); });
        JButton logoutBtn = new JButton("Sign Out"); styleHeaderButton(logoutBtn); logoutBtn.addActionListener(e -> { this.dispose(); new LoginFrame().setVisible(true); });
        rightHeader.add(maintenanceLabel); rightHeader.add(themeBtn); rightHeader.add(logoutBtn);
        header.add(titleBlock, BorderLayout.WEST); header.add(rightHeader, BorderLayout.EAST); add(header, BorderLayout.NORTH);

        // 3. CONTENT
        JPanel mainContainer = new JPanel(); mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS)); mainContainer.setBackground(BG_COLOR);
        JPanel contentWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER)); contentWrapper.setBackground(BG_COLOR); contentWrapper.setBorder(new EmptyBorder(40, 0, 40, 0));
        JPanel contentColumn = new JPanel(); contentColumn.setLayout(new BoxLayout(contentColumn, BoxLayout.Y_AXIS)); contentColumn.setBackground(BG_COLOR); contentColumn.setPreferredSize(new Dimension(1100, 600));

        // Stats
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 30, 0)); statsRow.setOpaque(false); statsRow.setMaximumSize(new Dimension(1100, 130));
        statsRow.add(createStatCard("Active Users", "9+", "Users registered", new Color(16, 185, 129))); 
        statsRow.add(createStatCard("Total Courses", "12", "Across 4 depts", new Color(59, 130, 246))); 
        statsRow.add(createInteractiveStatCard("Catalog Manager", "Courses & Sections", "Click to Manage", new Color(245, 158, 11), e -> openCourseSectionManager())); 
        
        contentColumn.add(statsRow); contentColumn.add(Box.createRigidArea(new Dimension(0, 40)));

        // Grid
        JLabel gridTitle = new JLabel("Management Hub"); gridTitle.setFont(new Font("Segoe UI", Font.BOLD, 20)); gridTitle.setForeground(TEXT_PRIMARY); gridTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentColumn.add(gridTitle); contentColumn.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel gridPanel = new JPanel(new GridLayout(2, 4, 20, 20)); gridPanel.setOpaque(false); gridPanel.setMaximumSize(new Dimension(1100, 350)); 
        gridPanel.add(createTile("👥 Manage Users", "Create Students & Instructors", e -> openAddUser()));
        gridPanel.add(createTile("📚 Manage Courses", "Quick Add Course", e -> openManageCourses()));
        gridPanel.add(createTile("📅 Manage Sections", "Quick Add Section", e -> openManageSections()));
        gridPanel.add(createTile("👨‍🏫 Assign Teachers", "Update Section Instructors", e -> openAssignInstructor()));
        gridPanel.add(createTile("🛠 System Maint.", "Toggle Lock / Maintenance", e -> toggleMaintenance()));
        gridPanel.add(createTile("🔐 Security", "Update Admin Password", e -> changePassword()));
        gridPanel.add(new JLabel(""));
        gridPanel.add(new JLabel(""));

        contentColumn.add(gridPanel); contentWrapper.add(contentColumn); add(new JScrollPane(contentWrapper), BorderLayout.CENTER);
        refreshMaintenanceState();
    }

    // --- MANAGER WINDOW ---
    private void openCourseSectionManager() {
        JDialog d = new JDialog(this, "Courses & Sections Manager", true);
        d.setSize(1100, 800); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout());
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT); split.setDividerLocation(350);

        // Courses
        JPanel cP = new JPanel(new BorderLayout()); cP.setBorder(BorderFactory.createTitledBorder("Courses"));
        String[] cC = {"Code", "Title", "Dept", "Credits"}; DefaultTableModel cM = new DefaultTableModel(cC, 0) { public boolean isCellEditable(int r, int c){return false;} }; JTable cT = new JTable(cM);
        Runnable refC = () -> { cM.setRowCount(0); try { for(Course c : courseService.getAllCourses()) cM.addRow(new Object[]{c.getCourseCode(), c.getCourseName(), c.getDepartment(), c.getCredits()}); } catch(Exception e){} };
        refC.run();
        JPanel cB = new JPanel(new FlowLayout(FlowLayout.LEFT)); JButton ac = new JButton("Create"), ec = new JButton("Edit");
        ac.addActionListener(e -> { openManageCourses(); refC.run(); });
        ec.addActionListener(e -> { int r = cT.getSelectedRow(); if(r!=-1) editCourseDialog((String)cT.getValueAt(r,0), refC); else JOptionPane.showMessageDialog(d, "Select a course."); });
        cB.add(ac); cB.add(ec); cP.add(new JScrollPane(cT), BorderLayout.CENTER); cP.add(cB, BorderLayout.NORTH);

        // Sections
        JPanel sP = new JPanel(new BorderLayout()); sP.setBorder(BorderFactory.createTitledBorder("Sections"));
        String[] sC = {"ID", "Code", "Title", "Instructor", "Schedule", "Loc", "Cap", "Term"}; DefaultTableModel sM = new DefaultTableModel(sC, 0) { public boolean isCellEditable(int r, int c){return false;} }; JTable sT = new JTable(sM);
        Runnable refS = () -> { sM.setRowCount(0); try { for(String[] s : sectionDAO.getAllSectionsWithDetails()) sM.addRow(s); } catch(Exception e){} };
        refS.run();
        JPanel sB = new JPanel(new FlowLayout(FlowLayout.LEFT)); JButton as = new JButton("Create"), es = new JButton("Edit");
        as.addActionListener(e -> { openManageSections(); refS.run(); });
        es.addActionListener(e -> { int r = sT.getSelectedRow(); if(r!=-1) editSectionDialog(Integer.parseInt((String) sT.getValueAt(r, 0)), refS); else JOptionPane.showMessageDialog(d, "Select a section."); });
        sB.add(as); sB.add(es); sP.add(new JScrollPane(sT), BorderLayout.CENTER); sP.add(sB, BorderLayout.NORTH);

        split.setTopComponent(cP); split.setBottomComponent(sP); d.add(split, BorderLayout.CENTER); d.setVisible(true);
    }

    // --- HELPER: MULTI-DAY SCHEDULE UI ---
    private JPanel createSchedulePanel(JCheckBox[] days, JComboBox<String> start, JComboBox<String> end) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        days[0]=new JCheckBox("Mon"); days[1]=new JCheckBox("Tue"); days[2]=new JCheckBox("Wed"); days[3]=new JCheckBox("Thu"); days[4]=new JCheckBox("Fri");
        for(JCheckBox b : days) p.add(b);
        p.add(new JLabel(" | ")); p.add(start); p.add(new JLabel("-")); p.add(end);
        return p;
    }
    private String getScheduleString(JCheckBox[] days, JComboBox<String> start, JComboBox<String> end) {
        StringBuilder sb = new StringBuilder();
        for(JCheckBox b : days) if(b.isSelected()) sb.append(b.getText()).append(",");
        if(sb.length()==0) return null;
        sb.setLength(sb.length()-1);
        return sb.toString() + " " + start.getSelectedItem() + "-" + end.getSelectedItem();
    }

    // --- EDIT SECTION (PARSES MULTI-DAY) ---
    private void editSectionDialog(int sectionId, Runnable onSave) {
        try { 
            com.universityerp.model.Section s = sectionDAO.getSectionById(sectionId); if(s == null) return;
            JTextField tm=new JTextField(s.getTerm()), i=new JTextField(s.getInstructorUsername()), l=new JTextField(s.getLocation()), cp=new JTextField(String.valueOf(s.getCapacity()));
            
            // Parse "Mon,Wed 09:00-10:30"
            JCheckBox[] days = new JCheckBox[5];
            JComboBox<String> sb = new JComboBox<>(new String[]{"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00"});
            JComboBox<String> eb = new JComboBox<>(new String[]{"09:30", "10:30", "11:30", "12:30", "13:30", "14:30", "15:30", "16:30", "17:30"});
            JPanel schedP = createSchedulePanel(days, sb, eb);

            try {
                String[] parts = s.getSchedule().split(" ");
                if(parts.length > 0) {
                    String dayStr = parts[0]; // "Mon,Wed"
                    for(JCheckBox b : days) if(dayStr.contains(b.getText())) b.setSelected(true);
                }
                if(parts.length > 1) {
                    String[] t = parts[1].split("-");
                    if(t.length>0) sb.setSelectedItem(t[0]);
                    if(t.length>1) eb.setSelectedItem(t[1]);
                }
            } catch(Exception e) {} // Fallback if parse fails

            if(JOptionPane.showConfirmDialog(this, new Object[]{"Term:",tm,"Instr:",i,"Schedule:",schedP,"Loc:",l,"Cap:",cp}, "Edit Section "+sectionId, JOptionPane.OK_CANCEL_OPTION)==0) {
                try {
                    String newSched = getScheduleString(days, sb, eb);
                    if(newSched == null) { JOptionPane.showMessageDialog(this, "Select a day!"); return; }
                    
                    // VALIDATION
                    int newCap = Integer.parseInt(cp.getText());
                    if (newCap <= 0) throw new Exception("Capacity must be positive!");

                    s.setTerm(tm.getText()); s.setInstructorUsername(i.getText()); s.setSchedule(newSched); s.setLocation(l.getText()); s.setCapacity(newCap);
                    sectionDAO.updateSection(s); JOptionPane.showMessageDialog(this, "Updated!"); onSave.run();
                } catch(Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    // --- NEW SECTION (MULTI-DAY) ---
    private void openManageSections() { 
        JTextField c=new JTextField(), tm=new JTextField(), i=new JTextField(), l=new JTextField(), cp=new JTextField();
        JCheckBox[] days = new JCheckBox[5];
        JComboBox<String> sb = new JComboBox<>(new String[]{"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00"});
        JComboBox<String> eb = new JComboBox<>(new String[]{"09:30", "10:30", "11:30", "12:30", "13:30", "14:30", "15:30", "16:30", "17:30"});
        JPanel schedP = createSchedulePanel(days, sb, eb);

        if(JOptionPane.showConfirmDialog(this, new Object[]{"Code:",c,"Term:",tm,"Instr:",i,"Schedule:",schedP,"Loc:",l,"Cap:",cp}, "New Section", JOptionPane.OK_CANCEL_OPTION) == 0) {
            try { 
                String schedStr = getScheduleString(days, sb, eb);
                if(schedStr == null) { JOptionPane.showMessageDialog(this, "Select at least one day!"); return; }
                
                int cap = Integer.parseInt(cp.getText());
                // VALIDATION: No Negative Capacity
                if (cap <= 0) {
                    throw new Exception("Capacity must be greater than 0!");
                }

                new SectionDAO().addSection(new com.universityerp.model.Section(0, c.getText(), tm.getText(), i.getText(), schedStr, l.getText(), cap)); 
                JOptionPane.showMessageDialog(this, "✅ Created!"); 
            } 
            catch(SQLException e) { if(e.getMessage().contains("foreign key")) JOptionPane.showMessageDialog(this, "Course Code Not Found!"); else JOptionPane.showMessageDialog(this, e.getMessage()); }
            catch(Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    // --- OTHER LOGIC ---
    private void editCourseDialog(String code, Runnable onSave) { try{Course c=courseService.getCourseByCode(code); if(c==null)return; JTextField t=new JTextField(c.getCourseName()),d=new JTextField(c.getDepartment()),cr=new JTextField(String.valueOf(c.getCredits())),de=new JTextField(c.getDescription()); if(JOptionPane.showConfirmDialog(this, new Object[]{"Title:",t,"Dept:",d,"Cred:",cr,"Desc:",de}, "Edit", JOptionPane.OK_CANCEL_OPTION)==0){ c.setCourseName(t.getText()); c.setDepartment(d.getText()); c.setCredits(Integer.parseInt(cr.getText())); c.setDescription(de.getText()); courseService.updateCourse(c); JOptionPane.showMessageDialog(this,"Updated!"); onSave.run(); }}catch(Exception e){} }
    private void openAddUser() { String[] roles = {"student", "instructor", "admin"}; int rc = JOptionPane.showOptionDialog(this, "Role", "Add", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, roles, roles[0]); if(rc!=-1) { JTextField u=new JTextField(), e=new JTextField(); JPasswordField p=new JPasswordField(); if(JOptionPane.showConfirmDialog(this, new Object[]{"User:",u,"Pass:",p,"Details:",e}, "New", JOptionPane.OK_CANCEL_OPTION)==0) try{userService.registerUserFull(u.getText(), new String(p.getPassword()), roles[rc], e.getText()); JOptionPane.showMessageDialog(this,"Created!");}catch(Exception x){JOptionPane.showMessageDialog(this,x.getMessage());} } }
    private void openManageCourses() { JTextField c=new JTextField(), t=new JTextField(), d=new JTextField(), cr=new JTextField(), ds=new JTextField(); if(JOptionPane.showConfirmDialog(this, new Object[]{"Code:",c,"Title:",t,"Dept:",d,"Credits:",cr,"Desc:",ds}, "New", JOptionPane.OK_CANCEL_OPTION)==0) try{courseService.addCourse(new Course(c.getText(),t.getText(),d.getText(),Integer.parseInt(cr.getText()),ds.getText())); JOptionPane.showMessageDialog(this,"Added!");}catch(Exception x){JOptionPane.showMessageDialog(this,x.getMessage());} }
    private void openAssignInstructor() { String sid = JOptionPane.showInputDialog("Enter Section ID:"); if(sid!=null) { String i = JOptionPane.showInputDialog("New Instructor:"); if(i!=null) try { new SectionDAO().assignInstructor(Integer.parseInt(sid), i); JOptionPane.showMessageDialog(this, "✅ Updated!"); } catch(Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); } } }
    private void toggleMaintenance() { try { settingsService.setMaintenance(!settingsService.isMaintenanceOn()); refreshMaintenanceState(); } catch(Exception e) {} }
    private void changePassword() { JPasswordField n = new JPasswordField(); if (JOptionPane.showConfirmDialog(this, new Object[]{"New Pass:", n}, "Change Password", JOptionPane.OK_CANCEL_OPTION) == 0) { try { userService.changePassword(currentUser.getId(), new String(n.getPassword())); JOptionPane.showMessageDialog(this, "✅ Updated"); } catch (Exception e) {} } }
    private void refreshMaintenanceState() { maintenanceLabel.setText(settingsService.isMaintenanceOn() ? "⚠ MAINTENANCE ACTIVE" : ""); }
    private void styleHeaderButton(JButton btn) { btn.setForeground(new Color(226, 232, 240)); btn.setBackground(new Color(255, 255, 255, 20)); btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); btn.setBorder(new EmptyBorder(8, 20, 8, 20)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setContentAreaFilled(false); btn.setOpaque(false); btn.addMouseListener(new MouseAdapter() { public void mouseEntered(MouseEvent e) { btn.setForeground(Color.WHITE); } public void mouseExited(MouseEvent e) { btn.setForeground(new Color(226, 232, 240)); } }); }
    private JPanel createInteractiveStatCard(String t, String v, String s, Color a, java.awt.event.ActionListener c) { JPanel p = createStatCard(t, v, s, a); p.setCursor(new Cursor(Cursor.HAND_CURSOR)); p.addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e) { c.actionPerformed(null); } public void mouseEntered(MouseEvent e) { p.setBorder(new LineBorder(a, 2)); } public void mouseExited(MouseEvent e) { p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(20, 25, 20, 25))); } }); return p; }
    private JPanel createStatCard(String title, String value, String sub, Color accent) { JPanel c = new JPanel(new BorderLayout()); c.setBackground(CARD_BG); c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(20, 25, 20, 25))); JLabel v = new JLabel(value); v.setFont(new Font("Segoe UI", Font.BOLD, 36)); v.setForeground(TEXT_PRIMARY); JLabel t = new JLabel(title.toUpperCase()); t.setFont(new Font("Segoe UI", Font.BOLD, 12)); t.setForeground(TEXT_SECONDARY); JLabel s = new JLabel(sub); s.setFont(new Font("Segoe UI", Font.PLAIN, 12)); s.setForeground(TEXT_SECONDARY); JPanel b = new JPanel(); b.setBackground(accent); b.setPreferredSize(new Dimension(4, 40)); JPanel tp = new JPanel(new GridLayout(3, 1, 0, 2)); tp.setOpaque(false); tp.add(t); tp.add(v); tp.add(s); c.add(tp, BorderLayout.CENTER); c.add(b, BorderLayout.EAST); return c; }
    private JButton createTile(String t, String s, java.awt.event.ActionListener a) { JButton b = new JButton(); b.setLayout(new BorderLayout()); b.setBackground(CARD_BG); b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(25, 25, 25, 25))); JLabel tl = new JLabel(t); tl.setFont(new Font("Segoe UI", Font.BOLD, 20)); tl.setForeground(TEXT_PRIMARY); JLabel sl = new JLabel("<html>"+s+"</html>"); sl.setFont(new Font("Segoe UI", Font.PLAIN, 13)); sl.setForeground(TEXT_SECONDARY); JPanel p = new JPanel(new GridLayout(2,1)); p.setOpaque(false); p.add(tl); p.add(sl); b.add(p); b.addActionListener(a); b.addMouseListener(new MouseAdapter() { public void mouseEntered(MouseEvent e) { b.setBackground(FlatLaf.isLafDark() ? new Color(80,80,80) : new Color(248, 250, 252)); b.setBorder(new LineBorder(ACCENT_COLOR, 2)); } public void mouseExited(MouseEvent e) { b.setBackground(CARD_BG); b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(25, 25, 25, 25))); } }); return b; }
}