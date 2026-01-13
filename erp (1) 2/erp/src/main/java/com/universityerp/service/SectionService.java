package com.universityerp.service;

import com.universityerp.data.SectionDAO;
import com.universityerp.model.Section;

import java.sql.SQLException;
import java.util.List;

public class SectionService {
    private SectionDAO sectionDAO;

    public SectionService() {
        this.sectionDAO = new SectionDAO();
    }

    public boolean addSection(Section section) throws SQLException {
        // Add validations if needed
        return sectionDAO.addSection(section);
    }

    public Section getSectionById(int sectionId) throws SQLException {
        return sectionDAO.getSectionById(sectionId);
    }

    public List<Section> getSectionsByCourseCode(String courseCode) throws SQLException {
        return sectionDAO.getSectionsByCourseCode(courseCode);
    }
}
