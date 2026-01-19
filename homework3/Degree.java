package com.mycompany.homework3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Degree {

    private static final int MAX_COURSES = 50;
    private String degreeTitle;
    private String titleOfThesis;
    private List<StudentCourse> myCourses;

    public Degree() {
        this.degreeTitle = ConstantValues.NO_TITLE;
        this.titleOfThesis = ConstantValues.NO_TITLE;
        this.myCourses = new ArrayList<>();
    }

    public List<StudentCourse> getCourses() {
        return this.myCourses;
    }

    public void addStudentCourses(List<StudentCourse> courses) {
        if (courses == null || courses.isEmpty()) {
            return;
        }
        for (StudentCourse course : courses) {
            addStudentCourse(course);
        }
    }

    public boolean addStudentCourse(StudentCourse course) {
        if (course != null && myCourses.size() < MAX_COURSES) {
            myCourses.add(course);
            return true;
        }
        return false;
    }

    public String getDegreeTitle() {
        return this.degreeTitle;
    }

    public void setDegreeTitle(String degreeTitle) {
        if (degreeTitle != null) {
            this.degreeTitle = degreeTitle;
        }
    }

    public String getTitleOfThesis() {
        return this.titleOfThesis;
    }

    public void setTitleOfThesis(String titleOfThesis) {
        if (titleOfThesis != null) {
            this.titleOfThesis = titleOfThesis;
        }
    }

    public double getCreditsByBase(Character base) {
        double total = 0.0;
        for (StudentCourse course : myCourses) {
            if (course != null && isCourseCompleted(course) && course.getCourse().getCourseBase() == base) {
                total += course.getCourse().getCredits();
            }
        }
        return total;
    }

    public double getCreditsByType(final int courseType) {
        double total = 0.0;
        for (StudentCourse course : myCourses) {
            if (course != null && isCourseCompleted(course) && course.getCourse().getCourseType() == courseType) {
                total += course.getCourse().getCredits();
            }
        }
        return total;
    }

    public double getCredits() {
        double total = 0.0;
        for (StudentCourse course : myCourses) {
            if (course != null && isCourseCompleted(course)) {
                total += course.getCourse().getCredits();
            }
        }
        return total;
    }

    private boolean isCourseCompleted(StudentCourse c) {
        if (c != null && c.getCourse() != null) {
            return c.isPassed();
        }
        return false;
    }

    public void printCourses() {
        if (myCourses == null) {
            return;
        }
        for (StudentCourse course : myCourses) {
            if (course != null) {
                System.out.println(course.toString());
            }
        }
    }

    public List<Double> getGPA(int type) {
        List<Double> result = new ArrayList<>();
        double sum = 0.0;
        int count = 0;

        for (StudentCourse course : myCourses) {
            if (course != null && course.getCourse().isNumericGrade()) {
                boolean matchesType = (type == ConstantValues.ALL)
                        || (type == ConstantValues.OPTIONAL && course.getCourse().getCourseType() == ConstantValues.OPTIONAL)
                        || (type == ConstantValues.MANDATORY && course.getCourse().getCourseType() == ConstantValues.MANDATORY);
                if (matchesType) {
                    int grade = course.getGradeNum();
                    if (grade >= 0) {
                        sum += grade;
                        count++;
                    }
                }
            }
        }

        double average = Math.round(((count > 0) ? sum / count : 0.0) * 100.0) / 100.0;
        result.add(sum);
        result.add((double) count);
        result.add(average);
        return result;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "Degree [Title: \"%s\" (courses: %d)\n", this.degreeTitle, this.myCourses.size()));
        sb.append(String.format(Locale.US, "         Thesis title: \"%s\"]\n", this.titleOfThesis));

        for (int i = 0; i < myCourses.size(); i++) {
            StudentCourse course = myCourses.get(i);
            if (course != null) {
                sb.append(String.format(Locale.US, "         %d. %s\n", i + 1, course.toString()));
            }
        }

        return sb.toString();
    }
}
