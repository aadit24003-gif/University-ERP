package com.universityerp.service;

import com.universityerp.data.EnrollmentDAO;
import com.universityerp.data.SectionDAO;
import com.universityerp.model.Enrollment;
import com.universityerp.model.Section;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class EnrollmentService {
    private EnrollmentDAO enrollmentDAO;
    private SectionDAO sectionDAO;
    private SettingsService settingsService;

    private static final LocalDate DEADLINE = LocalDate.of(2025, 12, 31);

    public EnrollmentService() {
        this.enrollmentDAO = new EnrollmentDAO();
        this.sectionDAO = new SectionDAO();
        this.settingsService = new SettingsService();
    }

    public void registerStudent(int studentId, int sectionId) throws SQLException {
        // 1. Maintenance
        if (settingsService.isMaintenanceOn()) throw new SQLException("System is under maintenance. Registration is closed.");

        // 2. Deadline
        if (LocalDate.now().isAfter(DEADLINE)) throw new SQLException("Registration Deadline (" + DEADLINE + ") has passed.");

        // 3. Duplicate
        if (enrollmentDAO.isEnrolled(studentId, sectionId)) throw new SQLException("You are already registered for this section!");

        // 4. Capacity
        Section newSection = sectionDAO.getSectionById(sectionId);
        if (newSection == null) throw new SQLException("Section not found.");
        int currentCount = enrollmentDAO.getEnrollmentCountForSection(sectionId);
        if (currentCount >= newSection.getCapacity()) throw new SQLException("Registration failed: Section is FULL.");

        // 5. CLASH CHECK (Multi-Day Logic)
        List<Enrollment> existingEnrollments = enrollmentDAO.getEnrollmentsByStudentId(studentId);
        for (Enrollment e : existingEnrollments) {
            if ("active".equalsIgnoreCase(e.getStatus())) {
                Section existingSection = sectionDAO.getSectionById(e.getSectionId());
                if (isTimeOverlap(newSection.getSchedule(), existingSection.getSchedule())) {
                    throw new SQLException("TIMETABLE CLASH! Overlaps with: " + existingSection.getCourseCode());
                }
            }
        }

        // 6. Proceed
        enrollmentDAO.addEnrollment(new Enrollment(0, studentId, sectionId, "active"));
    }

    public void dropStudent(int studentId, int sectionId) throws SQLException {
        if (settingsService.isMaintenanceOn()) throw new SQLException("Maintenance Mode is ON.");
        if (LocalDate.now().isAfter(DEADLINE)) throw new SQLException("Drop Deadline (" + DEADLINE + ") has passed.");

        List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByStudentId(studentId);
        int enrollIdToDrop = -1;
        
        for(Enrollment e : enrollments) {
            if(e.getSectionId() == sectionId && "active".equalsIgnoreCase(e.getStatus())) {
                enrollIdToDrop = e.getEnrollmentId();
                break;
            }
        }

        if (enrollIdToDrop == -1) throw new SQLException("You are not enrolled in Section " + sectionId);
        enrollmentDAO.updateEnrollmentStatus(enrollIdToDrop, "dropped");
    }

    // --- CLASH LOGIC ---
    // Format expected: "Mon,Wed 09:00-10:30"
    public boolean isTimeOverlap(String sched1, String sched2) {
        try {
            String[] parts1 = sched1.split(" ");
            String[] parts2 = sched2.split(" ");
            if (parts1.length < 2 || parts2.length < 2) return false; 

            // 1. Day Overlap Check
            String[] days1 = parts1[0].split(",");
            String[] days2 = parts2[0].split(",");
            boolean commonDay = false;
            for (String d1 : days1) {
                for (String d2 : days2) {
                    if (d1.equalsIgnoreCase(d2)) { commonDay = true; break; }
                }
            }
            if (!commonDay) return false; // No common days, safe.

            // 2. Time Overlap Check
            String[] t1 = parts1[1].split("-");
            String[] t2 = parts2[1].split("-");
            LocalTime s1 = LocalTime.parse(t1[0]);
            LocalTime e1 = LocalTime.parse(t1[1]);
            LocalTime s2 = LocalTime.parse(t2[0]);
            LocalTime e2 = LocalTime.parse(t2[1]);

            // (Start1 < End2) AND (Start2 < End1)
            return s1.isBefore(e2) && s2.isBefore(e1);

        } catch (Exception e) { return false; } // Ignore bad formats
    }
}