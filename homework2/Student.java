package test.homework2;

import java.time.Year;
import java.util.Locale;

public class Student {
    private String firstName;
    private String lastName;
    private int id;
    private int startYear;
    private int graduationYear;
    private String birthDate;
    private int degreeCount;
    private Degree[] degrees;

    public Student() {
        this.firstName = ConstantValues.NO_NAME;
        this.lastName = ConstantValues.NO_NAME;
        this.id = getRandomId();
        this.startYear = Year.now().getValue();
        this.graduationYear = -1;
        this.birthDate = ConstantValues.NO_BIRTHDATE;
        this.degreeCount = 3;
        this.degrees = new Degree[3];
        for (int i = 0; i < 3; i++) {
            this.degrees[i] = new Degree();
        }
    }

    public Student(String lname, String fname) {
        this();
        setLastName(lname);
        setFirstName(fname);
    }

    public String getLastName() {
        if(this.lastName != null){
            return this.lastName;
        }
        return ConstantValues.NO_NAME;
    }

    public void setLastName(String lastName) {
        if (lastName != null) {
            this.lastName = lastName;
        }
    }

    public String getFirstName() {
        if(this.firstName != null){
            return this.firstName;
        }
        return ConstantValues.NO_NAME;
    }

    public void setFirstName(String firstName) {
        if (firstName != null) {
            this.firstName = firstName;
        }
    }

    public int getId() {
        return this.id;
    }

    public void setId(final int id) {
        if (id >= ConstantValues.MIN_ID && id <= ConstantValues.MAX_ID) {
            this.id = id;
        }
    }
    
    public String getBirthDate() {
        if (this.birthDate != null){
            return this.birthDate;
        }
        return ConstantValues.NO_BIRTHDATE;
    }

    public String setBirthDate(String personId) {
        if (personId == null) {
            return "No change";
        }
        PersonID validator = new PersonID();
        String result = validator.setPersonID(personId);
        if (result.equals("Ok")) {
            this.birthDate = validator.getBirthDate();
            return this.birthDate;
        }
        return "No change";
    }
    
    public int getStartYear() {
        return this.startYear;
    }

    public void setStartYear(final int startYear) {
        if (startYear > 2000 && startYear <= Year.now().getValue()) {
            this.startYear = startYear;
        }
    }

    public int getGraduationYear() {
        return this.graduationYear;
    }

    public String setGraduationYear(final int graduationYear) {
        int currentYear = Year.now().getValue();
        if (canGraduate()) {
            if (graduationYear >= this.startYear && graduationYear <= currentYear) {

                this.graduationYear = graduationYear;
                return "Ok";
            } else {
                return "Check graduation year";
            }
        } else {
            return "Check amount of required credits";
        }
    }

    private boolean canGraduate() {
        Degree bachelor = degrees[ConstantValues.BACHELOR_TYPE];
        Degree master = degrees[ConstantValues.MASTER_TYPE];
        boolean bachelorValid = bachelor.getCredits() >= ConstantValues.BACHELOR_CREDITS &&
                               !bachelor.getTitleOfThesis().equals(ConstantValues.NO_TITLE);
        boolean masterValid = master.getCredits() >= ConstantValues.MASTER_CREDITS &&
                             !master.getTitleOfThesis().equals(ConstantValues.NO_TITLE);
        return bachelorValid && masterValid;
    }

    public boolean hasGraduated() {
        return this.graduationYear != -1;
    }

    public int getStudyYears() {
        if (hasGraduated()) {
            return this.graduationYear - this.startYear;
        }
        return Year.now().getValue() - this.startYear;
    }

    public void setDegreeTitle(final int i, String dName) {
        if (i >= 0 && i < degreeCount && dName != null) {
            degrees[i].setDegreeTitle(dName);
        }
    }

    public boolean addCourse(final int i, StudentCourse course) {
        if (i >= 0 && i < degreeCount && course != null) {
            return degrees[i].addStudentCourse(course);
        }
        return false;
    }
    
