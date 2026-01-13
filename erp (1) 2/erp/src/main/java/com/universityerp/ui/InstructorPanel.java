package com.universityerp.ui;

import com.formdev.flatlaf.FlatLaf;
import com.universityerp.data.*;
import com.universityerp.model.*;
import com.universityerp.service.SettingsService;
import com.universityerp.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.DoubleSummaryStatistics;
import java.util.List;

public class InstructorPanel extends JFrame {
    private User currentUser;
    private SectionDAO sectionDAO = new SectionDAO();
    private GradeDAO gradeDAO = new GradeDAO();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private SettingsService settingsService = new SettingsService();
    private UserService userService = new UserService();

    private Color HEADER_BG, BG_COLOR, CARD_BG, TEXT_PRIMARY, TEXT_SECONDARY, BORDER_COLOR;

    public InstructorPanel(User user) {
        super("Instructor Dashboard | University ERP");
        this.currentUser = user;

        // 1. THEME
        if (FlatLaf.isLafDark()) {
            HEADER_BG = new Color(25, 25, 25); BG_COLOR = new Color(45, 45, 45); CARD_BG = new Color(60, 60, 60);
            TEXT_PRIMARY = new Color(230, 230, 230); TEXT_SECONDARY = new Color(170, 170, 170); BORDER_COLOR = new Color(80, 80, 80);
        } else {
            HEADER_BG = new Color(0, 105, 92); BG_COLOR = new Color(240, 247, 247); CARD_BG = Color.WHITE;
            TEXT_PRIMARY = new Color(33, 33, 33); TEXT_SECONDARY = new Color(99, 115, 129); BORDER_COLOR = new Color(226, 232, 240);
        }

        setSize(1200, 800); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null); setLayout(new BorderLayout());

