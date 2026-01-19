package com.mycompany.homework3;

import static java.lang.Character.toUpperCase;
import java.util.Locale;

public class Course {

    private String name;
    private String courseCode;
    private Character courseBase;
    private int courseType;
    private int period;
    private double credits;
    private boolean numericGrade;

    public Course() {
        this.name = ConstantValues.NO_TITLE;
        this.courseCode = ConstantValues.NOT_AVAILABLE;
        this.courseBase = ' ';
    }

    public Course(String name, final int code, Character courseBase, final int type, final int period, final double credits, boolean numericGrade) {
        setName(name);
        setCourseCode(code, courseBase);
        setCourseType(type);
        setPeriod(period);
        setCredits(credits);
        this.numericGrade = numericGrade;
    }

    public Course(Course course) {
        if (course != null) {
            setName(course.name);
            this.courseCode = (course.courseCode != null) ? course.courseCode : ConstantValues.NOT_AVAILABLE;
            setCourseType(course.courseType);
            setPeriod(course.period);
            setCredits(course.credits);
            this.numericGrade = course.numericGrade;
            this.courseBase = course.courseBase;
        }
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        if (name != null && !name.isEmpty()) {
            this.name = name;
        } else {
            if(this.name == null || this.name.isEmpty()) {
                this.name = ConstantValues.NO_TITLE;
            } else {
                
            }
        }
    }

    public String getCourseTypeString() {
        if (this.courseType == ConstantValues.OPTIONAL) {
            return "Optional";
        } else {
            return "Mandatory";
        }
    }

    public int getCourseType() {
        return this.courseType;
    }

    public void setCourseType(final int type) {
        if (type == ConstantValues.OPTIONAL || type == ConstantValues.MANDATORY) {
            this.courseType = type;
        }
    }

    public String getCourseCode() {
        return this.courseCode;
    }

    public void setCourseCode(final int courseCode, Character courseBase) {
        boolean valid = true;
        courseBase = toUpperCase(courseBase);
        if (courseBase == 'A' || courseBase == 'P' || courseBase == 'S' || courseBase == ' ') {
            
        } else {
            valid = false;
        }
        
        if (courseCode > 0 && courseCode < 1000000) {
            
        } else {
            valid = false;
        }
        
        if(valid) {
            this.courseBase = courseBase;
            this.courseCode = courseCode + String.valueOf(courseBase);
        } else {
            if(this.courseCode == null) {
                this.courseCode = ConstantValues.NOT_AVAILABLE;
            }
        }
    }

    public Character getCourseBase() {
        return this.courseBase;
    }

    public int getPeriod() {
        return this.period;
    }

    public void setPeriod(final int period) {
        if (period >= ConstantValues.MIN_PERIOD && period <= ConstantValues.MAX_PERIOD) {
            this.period = period;
        }
    }

    public double getCredits() {
        return this.credits;
    }

    private void setCredits(final double credits) {
        if (credits >= ConstantValues.MIN_CREDITS && credits <= ConstantValues.MAX_COURSE_CREDITS) {
            this.credits = credits;
        }
    }

    public boolean isNumericGrade() {
        return this.numericGrade;
    }

    public void setNumericGrade(boolean numericGrade) {
        this.numericGrade = numericGrade;
    }

    public String toString() {
        return String.format(Locale.US,
                "[%s (%.2f cr), \"%s\". %s, period: %d.]",
                this.courseCode,
                this.credits,
                this.name,
                getCourseTypeString(),
                this.period
        );
    }
}
