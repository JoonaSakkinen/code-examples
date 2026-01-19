
package com.mycompany.homework3;

import static java.lang.Character.toUpperCase;
import java.time.Year;
import java.util.Locale;

public class StudentCourse {
    private Course course;
    private int gradeNum;
    private int yearCompleted;

    public StudentCourse() {
        
    }
    
    public StudentCourse(Course course, final int gradeNum, final int yearCompleted) {
        this.course = course;
        setGrade(gradeNum);
        setYear(yearCompleted);
    }

    public Course getCourse() {
        return this.course;
    }
    
    public void setCourse(Course course) {
        this.course = course;
    }
    
    public int getGradeNum() {
        return this.gradeNum;
    }

    protected void setGrade(int gradeNum) {
        boolean isValid = false;
        if (course.isNumericGrade()) {
            isValid = (gradeNum >= ConstantValues.MIN_GRADE && gradeNum <= ConstantValues.MAX_GRADE);
        } else {
            gradeNum = toUpperCase(gradeNum);
            isValid = ((gradeNum == ConstantValues.GRADE_FAILED || gradeNum == ConstantValues.GRADE_ACCEPTED) || isValid);
        }

        if (isValid) {
            this.gradeNum = gradeNum;
            if (this.yearCompleted == 0) {
                this.yearCompleted = Year.now().getValue();
            }
        }
    }

    private boolean checkGradeValidity(final int gradeNum) {
        boolean isValid = false;
        int tempGradeNum = gradeNum;
        if (course.isNumericGrade()) {
            isValid = (tempGradeNum >= ConstantValues.MIN_GRADE && tempGradeNum <= ConstantValues.MAX_GRADE);
        } else {
            tempGradeNum = toUpperCase(tempGradeNum);
            isValid = (tempGradeNum == ConstantValues.GRADE_FAILED || tempGradeNum == ConstantValues.GRADE_ACCEPTED || isValid);
        }
        return isValid;
    }

    public boolean isPassed() {
        if (gradeNum == 0 || gradeNum == ConstantValues.GRADE_FAILED) {
            return false;
        }
        return true;
    }

    public int getYear() {
        return this.yearCompleted;
    }

    public void setYear(final int year) {
        int currentYear = Year.now().getValue();
        if (year >= 2000 && year <= currentYear) {
            this.yearCompleted = year;
        }
    }

    public String toString() {
        String gradeStr = (gradeNum == 0) ? "\"Not graded\"" :
                          (course.isNumericGrade() ? String.valueOf(gradeNum) :
                          (gradeNum == ConstantValues.GRADE_ACCEPTED ? "A" : "F"));
        return String.format(Locale.US, 
            "%s] Year: %d, Grade: %s.]",
            this.course.toString().substring(0, this.course.toString().length() - 1),
            this.yearCompleted,
            gradeStr
        );
    }
}
