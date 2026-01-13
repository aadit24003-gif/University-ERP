package edu.univ.erp.service;

public class AccessControl {

    private static int currentUserId = -1;
    private static String currentRole = "NONE";

    public static void setSession(int id, String role) {
        currentUserId = id;
        currentRole = role;
    }

    public static int getUserId() { return currentUserId; }
    public static String getRole() { return currentRole; }

    public static boolean isAdmin() { return currentRole.equals("ADMIN"); }
    public static boolean isStudent() { return currentRole.equals("STUDENT"); }
    public static boolean isInstructor() { return currentRole.equals("INSTRUCTOR"); }

    public static boolean allowWrite(boolean maintenanceOn) {
        if (isAdmin()) return true;
        return !maintenanceOn;  // students + instructors get read-only
    }

    public static void requireAdmin() {
        if (!isAdmin()) throw new RuntimeException("NOT ALLOWED");
    }

    public static void requireInstructorOf(int instructorId) {
        if (!isInstructor() || instructorId != currentUserId)
            throw new RuntimeException("NOT YOUR SECTION");
    }

    public static void requireStudentSelf(int studentId) {
        if (!isStudent() || studentId != currentUserId)
            throw new RuntimeException("NOT YOUR DATA");
    }
}
