package edu.univ.erp.access;

public class AccessControl {

    private static String currentRole;
    private static int currentUserId;

    public static void setSession(int userId, String role) {
        currentUserId = userId;
        currentRole = role;
    }

    public static boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(currentRole);
    }

    public static boolean isInstructor() {
        return "INSTRUCTOR".equalsIgnoreCase(currentRole);
    }

    public static boolean isStudent() {
        return "STUDENT".equalsIgnoreCase(currentRole);
    }

    public static int getUserId() {
        return currentUserId;
    }

    public static boolean allowStudentWrite(boolean maintenanceOn) {
        return !maintenanceOn && isStudent();
    }

    public static boolean allowInstructorWrite(boolean maintenanceOn) {
        return !maintenanceOn && isInstructor();
    }

    public static boolean allowAdminWrite() {
        return isAdmin();
    }

}
