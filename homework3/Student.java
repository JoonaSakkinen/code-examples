
package com.mycompany.homework3;

import java.time.Year;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Student extends Person {

    private int id = getRandomId(ConstantValues.MIN_STUDENT_ID, ConstantValues.MAX_STUDENT_ID);
    private int startYear = Year.now().getValue();
    private int graduationYear = -1;
    private List<Degree> degrees = new ArrayList<>();
    
    public Student(String lname, String fname) {
        super(lname, fname);
        id = getRandomId(ConstantValues.MIN_STUDENT_ID, ConstantValues.MAX_STUDENT_ID);
        for (int i = 0; i < 3; i++) {
            this.degrees.add(new Degree());
        }
    }

    public int getId() {
        return this.id;
    }

    public void setId(final int id) {
        if (id >= ConstantValues.MIN_STUDENT_ID && id <= ConstantValues.MAX_STUDENT_ID) {
            this.id = id;
        }
    }

    public int getStartYear() {
        return this.startYear;
    }

    public void setStartYear(final int startYear) {
        int currentYear = Year.now().getValue();
        if (startYear > 2000 && startYear <= currentYear) {
            this.startYear = startYear;
        }
    }

    public int getGraduationYear() {
        return this.graduationYear;
    }

    public String setGraduationYear(final int graduationYear) {
        if (!canGraduate()) {
            return "Check amount of required credits";
        }
        int currentYear = Year.now().getValue();
        if (graduationYear >= this.startYear && graduationYear <= currentYear) {
            this.graduationYear = graduationYear;
            return "Ok";
        }
        return "Check graduation year";
    }

    public void setDegreeTitle(final int i, String dName) {
        if (i >= 0 && i < degrees.size() && dName != null) {
            degrees.get(i).setDegreeTitle(dName);
        }
    }

    public boolean addCourse(final int i, StudentCourse course) {
        if (i >= 0 && i < degrees.size() && course != null) {
            return degrees.get(i).addStudentCourse(course);
        }
        return false;
    }

    public int addCourses(final int i, List<StudentCourse> courses) {
        if (i >= 0 && i < degrees.size() && courses != null) {
            int initialSize = degrees.get(i).getCourses().size();
            degrees.get(i).addStudentCourses(courses);
            return degrees.get(i).getCourses().size() - initialSize;
        }
        return 0;
    }

    public void printCourses() {
        for (Degree degree : degrees) {
            if (degree != null) {
                degree.printCourses();
            }
        }
    }

    public void printDegrees() {
        for (Degree degree : degrees) {
            if (degree != null) {
                System.out.print(degree.toString());
            }
        }
    }

    public void setTitleOfThesis(final int i, String title) {
        if (i >= 0 && i < degrees.size() && title != null) {
            degrees.get(i).setTitleOfThesis(title);
        }
    }

    public boolean hasGraduated() {
        return this.graduationYear != -1;
    }

    private boolean canGraduate() {

        if (degrees.size() < 2) {

            return false;

        }
        Degree bachelor = degrees.get(ConstantValues.BACHELOR_TYPE);
        Degree master = degrees.get(ConstantValues.MASTER_TYPE);

        if (bachelor == null || master == null) {

            return false;

        }

        boolean bachelorCredits = bachelor.getCredits() >= ConstantValues.BACHELOR_CREDITS
                && bachelor.getCreditsByType(ConstantValues.MANDATORY) >= ConstantValues.BACHELOR_MANDATORY;

        boolean masterCredits = master.getCredits() >= ConstantValues.MASTER_CREDITS
                && master.getCreditsByType(ConstantValues.MANDATORY) >= ConstantValues.MASTER_MANDATORY;

        boolean bachelorThesis = !bachelor.getTitleOfThesis().equals(ConstantValues.NO_TITLE);

        boolean masterThesis = !master.getTitleOfThesis().equals(ConstantValues.NO_TITLE);

        return bachelorCredits && masterCredits && bachelorThesis && masterThesis;

    }

    public int getStudyYears() {
        if (hasGraduated()) {
            return this.graduationYear - this.startYear;
        }
        return Year.now().getValue() - this.startYear;
    }

    private double getTotalCredits() {
        double total = 0.0;
        for (Degree degree : degrees) {
            if (degree != null) {
                total += degree.getCredits();
            }
        }
        return total;
    }

    public String getBachelorStatus() {
        Degree bachelor = degrees.get(ConstantValues.BACHELOR_TYPE);
        double bachelorCredits = (bachelor != null) ? bachelor.getCredits() : 0.0;
        double mandatoryCredits = (bachelor != null) ? bachelor.getCreditsByType(ConstantValues.MANDATORY) : 0.0;
        List<Double> gpa = (bachelor != null) ? bachelor.getGPA(ConstantValues.ALL) : new ArrayList<>(Arrays.asList(0.0, 0.0, 0.0));
        String title = (bachelor != null) ? bachelor.getTitleOfThesis() : ConstantValues.NO_TITLE;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Bachelor credits: %.1f\n", bachelorCredits));
        
        if (bachelorCredits < ConstantValues.BACHELOR_CREDITS) {
            sb.append(String.format("                  Missing bachelor credits %.1f (%.1f/%.1f)\n",
                    ConstantValues.BACHELOR_CREDITS - bachelorCredits, bachelorCredits, ConstantValues.BACHELOR_CREDITS));
        } else {
            sb.append(String.format("                  Total bachelor credits completed (%.1f/%.1f)\n",
                    bachelorCredits, ConstantValues.BACHELOR_CREDITS));
        }
        
        if (mandatoryCredits < ConstantValues.BACHELOR_MANDATORY) {
            sb.append(String.format("                  Missing mandatory bachelor credits %.1f (%.1f/%.1f)\n",
                    ConstantValues.BACHELOR_MANDATORY - mandatoryCredits, mandatoryCredits, ConstantValues.BACHELOR_MANDATORY));
        } else {
            sb.append(String.format("                  All mandatory bachelor credits completed (%.1f/%.1f)\n",
                    mandatoryCredits, ConstantValues.BACHELOR_MANDATORY));
        }
        
        sb.append(String.format("                  GPA of Bachelor studies: %.2f\n", gpa.get(2)));
        sb.append(String.format("                  Title of BSC Thesis: \"%s\"", title));
        return sb.toString();
    }

    public String getMasterStatus() {
        Degree master = degrees.get(ConstantValues.MASTER_TYPE);
        double masterCredits = (master != null) ? master.getCredits() : 0.0;
        double mandatoryCredits = (master != null) ? master.getCreditsByType(ConstantValues.MANDATORY) : 0.0;
        List<Double> gpa = (master != null) ? master.getGPA(ConstantValues.ALL) : new ArrayList<>(Arrays.asList(0.0, 0.0, 0.0));
        String title = (master != null) ? master.getTitleOfThesis() : ConstantValues.NO_TITLE;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Master credits: %.1f\n", masterCredits));
        
        if (masterCredits < ConstantValues.MASTER_CREDITS) {
            sb.append(String.format("                  Missing master's credits %.1f (%.1f/%.1f)\n",
                    ConstantValues.MASTER_CREDITS - masterCredits, masterCredits, ConstantValues.MASTER_CREDITS));
        } else {
            sb.append(String.format("                  Total master's credits completed (%.1f/%.1f)\n",
                    masterCredits, ConstantValues.MASTER_CREDITS));
        }
        
        if (mandatoryCredits < ConstantValues.MASTER_MANDATORY) {
            sb.append(String.format("                  Missing mandatory master credits %.1f (%.1f/%.1f)\n",
                    ConstantValues.MASTER_MANDATORY - mandatoryCredits, mandatoryCredits, ConstantValues.MASTER_MANDATORY));
        } else {
            sb.append(String.format("                  All mandatory master credits completed (%.1f/%.1f)\n",
                    mandatoryCredits, ConstantValues.MASTER_MANDATORY));
        }
        
        sb.append(String.format("                  GPA of Master studies: %.2f\n", gpa.get(2)));
        sb.append(String.format("                  Title of MSC Thesis: \"%s\"", title));
        return sb.toString();
    }

    public String getGraduationStatus() {
        if (this.hasGraduated()) {
            return "The student has graduated in: " + this.getGraduationYear();
        } else {
            return "The student has not graduated, yet";
        }
    }

    @Override
    public String getIdString() {
        return String.format("Student id: %d", this.id);
    }

    @Override
    public String toString() {
        List<Double> totalGPA = new ArrayList<>();
        double sum = 0.0;
        double count = 0.0;
        for (Degree degree : degrees) {
            if (degree != null) {
                List<Double> gpa = degree.getGPA(ConstantValues.ALL);
                sum += gpa.get(0);
                count += gpa.get(1);
            }
        }
        double average = (count > 0) ? sum / count : 0.0;
        totalGPA.add(sum);
        totalGPA.add(count);
        totalGPA.add(average);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "%s\n", getIdString()));
        sb.append(String.format(Locale.US, "         First name: %s, Last name: %s\n", getFirstName(), getLastName()));
        sb.append(String.format(Locale.US, "         Date of birth: \"%s\"\n", getBirthDate()));
        sb.append(String.format(Locale.US, "         Status: %s\n", getGraduationStatus()));
        sb.append(String.format(Locale.US, "         Start year: %d (studies have lasted for %d years)\n", this.startYear, getStudyYears()));
        sb.append(String.format(Locale.US, "         Total credits: %.1f (GPA = %.2f)\n", getTotalCredits(), totalGPA.get(2)));
        sb.append(String.format(Locale.US, "         " + this.getBachelorStatus())).append("\n");
        sb.append(String.format(Locale.US, "         " + this.getMasterStatus())).append("\n");
        for (Degree degree : degrees) {
            if (degree != null) {
                sb.append(degree.toString());
            }
        }
        return sb.toString();
    }
}
