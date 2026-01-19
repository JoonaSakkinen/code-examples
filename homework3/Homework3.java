
package com.mycompany.homework3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Homework3 {
    public static void main(String[] args) {
        // Step 1: Create a ResponsibleTeacher
        ResponsibleTeacher mickey = new ResponsibleTeacher("Mickey", "Mouse"); // Swapped: fname, lname

        // Step 2: Create an AssistantTeacher
        AssistantTeacher goofy = new AssistantTeacher("Goofy", "The Dog"); // Swapped

        // Step 3: Create a Student
        Student donald = new Student("Donald", "Duck"); // Swapped

        // Step 4: Create Courses
        List<Course> courses = new ArrayList<>();
        courses.add(new Course("Programming 1", 811104, 'P', ConstantValues.MANDATORY, 1, 5.0, true));
        courses.add(new Course("All kinds of basic studies", 112233, 'P', ConstantValues.MANDATORY, 2, 45.0, true));
        courses.add(new Course("More basic studies", 223344, 'A', ConstantValues.MANDATORY, 1, 50.5, true));
        courses.add(new Course("Even more basic studies", 556677, 'A', ConstantValues.OPTIONAL, 3, 50.0, true));
        courses.add(new Course("Final basic studies", 123123, 'A', ConstantValues.MANDATORY, 4, 50.5, true));
        courses.add(new Course("Programming 2", 616161, 'A', ConstantValues.MANDATORY, 3, 25.0, true));
        courses.add(new Course("All kinds of master studies", 717171, 'P', ConstantValues.OPTIONAL, 2, 45.0, true));
        courses.add(new Course("More master studies", 818181, 'A', ConstantValues.MANDATORY, 1, 25.0, true));
        courses.add(new Course("Even more master studies", 919191, 'S', ConstantValues.MANDATORY, 3, 20.0, true));
        courses.add(new Course("Extra master studies", 666666, 'S', ConstantValues.OPTIONAL, 5, 8.0, false));
        courses.add(new Course("Final master studies", 888888, 'S', ConstantValues.MANDATORY, 5, 18.0, false));

        // Step 5: Create DesignatedCourse objects
        List<DesignatedCourse> designatedCourses = new ArrayList<>();
        designatedCourses.add(new DesignatedCourse(courses.get(0), true, 2023)); // Programming 1
        designatedCourses.add(new DesignatedCourse(courses.get(5), false, 2023)); // Programming 2
        designatedCourses.add(new DesignatedCourse(courses.get(2), true, 2023)); // More basic studies

        // Step 6: Set courses for Mickey
        mickey.setCourses(Arrays.asList(designatedCourses.get(0), designatedCourses.get(1)));

        // Step 7: Set courses for Goofy
        goofy.setCourses(Arrays.asList(designatedCourses.get(1), designatedCourses.get(2)));

        // Step 8: Set payments for teachers
        MonthlyPayment mickeySalary = new MonthlyPayment();
        mickeySalary.setSalary(4450.0);
        mickey.setPayment(mickeySalary);

        HourBasedPayment goofyWage = new HourBasedPayment();
        goofyWage.setEurosPerHour(44.0);
        goofyWage.setHours(10.0);
        goofy.setPayment(goofyWage);

        // Step 9: Print ResponsibleTeacher details
        System.out.println("Step 9: ResponsibleTeacher Details");
        System.out.println(mickey.toString());

        // Step 10: Print AssistantTeacher details
        System.out.println("Step 10: AssistantTeacher Details");
        System.out.println(goofy.toString());

        // Step 11: Create StudentCourse objects
        List<StudentCourse> studentCourses = new ArrayList<>();
        studentCourses.add(new StudentCourse(courses.get(0), 1, 2013)); // Programming 1
        studentCourses.add(new StudentCourse(courses.get(1), 1, 2014)); // All kinds of basic studies
        studentCourses.add(new StudentCourse(courses.get(2), 1, 2015)); // More basic studies
        studentCourses.add(new StudentCourse(courses.get(3), 4, 2016)); // Even more basic studies
        studentCourses.add(new StudentCourse(courses.get(4), 5, 2017)); // Final basic studies
        studentCourses.add(new StudentCourse(courses.get(5), 1, 2018)); // Programming 2
        studentCourses.add(new StudentCourse(courses.get(6), 1, 2019)); // All kinds of master studies
        studentCourses.add(new StudentCourse(courses.get(7), 2, 2020)); // More master studies
        studentCourses.add(new StudentCourse(courses.get(8), 0, 2021)); // Even more master studies
        studentCourses.add(new StudentCourse(courses.get(9), ConstantValues.GRADE_ACCEPTED, 2021)); // Extra master studies
        studentCourses.add(new StudentCourse(courses.get(10), ConstantValues.GRADE_FAILED, 2022)); // Final master studies

        // Step 12: Create bachelor course list
        List<StudentCourse> bachelorCourses = studentCourses.subList(0, 5);

        // Step 13: Create master course list
        List<StudentCourse> masterCourses = studentCourses.subList(5, 11);

        // Step 14: Set bachelor's degree title
        donald.setDegreeTitle(ConstantValues.BACHELOR_TYPE, "Bachelor of Science");

        // Step 15: Set master's degree title
        donald.setDegreeTitle(ConstantValues.MASTER_TYPE, "Master of Science");

        // Step 16: Set bachelor's thesis title
        donald.setTitleOfThesis(ConstantValues.BACHELOR_TYPE, "Bachelor thesis title");

        // Step 17: Set master's thesis title
        donald.setTitleOfThesis(ConstantValues.MASTER_TYPE, "Masters thesis title");

        // Step 18: Add bachelor courses
        donald.addCourses(ConstantValues.BACHELOR_TYPE, bachelorCourses);

        // Step 19: Add master courses
        donald.addCourses(ConstantValues.MASTER_TYPE, masterCourses);

        // Step 20: Set student's start year
        donald.setStartYear(2001);

        // Step 21: Attempt to set graduation year
        donald.setGraduationYear(2020); // Expected to fail due to insufficient master credits

        // Step 22: Print student details
        System.out.println("Step 22: Student Details");
        System.out.println(donald.toString());

        // Step 23: Set student's birth date
        donald.setBirthDate("230498-045T");

        // Step 24: Update bachelor's thesis title
        donald.setTitleOfThesis(ConstantValues.BACHELOR_TYPE, "Christmas - The most wonderful time of the year");

        // Step 25: Update master's thesis title
        donald.setTitleOfThesis(ConstantValues.MASTER_TYPE, "Dreaming of a white Christmas");

        // Step 26: Update grade for Even more master studies (919191S)
        studentCourses.get(8).setGrade(3);

        // Optional: Update grade for Final master studies (888888S) to match PDF's 324.0 total credits
        studentCourses.get(10).setGrade(ConstantValues.GRADE_ACCEPTED);

        // Step 27: Set graduation year again
        donald.setGraduationYear(2020); // Should succeed now

        // Step 28: Print final student details
        System.out.println("Step 28: Student Details");
        System.out.println(donald.toString());
        
        System.out.println("DEBUGGING");
        
        Degree testD = new Degree();
        
        Character c = 'A';
        
        System.out.println("Character1: " + c);
        
        StudentCourse sc1 = new StudentCourse(new Course("zyxjlcjxcn", 731948, c, 1, 2, 35.0, true), 1, 2019);
        
        
        sc1.getCourse().setCourseCode(724412, 'A');
        
        
        testD.addStudentCourse(sc1);
        
        System.out.println("DEBUGGING");
        
        System.out.println(donald.getBirthDate());
        
        donald.setBirthDate("210215A475B");
        
        System.out.println(donald.getBirthDate());
        
        //System.out.println(donald.toString());
        
        System.out.println("DEBUGGING");
        
        Student student007 = new Student("Hessu", "Hopo");
        
        student007.setFirstName( "Donald" );
        student007.setLastName( "Minnie" );
        
        System.out.println(student007.toString());
        
    }
}