
package com.mycompany.homework3;

import java.util.ArrayList;
import java.util.List;

public class ResponsibleTeacher extends Employee implements Teacher {
    private List<DesignatedCourse> courses;
    
    public ResponsibleTeacher(String lname, String fname) {
        super(lname, fname);
        this.courses = new ArrayList<>();
    }
    
    @Override
    protected String getEmployeeIdString() {
        return "OY_TEACHER_";
    }
    @Override
    public String getCourses() {
        StringBuilder sb = new StringBuilder();
        for (DesignatedCourse course : this.courses) {
            if (course != null) {
                String prefix = course.isResponsible() ? "         Responsible teacher: " : "         Teacher: ";
                sb.append(prefix).append(course.toString()).append("\n");
            }
        }
        return sb.toString();
    }

    public void setCourses(List<DesignatedCourse> courses) {
        if (courses != null) {
            this.courses.clear();
            this.courses.addAll(courses);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Teacher id: %s\n", getIdString()));
        sb.append(String.format("         First name: %s, Last name: %s\n", getFirstName(), getLastName()));
        sb.append(String.format("         Birthdate: %s\n", getBirthDate()));
        sb.append(String.format("         Salary: %.2f\n", calculatePayment()));
        sb.append("         Teacher for courses:\n");
        sb.append(getCourses());
        return sb.toString();
    }
}
