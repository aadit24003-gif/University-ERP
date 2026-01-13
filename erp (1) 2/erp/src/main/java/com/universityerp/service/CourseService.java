package com.universityerp.service;

import com.universityerp.data.CourseDAO;
import com.universityerp.model.Course;
import java.sql.SQLException;
import java.util.List;

public class CourseService {
    private CourseDAO courseDAO;

    public CourseService() {
        this.courseDAO = new CourseDAO();
    }

    public boolean addCourse(Course course) throws SQLException {
        return courseDAO.addCourse(course);
    }

    public boolean updateCourse(Course course) throws SQLException {
        return courseDAO.updateCourse(course);
    }

    // --- NEW ---
    public boolean deleteCourse(String code) throws SQLException {
        return courseDAO.deleteCourse(code);
    }

    public List<Course> getAllCourses() throws SQLException {
        return courseDAO.getAllCourses();
    }
    
    public Course getCourseByCode(String code) throws SQLException {
        return courseDAO.getCourseByCode(code);
    }
}