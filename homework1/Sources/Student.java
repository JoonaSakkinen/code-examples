package dev.m3s.programming2.homework1;

import java.time.Year;

public class Student {

    private String firstName;
    private String lastName;
    private int id;
    private double bachelorCredits;
    private double masterCredits;
    private String titleOfMastersThesis;
    private String titleOfBachelorsThesis;
    private int startYear;
    private int graduationYear;
    private String birthDate;

    public Student() {
        this.firstName = ConstantValues.NO_NAME;
        this.lastName = ConstantValues.NO_NAME;
        this.id = getRandomId(); // Default value, min = 0, max = 100
        this.bachelorCredits = 0.0; // Minimum 180 credits required
        this.masterCredits = 0.0; // Minimum 120 credits required
        this.titleOfMastersThesis = ConstantValues.NO_TITLE;
        this.titleOfBachelorsThesis = ConstantValues.NO_TITLE;
        this.startYear = Integer.valueOf(Year.now().toString()); // Default, current year <= startYear <= current year
        this.graduationYear = -1; // Will be set if student graduates, -1 is never possible year so it is assigned to mean "not set".
        this.birthDate = ConstantValues.NO_BIRTHDATE;
    }

    public Student(String firstName, String lastName) {
        this();
        if (firstName != null) {
            this.firstName = firstName;
        }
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

    public int getId() {
        return this.id;
    }

    public void setId(final int id) {
        if (id >= 0 && id <= 100) {
            this.id = id;
        }
    }

    public double getBachelorCredits() {
        return bachelorCredits;
    }

    public void setBachelorCredits(final double bachelorCredits) {
        if (bachelorCredits >= 0.0 && bachelorCredits <= 300.0) {
            this.bachelorCredits = bachelorCredits;
        }
    }
    
    public String getBachelorStatus() {
        if (this.bachelorCredits >= 180.0) {
            return " ==> All required bachelor credits completed (" + this.bachelorCredits + "/180.0)";
        } else {
            return " ==>  Missing bachelor credits " + (180.0 - this.bachelorCredits) + " (" + this.bachelorCredits + "/180.0)";
        }
    }

    public double getMasterCredits() {
        return masterCredits;
    }

    public void setMasterCredits(final double masterCredits) {
        if (masterCredits >= 0.0 && masterCredits <= 300.0) {
            this.masterCredits = masterCredits;
        }
    }
    
    public String getMasterStatus() {
        if (this.masterCredits >= 120.0) {
            return " ==> All required master credits completed (" + this.masterCredits + "/120.0)";
        } else {
            return " ==>  Missing master credits " + (120.0 - this.masterCredits) + " (" + this.masterCredits + "/120.0)";
        }
    }

    // New Methods from the second table
    public String getTitleOfMastersThesis() {
        return this.titleOfMastersThesis;
    }

    public void setTitleOfMastersThesis(String title) {
        if (title != null) {
            this.titleOfMastersThesis = title;
        }
    }

    public String getTitleOfBachelorsThesis() {
        return this.titleOfBachelorsThesis;
    }

    public void setTitleOfBachelorsThesis(String title) {
        if (title != null) {
            this.titleOfBachelorsThesis = title;
        }
    }

    public int getStartYear() {
        return startYear;
    }

    public void setStartYear(final int startYear) {
        int currentYear = Integer.valueOf(Year.now().toString());
        if (startYear >= 2000 && startYear <= currentYear) {
            this.startYear = startYear;
        }
    }

    public int getGraduationYear() {
        return graduationYear;
    }

    public String setGraduationYear(final int graduationYear) {
        int currentYear = Integer.valueOf(Year.now().toString());
        if (graduationYear >= this.startYear && graduationYear <= currentYear) {
            if (this.canGraduate()) {
                this.graduationYear = graduationYear;
                return "Ok";
            } else {
                return "Check the required studies";
            }
        } else {
            return "Check graduation year";
        }
    }
    
    public String getGraduationStatus() {
        if (this.hasGraduated()) {
            return "The student has graduated in: " + String.valueOf(this.getGraduationYear());
        } else {
            return "The student has not graduated, yet";
        }
    }

    public boolean hasGraduated() {
        // Check if the student's graduation year is set, thus have graduated.
        return this.getGraduationYear() != -1;
    }

    private boolean canGraduate() {
        // Check if the student can graduate based on credits and theses
        boolean bachelorEligible = bachelorCredits >= ConstantValues.BACHELOR_CREDITS && (titleOfBachelorsThesis != null && !titleOfBachelorsThesis.equals(ConstantValues.NO_TITLE));
        boolean masterEligible = masterCredits >= ConstantValues.MASTER_CREDITS && (titleOfMastersThesis != null && !titleOfMastersThesis.equals(ConstantValues.NO_TITLE));
        return bachelorEligible && masterEligible;
    }

    public int getStudyYears() {
        if (this.hasGraduated()) {
            return graduationYear - startYear;
        }
        return 0; // Default if years are not set
    }
    
    public String getStudyTimeline() {
        if (this.hasGraduated()) {
            return this.startYear + " (studies lasted for " + (this.graduationYear - this.startYear) + " years)";
        } else {
            return this.startYear + " (studies have lasted for " + (Integer.valueOf(Year.now().toString()) - this.startYear) + " years)";
        }
    }

    private int getRandomId() {
        // Generate a random integer between 1 and 100 (inclusive)
        return (int) (Math.random() * 100) + 1;
    }

    public String toString() {

        return String.format(
                "Student id: %d%n"
                + "FirstName: %s, LastName: %s%n"
                + "Date of birth: %s%n"
                + "Status: %s%n"
                + "StartYear: %s%n"
                + "BachelorCredits: %s %s%n"
                + "TitleOfBachelorThesis: \"%s\"%n"
                + "MasterCredits: %s %s%n"
                + "TitleOfMastersThesis: \"%s\"",
                this.id,
                this.firstName,
                this.lastName,
                "\"" + this.birthDate + "\"",
                this.getGraduationStatus(),
                this.getStudyTimeline(),
                this.bachelorCredits,
                this.getBachelorStatus(),
                this.titleOfBachelorsThesis,
                this.masterCredits,
                this.getMasterStatus(),
                this.titleOfMastersThesis
        );

    }

    public String setPersonId(final String personId) {
        if (checkPersonIDNumber(personId)) {
            String birthDateV = personIDToDate(personId);
            boolean isBirthDay = checkBirthdate(birthDateV);
            boolean isValidChar = checkValidCharacter(personId);
            if (isBirthDay) {
                if (isValidChar) {
                    this.birthDate = birthDateV;
                    return "Ok";
                } else {
                    return ConstantValues.INCORRECT_CHECKMARK;
                }
            } else {
                return ConstantValues.INVALID_BIRTHDAY;
            }
        } else {
            return ConstantValues.INVALID_BIRTHDAY;
        }

    }

    // Private helper methods
    private String personIDToDate(String personId) {
        char letters[] = personId.toCharArray();
        char date[] = new char[2];
        date[0] = letters[0];
        date[1] = letters[1];

        char month[] = new char[2];
        month[0] = letters[2];
        month[1] = letters[3];

        char year[] = new char[4];
        year[0] = letters[4];
        year[1] = letters[5];

        char eighteen = 43; //represents "+" for social security numbers of 1800 century.
        char nineteen = 45; //represents "-" for social security numbers of 1900 century.
        char twenieth = 65; //represents "A" for social security numbers of 2000 century.

        String preNumbers = "";

        if (letters[6] == eighteen) {
            preNumbers = "18";
        }

        if (letters[6] == nineteen) {
            preNumbers = "19";
        }

        if (letters[6] == twenieth) {
            preNumbers = "20";
        }

        // Returns formulated correct format birthday from personId. dd.mm.yyyy
        return String.valueOf(date) + "." + String.valueOf(month) + "." + preNumbers + String.valueOf(year);
    }

    private boolean checkPersonIDNumber(final String personId) {
        if (personId == null || personId.length() != 11) {
            return false;
        }
        // Check century character (e.g., '+', '-', 'A')
        char centuryChar = personId.charAt(6);
        return centuryChar == '+' || centuryChar == '-' || centuryChar == 'A';
    }

    private boolean checkLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    private boolean checkValidCharacter(final String personId) {
        // Check if personId is null or not in the correct format (ddmmyy-ciiiX, 11 characters)
        if (personId == null || personId.length() != 11) {
            return false;
        }

        // Extract the first 6 digits (ddmmyy) and the individual number (iii, positions 7-9)
        String numericPart = personId.substring(0, 6) + personId.substring(7, 10); // e.g., "131052308"
        try {
            // Parse the nine-digit number
            long number = Long.parseLong(numericPart); // Use long to handle large numbers safely
            // Calculate the remainder when divided by 31
            int remainder = (int) (number % 31);

            // Map the remainder to the control character using the provided table
            char expectedControlChar;
            if (remainder >= 0 && remainder <= 9) {
                expectedControlChar = (char) ('0' + remainder); // 0-9 maps to '0'-'9'
            } else {
                // Map remainders 10-30 to letters A-Y
                char[] controlChars = {
                    'A', 'B', 'C', 'D', 'E', 'F', 'H', 'J', 'K', 'L', 'M',
                    'N', 'P', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y'
                };
                expectedControlChar = controlChars[remainder - 10];
            }

            // Get the actual control character (last character of personId)
            char actualControlChar = personId.charAt(10);

            // Compare the expected and actual control characters
            return expectedControlChar == actualControlChar;
        } catch (NumberFormatException e) {
            // If numericPart can't be parsed as a number, return false
            return false;
        }
    }

    private boolean checkBirthdate(final String date) {
        // Check if the date is null or doesn't match the dd.mm.yyyy format
        if (date == null || !date.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
            return false;
        }
        try {
            // Split the date string into day, month, and year using the dot as a delimiter
            String[] parts = date.split("\\.");
            int day = Integer.parseInt(parts[0]);   // dd
            int month = Integer.parseInt(parts[1]); // mm
            int year = Integer.parseInt(parts[2]);  // yyyy

            // Validate month and day ranges
            if (month < 1 || month > 12 || day < 1) {
                return false;
            }

            // Define days in each); month
            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            // Adjust February for leap years
            if (month == 2 && checkLeapYear(year)) {
                daysInMonth[1] = 29;
            }

            // Check if the day is valid for the given month
            return day <= daysInMonth[month - 1];
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return false;
        }
    }
}
