
package com.mycompany.homework3;

public class DesignatedCourse {
    private Course course;
    private boolean responsible;
    private int year;
    
    public DesignatedCourse() {
        this.course = null;
        this.responsible = false;
        this.year = 0;
    }
    
    public DesignatedCourse(Course course, boolean resp, int year) {
        setCourse(course);
        setResponsible(resp);
        setYear(year);
    }
    
    public Course getCourse() {
        return this.course;
    }

    public void setCourse(Course course) {
        if (course != null) {
            this.course = course;
        }
    }

    public boolean isResponsible() {
        return this.responsible;
    }

    public void setResponsible(boolean responsible) {
        this.responsible = responsible;
    }

    public boolean getResponsible() {
        return this.responsible;
    }

    public int getYear() {
        return this.year;
    }

    public void setYear(int year) {
        int currentYear = java.time.Year.now().getValue();
        if (year >= 2000 && year <= currentYear + 1) {
            this.year = year;
        }
    }
    
    @Override
    public String toString() {
        return String.format("[course=%s, year=%d]", (this.course != null ? this.course.toString() : "[No course]"), this.year);
    }
}