        // 2. HEADER
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(HEADER_BG); header.setBorder(new EmptyBorder(20, 40, 20, 40));
        JPanel titleBlock = new JPanel(new GridLayout(2, 1)); titleBlock.setOpaque(false);
        JLabel appName = new JLabel("FACULTY PORTAL"); appName.setFont(new Font("Segoe UI", Font.BOLD, 12)); appName.setForeground(new Color(178, 223, 219));
        JLabel welcome = new JLabel("Dashboard"); welcome.setFont(new Font("Segoe UI", Font.BOLD, 26)); welcome.setForeground(Color.WHITE);
        titleBlock.add(appName); titleBlock.add(welcome);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT)); right.setOpaque(false);
        JButton themeBtn = new JButton(FlatLaf.isLafDark() ? "☀ Light Mode" : "🌙 Dark Mode"); styleHeaderButton(themeBtn);
        themeBtn.addActionListener(e -> { ThemeHelper.toggleTheme(this); dispose(); new InstructorPanel(currentUser).setVisible(true); });
        JButton logoutBtn = new JButton("Sign Out"); styleHeaderButton(logoutBtn);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        right.add(themeBtn); right.add(logoutBtn);
        header.add(titleBlock, BorderLayout.WEST); header.add(right, BorderLayout.EAST); 
        
        JPanel topContainer = new JPanel(new BorderLayout());
        if(settingsService.isMaintenanceOn()) {
            JLabel banner = new JLabel("⚠ MAINTENANCE MODE ACTIVE - GRADING DISABLED ⚠", JLabel.CENTER);
            banner.setOpaque(true); banner.setBackground(new Color(220, 53, 69)); banner.setForeground(Color.WHITE);
            banner.setFont(new Font("Segoe UI", Font.BOLD, 14)); banner.setBorder(new EmptyBorder(8,0,8,0));
            topContainer.add(banner, BorderLayout.NORTH);
        }
        topContainer.add(header, BorderLayout.CENTER); add(topContainer, BorderLayout.NORTH);

        // 3. CONTENT
        JPanel content = new JPanel(); content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS)); content.setBackground(BG_COLOR);
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER)); wrapper.setBackground(BG_COLOR); wrapper.setBorder(new EmptyBorder(40, 0, 40, 0));
        JPanel col = new JPanel(); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS)); col.setBackground(BG_COLOR); col.setPreferredSize(new Dimension(1000, 600));

        JLabel w = new JLabel("Welcome, " + user.getUsername()); w.setFont(new Font("Segoe UI", Font.BOLD, 32)); w.setForeground(TEXT_PRIMARY); w.setAlignmentX(LEFT_ALIGNMENT);
        col.add(w); col.add(Box.createRigidArea(new Dimension(0, 40)));

        // Stats
        JPanel stats = new JPanel(new GridLayout(1, 3, 30, 0)); stats.setOpaque(false); stats.setMaximumSize(new Dimension(1000, 130));
        int sc = 0; try { sc = sectionDAO.getSectionsByInstructor(user.getUsername()).size(); } catch(Exception e){}
        stats.add(createStatCard("My Sections", String.valueOf(sc), "Classes Assigned", new Color(0, 150, 136)));
        stats.add(createStatCard("System Status", settingsService.isMaintenanceOn() ? "Maint." : "Active", "Operational", new Color(255, 152, 0)));
        col.add(stats); col.add(Box.createRigidArea(new Dimension(0, 40)));

        // Grid
        JPanel grid = new JPanel(new GridLayout(2, 2, 30, 30)); grid.setOpaque(false); grid.setMaximumSize(new Dimension(1000, 350));
        grid.add(createTile("📅 My Schedule", "View assigned classes", e -> showMySections()));
        grid.add(createTile("🎓 New Assessment", "Create & Grade", e -> startGradingWizard()));
        grid.add(createTile("📊 Class Statistics", "View Averages", e -> showClassStats())); // NEW FEATURE
        grid.add(createTile("🔐 Change Password", "Update Credentials", e -> changePassword()));
        
        col.add(grid); wrapper.add(col); add(new JScrollPane(wrapper), BorderLayout.CENTER);
    }

    // --- NEW FEATURE: CLASS STATISTICS ---
    private void showClassStats() {
        String sid = JOptionPane.showInputDialog(this, "Enter Section ID for Stats:");
        if(sid == null) return;
        try {
            int sectionId = Integer.parseInt(sid);
            // Security Check
            Section sec = sectionDAO.getSectionById(sectionId);
            if (sec == null || !sec.getInstructorUsername().equals(currentUser.getUsername())) {
                JOptionPane.showMessageDialog(this, "Access Denied: Not your section.", "Error", JOptionPane.ERROR_MESSAGE); return;
            }
            
            List<Double> scores = gradeDAO.getScoresBySection(sectionId);
            if(scores.isEmpty()) { JOptionPane.showMessageDialog(this, "No grades recorded yet."); return; }
            
            DoubleSummaryStatistics stats = scores.stream().mapToDouble(Double::doubleValue).summaryStatistics();
            String msg = String.format("<html><h2>Class Statistics (Section %d)</h2><hr>" +
                    "<b>Average Score:</b> %.2f<br>" +
                    "<b>Highest Score:</b> %.2f<br>" +
                    "<b>Lowest Score:</b> %.2f<br>" +
                    "<b>Total Graded:</b> %d</html>", 
                    sectionId, stats.getAverage(), stats.getMax(), stats.getMin(), stats.getCount());
            
            JOptionPane.showMessageDialog(this, msg, "Statistics", JOptionPane.INFORMATION_MESSAGE);
        } catch(Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    // --- EXISTING LOGIC ---
    private void changePassword() {
        JPanel p = new JPanel(new GridLayout(4, 1, 5, 5)); JPasswordField o = new JPasswordField(); JPasswordField n = new JPasswordField();
        p.add(new JLabel("Current Password:")); p.add(o); p.add(new JLabel("New Password:")); p.add(n);
        if (JOptionPane.showConfirmDialog(this, p, "Change Password", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try { if (userService.authenticate(currentUser.getUsername(), new String(o.getPassword())) != null) {
                    userService.changePassword(currentUser.getId(), new String(n.getPassword())); JOptionPane.showMessageDialog(this, "✅ Password Updated!");
                } else { JOptionPane.showMessageDialog(this, "❌ Incorrect Current Password", "Error", JOptionPane.ERROR_MESSAGE); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }
    private void startGradingWizard() {
        if(settingsService.isMaintenanceOn()) { JOptionPane.showMessageDialog(this, "Maintenance Mode is ON. Grading is disabled.", "Blocked", JOptionPane.WARNING_MESSAGE); return; }
        String sid = JOptionPane.showInputDialog(this, "Step 1: Enter Section ID to Grade:");
        if (sid == null) return;
        try {
            int sectionId = Integer.parseInt(sid);
            Section sec = sectionDAO.getSectionById(sectionId);
            if (sec == null || !sec.getInstructorUsername().equals(currentUser.getUsername())) {
                JOptionPane.showMessageDialog(this, "Access Denied: You are not assigned to Section " + sectionId, "Security", JOptionPane.ERROR_MESSAGE); return;
            }
            List<String[]> students = enrollmentDAO.getEnrolledStudents(sectionId);
            if (students.isEmpty()) { JOptionPane.showMessageDialog(this, "No students found."); return; }
            
            JDialog d = new JDialog(this, "Step 2: Assessment Details", true); d.setSize(500, 400); d.setLocationRelativeTo(this);
            JPanel p = new JPanel(new GridLayout(6, 1, 10, 10)); p.setBorder(new EmptyBorder(30, 40, 30, 40));
            JComboBox<String> tb = new JComboBox<>(new String[]{"Assignment", "Quiz", "Midterm", "Endterm", "Project"});
            JSpinner ws = new JSpinner(new SpinnerNumberModel(20, 0, 100, 5));
            p.add(new JLabel("Type:")); p.add(tb); p.add(new JLabel("Weight (%):")); p.add(ws);
            JButton b = new JButton("Next"); b.setBackground(new Color(0, 150, 136)); b.setForeground(Color.WHITE);
            b.addActionListener(e -> { String n = tb.getSelectedItem() + " (" + ws.getValue() + "%)"; d.dispose(); showGradingTable(sectionId, students, n); });
            d.add(p, BorderLayout.CENTER); d.add(b, BorderLayout.SOUTH); d.setVisible(true);
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }
    private void showGradingTable(int sectionId, List<String[]> students, String componentName) {
        JDialog d = new JDialog(this, "Grading: " + componentName, true); d.setSize(800, 500); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout());
        String[] cols = {"EnrollID", "Name", "Roll", "Score (Editable)"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return c == 3; } };
        for (String[] s : students) m.addRow(new String[]{s[0], s[1], s[2], ""});
        JTable t = new JTable(m); t.setRowHeight(35); t.setFont(new Font("Segoe UI", Font.PLAIN, 14)); t.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        d.add(new JScrollPane(t), BorderLayout.CENTER);
        JButton save = new JButton("Submit Grades"); save.setBackground(new Color(76, 175, 80)); save.setForeground(Color.WHITE);
        save.addActionListener(e -> {
            if (t.isEditing()) t.getCellEditor().stopCellEditing();
            if (settingsService.isMaintenanceOn()) { JOptionPane.showMessageDialog(d, "Maintenance ON. Blocked.", "Blocked", JOptionPane.WARNING_MESSAGE); return; }
            if (JOptionPane.showConfirmDialog(d, "Save grades?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    int count = 0; for (int i = 0; i < t.getRowCount(); i++) { String sc = (String) t.getValueAt(i, 3); if (sc != null && !sc.trim().isEmpty()) { gradeDAO.addGrade(new Grade(0, Integer.parseInt((String)t.getValueAt(i,0)), componentName, Double.parseDouble(sc))); count++; } }
                    JOptionPane.showMessageDialog(d, "Saved " + count + " grades."); d.dispose();
                } catch (Exception ex) { JOptionPane.showMessageDialog(d, "Error: " + ex.getMessage()); }
            }
        });
        d.add(save, BorderLayout.SOUTH); d.setVisible(true);
    }
    private void styleHeaderButton(JButton btn) { btn.setForeground(Color.WHITE); btn.setBackground(new Color(255, 255, 255, 30)); btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); btn.setBorder(new EmptyBorder(8, 20, 8, 20)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setContentAreaFilled(false); btn.setOpaque(false); btn.addMouseListener(new MouseAdapter() { public void mouseEntered(MouseEvent e) { btn.setForeground(new Color(178, 223, 219)); } public void mouseExited(MouseEvent e) { btn.setForeground(Color.WHITE); } }); }
    private JPanel createStatCard(String t, String v, String s, Color c) { JPanel p = new JPanel(new BorderLayout()); p.setBackground(CARD_BG); p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(20, 25, 20, 25))); JLabel vl = new JLabel(v); vl.setFont(new Font("Segoe UI", Font.BOLD, 36)); vl.setForeground(TEXT_PRIMARY); JLabel tl = new JLabel(t.toUpperCase()); tl.setFont(new Font("Segoe UI", Font.BOLD, 12)); tl.setForeground(TEXT_SECONDARY); JLabel sl = new JLabel(s); sl.setFont(new Font("Segoe UI", Font.PLAIN, 12)); sl.setForeground(TEXT_SECONDARY); JPanel b = new JPanel(); b.setBackground(c); b.setPreferredSize(new Dimension(4, 40)); JPanel tp = new JPanel(new GridLayout(3, 1, 0, 2)); tp.setOpaque(false); tp.add(tl); tp.add(vl); tp.add(sl); p.add(tp, BorderLayout.CENTER); p.add(b, BorderLayout.EAST); return p; }
    private JButton createTile(String t, String s, java.awt.event.ActionListener a) { JButton b = new JButton(); b.setLayout(new BorderLayout()); b.setBackground(CARD_BG); b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(25, 25, 25, 25))); JLabel tl = new JLabel(t); tl.setFont(new Font("Segoe UI", Font.BOLD, 20)); tl.setForeground(TEXT_PRIMARY); JLabel sl = new JLabel("<html>"+s+"</html>"); sl.setFont(new Font("Segoe UI", Font.PLAIN, 13)); sl.setForeground(TEXT_SECONDARY); JPanel p = new JPanel(new GridLayout(2,1)); p.setOpaque(false); p.add(tl); p.add(sl); b.add(p); b.addActionListener(a); b.addMouseListener(new MouseAdapter() { public void mouseEntered(MouseEvent e) { b.setBackground(FlatLaf.isLafDark() ? new Color(80,80,80) : new Color(232, 234, 246)); } public void mouseExited(MouseEvent e) { b.setBackground(CARD_BG); } }); return b; }
    private void showMySections() { try { List<Section> s = sectionDAO.getSectionsByInstructor(currentUser.getUsername()); if(s.isEmpty()) { JOptionPane.showMessageDialog(this, "No sections."); return; } String[] c = {"ID", "Code", "Term", "Schedule", "Cap"}; String[][] d = new String[s.size()][5]; for(int i=0; i<s.size(); i++) { Section sec = s.get(i); d[i][0]=String.valueOf(sec.getSectionId()); d[i][1]=sec.getCourseCode(); d[i][2]=sec.getTerm(); d[i][3]=sec.getSchedule(); d[i][4]=String.valueOf(sec.getCapacity()); } JTable t = new JTable(d, c); t.setRowHeight(30); t.setFont(new Font("Segoe UI", Font.PLAIN, 14)); JOptionPane.showMessageDialog(this, new JScrollPane(t), "My Schedule", JOptionPane.PLAIN_MESSAGE); } catch (Exception e) { e.printStackTrace(); } }
}