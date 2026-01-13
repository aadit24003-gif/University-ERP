package com.universityerp.ui;

import com.formdev.flatlaf.FlatLaf;
import com.universityerp.data.EnrollmentDAO;
import com.universityerp.data.SectionDAO;
import com.universityerp.model.User;
import com.universityerp.service.EnrollmentService;
import com.universityerp.service.SettingsService;
import com.universityerp.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class StudentPanel extends JFrame {

    private User currentUser;
    private SectionDAO sectionDAO = new SectionDAO();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private EnrollmentService enrollmentService = new EnrollmentService();
    private UserService userService = new UserService();
    private SettingsService settingsService = new SettingsService();

    private Color HEADER_BG, BG_COLOR, CARD_BG, TEXT_PRIMARY, TEXT_SECONDARY, BORDER_COLOR;

    public StudentPanel(User user) {
        super("Student Dashboard | University ERP");
        this.currentUser = user;

        // THEME
        if (FlatLaf.isLafDark()) {
            HEADER_BG = new Color(25, 25, 25);
            BG_COLOR = new Color(45, 45, 45);
            CARD_BG = new Color(60, 60, 60);
            TEXT_PRIMARY = new Color(230, 230, 230);
            TEXT_SECONDARY = new Color(170, 170, 170);
            BORDER_COLOR = new Color(80, 80, 80);
        } else {
            HEADER_BG = new Color(63, 81, 181);
            BG_COLOR = new Color(245, 245, 250);
            CARD_BG = Color.WHITE;
            TEXT_PRIMARY = new Color(33, 33, 33);
            TEXT_SECONDARY = new Color(100, 116, 139);
            BORDER_COLOR = new Color(226, 232, 240);
        }

        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(20, 40, 20, 40));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1));
        titleBlock.setOpaque(false);

        JLabel appName = new JLabel("STUDENT PORTAL");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        appName.setForeground(new Color(197, 202, 233));

        JLabel welcome = new JLabel("My Dashboard");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcome.setForeground(Color.WHITE);

        titleBlock.add(appName);
        titleBlock.add(welcome);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5));
        rightHeader.setOpaque(false);

        JButton themeBtn = new JButton(FlatLaf.isLafDark() ? "☀ Light Mode" : "🌙 Dark Mode");
        styleHeaderButton(themeBtn);
        themeBtn.addActionListener(e -> {
            ThemeHelper.toggleTheme(this);
            dispose();
            new StudentPanel(currentUser).setVisible(true);
        });

        JButton logoutBtn = new JButton("Sign Out");
        styleHeaderButton(logoutBtn);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        rightHeader.add(themeBtn);
        rightHeader.add(logoutBtn);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        JPanel topContainer = new JPanel(new BorderLayout());
        if (settingsService.isMaintenanceOn()) {
            JLabel banner = new JLabel("⚠ MAINTENANCE MODE ACTIVE - CHANGES DISABLED ⚠", JLabel.CENTER);
            banner.setOpaque(true);
            banner.setBackground(new Color(220, 53, 69));
            banner.setForeground(Color.WHITE);
            banner.setFont(new Font("Segoe UI", Font.BOLD, 14));
            banner.setBorder(new EmptyBorder(8, 0, 8, 0));
            topContainer.add(banner, BorderLayout.NORTH);
        }

        topContainer.add(header, BorderLayout.CENTER);
        add(topContainer, BorderLayout.NORTH);

        // CONTENT
        JPanel contentWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        contentWrapper.setBackground(BG_COLOR);
        contentWrapper.setBorder(new EmptyBorder(40, 0, 40, 0));

        JPanel contentColumn = new JPanel();
        contentColumn.setLayout(new BoxLayout(contentColumn, BoxLayout.Y_AXIS));
        contentColumn.setBackground(BG_COLOR);
        contentColumn.setPreferredSize(new Dimension(1000, 600));

        JLabel gridTitle = new JLabel("Academic Overview");
        gridTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gridTitle.setForeground(TEXT_PRIMARY);
        gridTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentColumn.add(gridTitle);
        contentColumn.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel gridPanel = new JPanel(new GridLayout(2, 3, 25, 25));
        gridPanel.setOpaque(false);

        gridPanel.add(createTile("📖 Browse & Register", "Enroll in new courses",
                e -> {
                    if (!checkMaintenance())
                        openRegisterWindow();
                }));

        gridPanel.add(createTile("📅 My Schedule (Drop)", "Manage enrollments",
                e -> {
                    if (!checkMaintenance())
                        openDropWindow();
                }));

        gridPanel.add(createTile("🕒 View Timetable", "Class schedule",
                e -> openVisualTimetable()));

        gridPanel.add(createTile("🏆 View Grades", "Check results",
                e -> openGradeSelector()));

        gridPanel.add(createTile("🔐 Change Password", "Update credentials",
                e -> changePassword()));

        gridPanel.add(createTile("📄 Download Transcript", "Export CSV Transcript",
                e -> {
                    if (!checkMaintenance())
                        downloadTranscript();
                }));

        contentColumn.add(gridPanel);
        contentWrapper.add(contentColumn);

        add(new JScrollPane(contentWrapper), BorderLayout.CENTER);
    }

    /** ------------------------------ TIMETABLE VIEW ------------------------------ */
    private void openVisualTimetable() {
        JDialog d = new JDialog(this, "Weekly Visual Schedule", true);
        d.setSize(1000, 600);
        d.setLocationRelativeTo(this);

        String[] times = {"Time", "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00"};
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri"};

        DefaultTableModel model = new DefaultTableModel(times, 0);
        for (String day : days)
            model.addRow(new Object[]{day, "", "", "", "", "", "", "", "", "", ""});

        JTable table = new JTable(model);
        table.setRowHeight(80);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);

                if (v != null && !v.toString().isEmpty() && c > 0) {
                    if (v.toString().startsWith("⚠"))
                        comp.setBackground(Color.RED);
                    else
                        comp.setBackground(new Color(0, 150, 136));

                    comp.setForeground(Color.WHITE);
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    comp.setBackground(Color.WHITE);
                    comp.setForeground(Color.BLACK);
                }

                if (c == 0) {
                    comp.setBackground(new Color(240, 240, 240));
                    comp.setFont(new Font("Segoe UI", Font.BOLD, 14));
                }
                return comp;
            }
        });

        boolean conflict = false;

        try {
            List<String[]> sections = enrollmentDAO.getStudentRegisteredSections(currentUser.getId());

            for (String[] s : sections) {
                String sched = s[3];
                String[] parts = sched.split(" ");

                if (parts.length >= 2) {
                    String[] dayArr = parts[0].split(",");
                    String startTime = parts[1].split("-")[0];
                    int col = Integer.parseInt(startTime.split(":")[0]);

                    if (col >= 8 && col <= 17)
                        col -= 7;
                    else
                        col = -1;

                    if (col != -1) {
                        for (String dName : dayArr) {
                            int row = switch (dName) {
                                case "Mon" -> 0;
                                case "Tue" -> 1;
                                case "Wed" -> 2;
                                case "Thu" -> 3;
                                case "Fri" -> 4;
                                default -> -1;
                            };

                            if (row != -1) {
                                Object existing = model.getValueAt(row, col);

                                if (existing != null && !existing.toString().isEmpty()) {
                                    model.setValueAt("⚠ CLASH", row, col);
                                    conflict = true;
                                } else {
                                    model.setValueAt("<html><center>" + s[1] + "<br>" + s[4] + "</center></html>", row, col);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        if (conflict) {
            JLabel warn = new JLabel("⚠ WARNING: TIMETABLE CLASH DETECTED!", JLabel.CENTER);
            warn.setOpaque(true);
            warn.setBackground(Color.RED);
            warn.setForeground(Color.WHITE);
            warn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            warn.setBorder(new EmptyBorder(10, 0, 10, 0));
            d.add(warn, BorderLayout.NORTH);
        }

        d.add(new JScrollPane(table), BorderLayout.CENTER);
        d.setVisible(true);
    }

    /** ------------------------------ HELPERS ------------------------------ */
    private boolean checkMaintenance() {
        if (settingsService.isMaintenanceOn()) {
            JOptionPane.showMessageDialog(this, "Maintenance Mode is ON. Action Disabled.", "Blocked",
                    JOptionPane.WARNING_MESSAGE);
            return true;
        }
        return false;
    }

    private void styleHeaderButton(JButton btn) {
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(255, 255, 255, 30));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(new Color(197, 202, 233));
            }

            public void mouseExited(MouseEvent e) {
                btn.setForeground(Color.WHITE);
            }
        });
    }

    private JButton createTile(String title, String subtitle, java.awt.event.ActionListener action) {
        JButton b = new JButton();
        b.setLayout(new BorderLayout());
        b.setBackground(CARD_BG);
        b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(25, 25, 25, 25)));

        JLabel tl = new JLabel(title);
        tl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tl.setForeground(TEXT_PRIMARY);

        JLabel sl = new JLabel("<html>" + subtitle + "</html>");
        sl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sl.setForeground(TEXT_SECONDARY);

        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        p.add(tl);
        p.add(sl);

        b.add(p);
        b.addActionListener(action);

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(FlatLaf.isLafDark() ? new Color(80, 80, 80) : new Color(232, 234, 246));
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(CARD_BG);
            }
        });

        return b;
    }

    private JTable styleTable(JTable t) {
        t.setRowHeight(35);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        t.setShowVerticalLines(false);
        return t;
    }

    private void changePassword() {
        JPanel p = new JPanel(new GridLayout(4, 1, 5, 5));
        JPasswordField oldP = new JPasswordField();
        JPasswordField newP = new JPasswordField();

        p.add(new JLabel("Current Password:"));
        p.add(oldP);
        p.add(new JLabel("New Password:"));
        p.add(newP);

        if (JOptionPane.showConfirmDialog(this, p, "Change Password",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

            try {
                if (userService.authenticate(currentUser.getUsername(), new String(oldP.getPassword())) != null) {
                    userService.changePassword(currentUser.getId(), new String(newP.getPassword()));
                    JOptionPane.showMessageDialog(this, "Password Updated!");
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect Current Password");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void openRegisterWindow() {
        JDialog d = new JDialog(this, "Register", true);
        d.setSize(900, 600);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        String[] cols = {"ID", "Code", "Title", "Instructor", "Schedule", "Loc", "Seats"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        JTable table = styleTable(new JTable(model));

        try {
            List<String[]> rows = sectionDAO.getAllSectionsWithDetails();
            for (String[] row : rows)
                model.addRow(row);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        d.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton registerBtn = new JButton("Register Selected");
        registerBtn.setBackground(new Color(76, 175, 80));
        registerBtn.setForeground(Color.WHITE);

        registerBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r != -1) {
                try {
                    enrollmentService.registerStudent(currentUser.getId(),
                            Integer.parseInt((String) table.getValueAt(r, 0)));
                    JOptionPane.showMessageDialog(d, "Registered!");
                    d.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(d, ex.getMessage());
                }
            }
        });

        d.add(registerBtn, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void openDropWindow() {
        JDialog d = new JDialog(this, "Drop Course", true);
        d.setSize(900, 600);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());

        String[] cols = {"ID", "Code", "Title", "Schedule", "Loc", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        JTable table = styleTable(new JTable(model));

        try {
            List<String[]> rows = enrollmentDAO.getStudentRegisteredSections(currentUser.getId());
            for (String[] row : rows)
                model.addRow(row);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        d.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton dropBtn = new JButton("Drop Selected");
        dropBtn.setBackground(new Color(244, 67, 54));
        dropBtn.setForeground(Color.WHITE);

        dropBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r != -1 && JOptionPane.showConfirmDialog(d, "Drop this course?",
                    "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                try {
                    enrollmentService.dropStudent(currentUser.getId(),
                            Integer.parseInt((String) table.getValueAt(r, 0)));
                    JOptionPane.showMessageDialog(d, "Dropped!");
                    d.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(d, ex.getMessage());
                }
            }
        });

        d.add(dropBtn, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void openGradeSelector() {
        JDialog d = new JDialog(this, "Select Course", true);
        d.setSize(600, 400);
        d.setLocationRelativeTo(this);

        try {
            List<String[]> list = enrollmentDAO.getStudentRegisteredSections(currentUser.getId());

            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No courses.");
                return;
            }

            String[] cols = {"SectionID", "Code", "Course Title"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);

            for (String[] s : list)
                model.addRow(new String[]{s[0], s[1], s[2]});

            JTable t = styleTable(new JTable(model));
            d.add(new JScrollPane(t), BorderLayout.CENTER);

            JButton b = new JButton("View Report");
            b.addActionListener(e -> {
                int r = t.getSelectedRow();
                if (r != -1) {
                    d.dispose();
                    viewCourseReport(Integer.parseInt((String) t.getValueAt(r, 0)),
                            (String) t.getValueAt(r, 2));
                }
            });

            d.add(b, BorderLayout.SOUTH);
            d.setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /** ------------------------------ COURSE REPORT ------------------------------ */
    private void viewCourseReport(int sectionId, String courseTitle) {
        try {
            java.sql.Connection conn =
                    com.universityerp.data.DatabaseConnection.getConnection("erp");

            java.sql.PreparedStatement stmt = conn.prepareStatement(
                    "SELECT component, score FROM grades g " +
                            "JOIN enrollments e ON g.enrollmentid = e.enrollid " +
                            "WHERE e.studentid = ? AND e.sectionid = ?"
            );
            stmt.setInt(1, currentUser.getId());
            stmt.setInt(2, sectionId);

            java.sql.ResultSet rs = stmt.executeQuery();

            // UPDATED: Removed Grade Letter Column
            DefaultTableModel model =
                    new DefaultTableModel(new String[]{"Assessment", "Score"}, 0);

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                double sc = rs.getDouble("score");
                
                // UPDATED: No auto grade calculation
                model.addRow(new String[]{
                        rs.getString("component"),
                        String.valueOf(sc)
                });
            }

            if (!hasData) {
                JOptionPane.showMessageDialog(this, "No grades for " + courseTitle);
                return;
            }

            JDialog r = new JDialog(this, "Report: " + courseTitle, true);
            r.setSize(500, 400);
            r.setLocationRelativeTo(this);

            JTable t = styleTable(new JTable(model));
            r.add(new JScrollPane(t));

            r.setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /** ---------------------- TRANSCRIPT DOWNLOAD (CSV EXPORT) ---------------------- */
    private void downloadTranscript() {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("Course,Code,Credits,FinalScore\n");

            List<String[]> rows = enrollmentDAO.getStudentGradesForTranscript(currentUser.getId());

            for (String[] r : rows) {
                sb.append(r[0]).append(",")
                        .append(r[1]).append(",")
                        .append(r[2]).append(",")
                        .append(r[3]).append("\n"); // This is now score, not Grade letter
            }

            JFileChooser chooser = new JFileChooser();
            // FIXED: Default to User Home to avoid permission error
            chooser.setCurrentDirectory(new java.io.File(System.getProperty("user.home")));
            chooser.setSelectedFile(new java.io.File("transcript.csv"));

            if (chooser.showSaveDialog(StudentPanel.this) == JFileChooser.APPROVE_OPTION) {
                java.nio.file.Files.write(
                        chooser.getSelectedFile().toPath(),
                        sb.toString().getBytes()
                );

                JOptionPane.showMessageDialog(this, "Transcript saved!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}