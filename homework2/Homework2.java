package test.homework2;

public class Homework2 {
    public static void main(String[] args) {
        // Step 1: Create a student using the constructor with no parameters
        Student student = new Student();

        // Step 2: Create 11 Courses
        Course course1 = new Course("Programming 1", 811104, 'P', ConstantValues.MANDATORY, 1, 5.0, true);
        Course course2 = new Course("All kinds of basic studies", 112233, 'P', ConstantValues.MANDATORY, 2, 45.0, true);
        Course course3 = new Course("More basic studies", 223344, 'a', ConstantValues.MANDATORY, 1, 50.5, true);
        Course course4 = new Course("Even more basic studies", 556677, 'a', ConstantValues.OPTIONAL, 3, 50.0, true);
        Course course5 = new Course("Final basic studies", 123123, 'A', ConstantValues.MANDATORY, 4, 50.5, true);
        Course course6 = new Course("Programming 2", 616161, 'A', ConstantValues.MANDATORY, 3, 25.0, true);
        Course course7 = new Course("All kinds of master studies", 717171, 'P', ConstantValues.OPTIONAL, 2, 45.0, true);
        Course course8 = new Course("More master studies", 818181, 'A', ConstantValues.MANDATORY, 1, 25.0, true);
        Course course9 = new Course("Even more master studies", 919191, 'S', ConstantValues.MANDATORY, 3, 20.0, true);
        Course course10 = new Course("Extra master studies", 666666, 'S', ConstantValues.OPTIONAL, 5, 8.0, false);
        Course course11 = new Course("Final master studies", 888888, 'S', ConstantValues.MANDATORY, 5, 18.0, false);

        // Step 3: Create StudentCourses from the courses
        StudentCourse sc1 = new StudentCourse(course1, 1, 2013);
        StudentCourse sc2 = new StudentCourse(course2, 1, 2014);
        StudentCourse sc3 = new StudentCourse(course3, 1, 2015);
        StudentCourse sc4 = new StudentCourse(course4, 4, 2016);
        StudentCourse sc5 = new StudentCourse(course5, 5, 2017);
        StudentCourse sc6 = new StudentCourse(course6, 1, 2018);
        StudentCourse sc7 = new StudentCourse(course7, 1, 2019);
        StudentCourse sc8 = new StudentCourse(course8, 2, 2020);
        StudentCourse sc9 = new StudentCourse(course9, 0, 2021);
        StudentCourse sc10 = new StudentCourse(course10, ConstantValues.GRADE_ACCEPTED, 2021);
        StudentCourse sc11 = new StudentCourse(course11, ConstantValues.GRADE_FAILED, 2022);

        // Step 4: Create an array of bachelor StudentCourses (first five)
        StudentCourse[] bachelorCourses = {sc1, sc2, sc3, sc4, sc5};

        // Step 5: Create an array of master StudentCourses (remaining six)
        StudentCourse[] masterCourses = {sc6, sc7, sc8, sc9, sc10, sc11};

        // Step 6: Set the degreeTitle of the bachelor studies
        student.setDegreeTitle(ConstantValues.BACHELOR_TYPE, "Bachelor of Science");

        // Step 7: Set the degreeTitle of the master studies
        student.setDegreeTitle(ConstantValues.MASTER_TYPE, "Master of Science");

        // Step 8: Set the title of the bachelor thesis
        student.setTitleOfThesis(ConstantValues.BACHELOR_TYPE, "Bachelor thesis title");

        // Step 9: Set the title of the master thesis
        student.setTitleOfThesis(ConstantValues.MASTER_TYPE, "Masters thesis title");

        // Step 10: Add the bachelor courses to bachelor studies
        for (StudentCourse sc : bachelorCourses) {
            student.addCourse(ConstantValues.BACHELOR_TYPE, sc);
        }
        // Step 11: Add the master courses to master studies
        for (StudentCourse sc : masterCourses) {
            student.addCourse(ConstantValues.MASTER_TYPE, sc);
        }

        // Step 12: Set the start year of the student to 2001
        student.setStartYear(2001);

        // Step 13: Set graduation year of the student to 2020
        student.setGraduationYear(2020);

        // Step 14: Set the first name of the student to "Donald"
        student.setFirstName("Donald");

        // Step 15: Set the last name of the student to "Duck"
        student.setLastName("Duck");

        // Step 16: Print the details of the student using toString
        System.out.println(student.toString());

        // Step 17: Set birthdate of the student to "230498-045T"
        student.setPersonId("230498-045T");

        // Step 18: Set the title of the bachelor thesis
        student.setTitleOfThesis(ConstantValues.BACHELOR_TYPE, "Christmas - The most wonderful time of the year");

        // Step 19: Set the title of the master thesis
        student.setTitleOfThesis(ConstantValues.MASTER_TYPE, "Dreaming of a white Christmas");

        // Step 20: Print the degrees of the student
        System.out.println("------------------------------------------------------------------------");
        
        student.printDegrees();

        // Step 21: Set the grade of the course 919191S to 3
        for (StudentCourse sc : masterCourses) {
            if (sc.getCourse().getCourseCode().equals("919191S")) {
                sc.setGrade(3);
                break;
            }
        }

        // Step 22: Print the details of the student using toString
        System.out.println(student.toString());

        // Step 23: Print the degrees of the student
        student.printDegrees();

        // Step 24: Print the courses of the student
        student.printCourses();

        // Step 25: Set the grade of the course 888888S to 'X'
        for (StudentCourse sc : masterCourses) {
            if (sc.getCourse().getCourseCode().equals("888888S")) {
                sc.setGrade('X');
                break;
            }
        }

        // Step 26: Print the details of the StudentCourse 888888S
        for (StudentCourse sc : masterCourses) {
            if (sc.getCourse().getCourseCode().equals("888888S")) {
                System.out.println(sc.toString());
                break;
            }
        }

        // Step 27: Set the grade of the course 888888S to 'a'
        for (StudentCourse sc : masterCourses) {
            if (sc.getCourse().getCourseCode().equals("888888S")) {
                sc.setGrade('a');
                break;
            }
        }

        // Step 28: Print the details of the StudentCourse 888888S
        for (StudentCourse sc : masterCourses) {
            if (sc.getCourse().getCourseCode().equals("888888S")) {
                System.out.println(sc.toString());
                break;
            }
        }

        // Step 29: Set the grade of the course 811104P to 6
        for (StudentCourse sc : bachelorCourses) {
            if (sc.getCourse().getCourseCode().equals("811104P")) {
                sc.setGrade(6);
                break;
            }
        }

        // Step 30: Print the details of the StudentCourse 811104P
        for (StudentCourse sc : bachelorCourses) {
            if (sc.getCourse().getCourseCode().equals("811104P")) {
                System.out.println(sc.toString());
                break;
            }
        }

        // Step 31: Set the grade of the course 811104P to 5
        for (StudentCourse sc : bachelorCourses) {
            if (sc.getCourse().getCourseCode().equals("811104P")) {
                sc.setGrade(5);
                break;
            }
        }

        // Step 32: Print the details of the StudentCourse 811104P
        for (StudentCourse sc : bachelorCourses) {
            if (sc.getCourse().getCourseCode().equals("811104P")) {
                System.out.println(sc.toString());
                break;
            }
        }
        System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
        System.out.println(student.toString());
        PersonID pp = new PersonID();
        System.out.println(pp.setPersonID("230392-227A"));
        student.setBirthDate("230392-227A");
        
        Course c1 = new Course("orlfazfrac", 227592, 'P', 1, 4, 11.0, false);
        
        System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
        System.out.println(student.toString());
        System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
        
        Course c2 = new Course("giunwapxpj", 54249, 'P', 1, 2, 15.0, true);  
        StudentCourse sc22   = new StudentCourse(c2, 1, 2013);
        student.addCourse(0, sc22);
        System.out.println(student.toString());
        
        //Calling isCourseCompleted( [54249P (15.00 cr), "giunwapxpj". Mandatory, period: 2.] Year: 2013, Grade: 1.] )
        
    }
}