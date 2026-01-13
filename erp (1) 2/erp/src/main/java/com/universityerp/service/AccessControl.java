package com.universityerp.service;

public class AccessControl {

    private static String role = "";
    private static int userId = -1;

    public static void setSession(int uid, String r) {
        userId = uid;
        role = r;
    }

    public static String getRole() {
        return role;
    }

    public static int getUserId() {
        return userId;
    }

    public static boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public static boolean isInstructor() {
        return "INSTRUCTOR".equalsIgnoreCase(role);
    }

    public static boolean isStudent() {
        return "STUDENT".equalsIgnoreCase(role);
    }

    public static boolean allowWrite(boolean maintenanceOn) {
        if (isAdmin()) return true;
        return !maintenanceOn;   // students + instructors: read-only when maintenance ON
    }
}