    public int addCourses(final int i, StudentCourse[] courses) {
        int count = 0;
        if (i >= 0 && i < degreeCount && courses != null) {
            for (StudentCourse course : courses) {
                if(course != null && count < 49) {
                    if(addCourse(i, course)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public void printCourses() {
        for (int i = 0; i < degreeCount; i++) {
            degrees[i].printCourses();
        }
    }

    public void printDegrees() {
        for (int i = 0; i < degreeCount; i++) {
            System.out.println(degrees[i].toString());
        }
    }

    public void setTitleOfThesis(final int i, String title) {
        if (i >= 0 && i < 3 && title != null) {
            degrees[i].setTitleOfThesis(title);
        }
    }

    public String getTitleOfThesis(final int i) {
        if (i >= 0 && i < 3) {
            return degrees[i].getTitleOfThesis();
        }
        return ConstantValues.NO_TITLE;
    }

    public String setPersonId(final String personId) {
        PersonID person = new PersonID();
        String result = person.setPersonID(personId);
        if (result.equals("Ok")) {
            this.birthDate = person.getBirthDate();
        }
        return result;
    }

    private int getRandomId() {
        return (int) (Math.random() * (ConstantValues.MAX_ID - ConstantValues.MIN_ID + 1)) + ConstantValues.MIN_ID;
    }

    private double getTotalCredits() {
        double total = 0.0;
        for (Degree myDegree : degrees) {
            if(myDegree.getCredits() > 0.0) {
                total += myDegree.getCredits();
            }
        }
        return total;
    }
    
    public String getBachelorStatus() {
        double bachelorCredits = this.degrees[ConstantValues.BACHELOR_TYPE].getCredits();
        if (bachelorCredits >= 180.0) {
            return "              Total bachelor credits completed (" + bachelorCredits + "/180.0)";
        } else {
            return "              Missing bachelor's credits " + (180.0 - bachelorCredits) + " (" + bachelorCredits + "/180.0)";
        }
    }
    
    public String getMasterStatus() {
        double masterCredits = this.degrees[ConstantValues.MASTER_TYPE].getCredits();
        if (masterCredits >= 120.0) {
            return "              Total master's credits completed (" + masterCredits + "/120.0)";
        } else {
            return "              Missing master's credits " + (120.0 - masterCredits) + " (" + masterCredits + "/120.0)";
        }
    }
    
    public String getGraduationStatus() {
        if (this.hasGraduated()) {
            return "The student has graduated in " + String.valueOf(this.getGraduationYear());
        } else {
            return "The student has not graduated, yet";
        }
    }
    
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "Student id: %d\n", this.id));
        sb.append(String.format(Locale.US, "       First name: %s, Last name: %s\n", this.firstName, this.lastName));
        sb.append(String.format(Locale.US, "       Date of birth: \"%s\"\n", this.birthDate));
        sb.append(String.format(Locale.US, "       Status: %s%n", this.getGraduationStatus()));
        sb.append(String.format(Locale.US, "       Start year: %d (studies have lasted for %d years)\n", this.startYear, getStudyYears()));
        sb.append(String.format(Locale.US, "       Total credits: %.2f\n", getTotalCredits()));
        sb.append(String.format(Locale.US, "       Bachelor credits: %.2f\n", this.degrees[ConstantValues.BACHELOR_TYPE].getCredits()));
        sb.append(String.format(Locale.US, this.getBachelorStatus() + "\n"));
        sb.append(String.format(Locale.US, "              Title of BSc Thesis: \"%s\"%n", degrees[ConstantValues.BACHELOR_TYPE].getTitleOfThesis()));
        sb.append(String.format(Locale.US, "       Master credits: %.2f\n", this.degrees[ConstantValues.MASTER_TYPE].getCredits()));
        sb.append(String.format(Locale.US, this.getMasterStatus() + "\n"));
        sb.append(String.format(Locale.US, "              Title of MSc Thesis: \"%s\"%n", degrees[ConstantValues.MASTER_TYPE].getTitleOfThesis()));
        
        return sb.toString();
    }
}