/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Project/Maven2/JavaApp/src/main/java/${packagePath}/${mainClassName}.java to edit this template
 */
package test.homework1;

/**
 *
 * @author Uusi Omistaja
 */
public class Homework1 {

    public static void main(String[] args) {
        /*Student first_student = new Student();
        first_student.setFirstName("Donald");
        first_student.setLastName("Duck");
        Student second_student = new Student("Mickey", "Mouse");
        Student third_student = new Student("Minnie", "Mouse");*/

        // Step 1: Create the first student using the default constructor
        Student firstStudent = new Student();

        // Step 2: Create the second student with first name "Mickey" and last name "Mouse"
        Student secondStudent = new Student("Mickey", "Mouse");

        // Step 3: Create the third student with first name "Minnie" and last name "Mouse"
        Student thirdStudent = new Student("Minnie", "Mouse");

        // Step 4: Set the first name of the first student to "Donald"
        firstStudent.setFirstName("Donald");

        // Step 5: Set the last name of the first student to "Duck"
        firstStudent.setLastName("Duck");

        // Step 6: Set the bachelor credits of the first student to 120
        firstStudent.setBachelorCredits(120.0);

        // Step 7: Set the master credits of the first student to 180
        firstStudent.setMasterCredits(180.0);

        // Step 8: Set the title of the master's thesis for the first student
        firstStudent.setTitleOfMastersThesis("Masters thesis title");

        // Step 9: Set the title of the bachelor's thesis for the first student
        firstStudent.setTitleOfBachelorsThesis("Bachelor thesis title");

        // Step 10: Set the start year of the first student to 2001
        firstStudent.setStartYear(2001);

        // Step 11: Set the graduation year of the first student to 2020
        firstStudent.setGraduationYear(2020);

        // Step 12: Set the person ID for the second student to "221199-123A"
        System.out.println("Setting person ID for second student (221199-123A): " + secondStudent.setPersonId("221199-123A"));

        // Step 13: Set the title of the bachelor's thesis for the second student
        secondStudent.setTitleOfBachelorsThesis("A new exciting purpose of life");

        // Step 14: Set the bachelor credits of the second student to 65
        secondStudent.setBachelorCredits(65.0);

        // Step 15: Set the master credits of the second student to 22
        secondStudent.setMasterCredits(22.0);

        // Step 16: Set the person ID for the third student to "111111-3334"
        System.out.println("Setting person ID for third student (111111-3334): " + thirdStudent.setPersonId("111111-3334"));

        // Step 17: Set the bachelor credits of the third student to 215
        thirdStudent.setBachelorCredits(215.0);

        // Step 18: Set the master credits of the third student to 120
        thirdStudent.setMasterCredits(120.0);

        // Step 19: Set the title of the master's thesis for the third student
        thirdStudent.setTitleOfMastersThesis("Christmas - The most wonderful time of the year");

        // Step 20: Set the title of the bachelor's thesis for the third student
        thirdStudent.setTitleOfBachelorsThesis("Dreaming of a white Christmas");

        // Step 21: Set the start year of the third student to 2018
        thirdStudent.setStartYear(2018);

        // Step 22: Set the graduation year of the third student to 2022
        System.out.println("Setting graduation year for third student: " + thirdStudent.setGraduationYear(2022));

        // Step 23: Print the details of the first student
        System.out.println("\nFirst Student Details:");
        System.out.println(firstStudent.toString());

        // Step 24: Print the details of the second student
        System.out.println("\nSecond Student Details:");
        System.out.println(secondStudent.toString());

        // Step 25: Print the details of the third student
        System.out.println("\nThird Student Details:");
        System.out.println(thirdStudent.toString());

        // Step 26: Print the output when setting person ID "This is a string" to one of the students
        System.out.println("\nSetting person ID 'This is a string' to first student: " + firstStudent.setPersonId("This is a string"));

        // Step 27: Print the output when setting person ID "320187-1234" to one of the students
        System.out.println("Setting person ID '320187-1234' to first student: " + firstStudent.setPersonId("320187-1234"));

        // Step 28: Print the output when setting person ID "11111111-3334" to one of the students
        System.out.println("Setting person ID '11111111-3334' to first student: " + firstStudent.setPersonId("11111111-3334"));

        // Step 29: Print the output when setting person ID "121298-830A" to one of the students
        System.out.println("Setting person ID '121298-830A' to first student: " + firstStudent.setPersonId("121298-830A"));
        System.out.println(firstStudent.getStudyYears());
        firstStudent.setStartYear(2007);
        System.out.println(firstStudent.getStudyYears());
        System.out.println(firstStudent.setGraduationYear(2019));
    }
}
