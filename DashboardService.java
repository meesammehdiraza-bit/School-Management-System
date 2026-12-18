package com.schoolmanagement.service;

import com.schoolmanagement.dao.DashboardDAO;

public class DashboardService {
    private final DashboardDAO dao;
    public DashboardService(DashboardDAO dao) { this.dao = dao; }
    public int getStudentCount() { return dao.count("students"); }
    public int getTeacherCount() { return dao.count("teachers"); }
    public int getCourseCount() { return dao.count("courses"); }
}
