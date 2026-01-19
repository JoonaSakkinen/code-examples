package test.homework2;

import java.util.Locale;

public class Degree {
    private static final int MAX_COURSES = 50;
    private int count;
    private String degreeTitle;
    private String titleOfThesis;
    private StudentCourse[] myCourses;

    public Degree() {
        this.count = 0;
        this.degreeTitle = ConstantValues.NO_TITLE;
        this.titleOfThesis = ConstantValues.NO_TITLE;
        this.myCourses = new StudentCourse[MAX_COURSES];
    }

    public StudentCourse[] getCourses() {
        return this.myCourses;
    }

    public void addStudentCourses(StudentCourse[] courses) {
        if (courses == null || courses.length == 0) {
            return;
        }
        for (StudentCourse course : courses) {
            if (course != null && count < MAX_COURSES) {
                addStudentCourse(course);
            }
        }
    }

    public boolean addStudentCourse(StudentCourse course) {
        if (course != null && count < MAX_COURSES) {
            myCourses[count] = course;
            count++;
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
        for (int i = 0; i < count; i++) {
            if (myCourses[i] != null && isCourseCompleted(myCourses[i]) && myCourses[i].getCourse().getCourseBase() == base) {
                total += myCourses[i].getCourse().getCredits();
            }
        }
        return total;
    }

    public double getCreditsByType(final int courseType) {
        double total = 0.0;
        for (int i = 0; i < count; i++) {
            if (myCourses[i] != null && isCourseCompleted(myCourses[i]) && myCourses[i].getCourse().getCourseType() == courseType) {
                total += myCourses[i].getCourse().getCredits();
            }
        }
        return total;
    }

    public double getCredits() {
        double total = 0.0;
        for (int i = 0; i < count; i++) {
            if (myCourses[i] != null && isCourseCompleted(myCourses[i])) {
                total += myCourses[i].getCourse().getCredits();
                System.out.println("This course is completed: " + myCourses[i].getCourse().toString());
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
        for (int i = 0; i < count; i++) {
            if (myCourses[i] != null) {
                System.out.println(myCourses[i].toString());
            }
        }
    }
    
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "Degree [Title: \"%s\" (courses: %d)\n", this.degreeTitle, this.count));
        sb.append(String.format(Locale.US, "         Thesis title: \"%s\"]\n", this.titleOfThesis));
        for (int i = 0; i < count; i++) {
            if (myCourses[i] != null) {
                sb.append(String.format(Locale.US, "         %d. %s\n", i + 1, myCourses[i].toString()));
            }
        }
        return sb.toString();
    }
}