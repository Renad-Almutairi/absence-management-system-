package absencemanagementsystem;

import java.util.Scanner;

public class AbsenceManagementSystem {
    //===============================================================================
    // PROGRAMMER 1: INPUT AND CONDITIONS
    //===============================================================================
   

    
    // ------ Constants ------

    static final int MAX_COURSES = 10;            // maximum number of courses
    static final int SEMESTER_WEEKS = 15;         // number of weeks in a semester
    static final double WARNING_LIMIT = 20.0;     // warning starts at 20%
    static final double DEPRIVATION_LIMIT = 25.0; // deprivation at 25%

    // ------ Storage ------
    static Scanner input = new Scanner(System.in);
    static String[] courseNames = new String[MAX_COURSES]; // course names
    static int[] totalHours = new int[MAX_COURSES];        // total hours in the semester
    static int[] absentHours = new int[MAX_COURSES];       // absence hours
    static int courseCount = 0;                            // courses added so far

    // ------ Main menu (switch) ------
    public static void main(String[] args) {
        int choice;
            System.out.println("========================================");
            System.out.println("      Absence Management System      ");
            System.out.println("========================================");
            System.out.println("----------- Main Menu -----------");
            
        do {
            
            System.out.println("1. Add course");
            System.out.println("2. Show results");
            System.out.println("3. Exit");
            choice = readInt("Choose: ");   // safe read: letters will not crash the program

            // Executes the option chosen by the user
            switch (choice) {
                case 1:
                    addMultipleCourses();   // Programmer 2: loop that calls addCourse()
                    break;
                case 2:
                    printReport();          // Programmer 3: final report
                    break;
                case 3:
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice, try again.");

            }
        } while (choice != 3);
    }

    // ------ Input and validation ------
    // Reads the data of one course and validates it
    static void addCourse() {
        if (courseCount == MAX_COURSES) {
            System.out.println("You cannot add more courses.");
            return;
        }

        System.out.print("Course name: ");
        String name = input.nextLine();

        int weeklyHours = readInt("Weekly hours: ");
        if (weeklyHours <= 0) {
            System.out.println("Invalid! Hours must be positive.");
            return;
        }

        int total = weeklyHours * SEMESTER_WEEKS;

        int absent = readInt("Absence hours: ");
        if (absent < 0 || absent > total) {
            System.out.println("Invalid! Absence must be from 0 to " + total + ".");
            return;
        }

        // Saves the data in the arrays
        courseNames[courseCount] = name;
        totalHours[courseCount] = total;
        absentHours[courseCount] = absent;
        courseCount++;

        System.out.println("Course added.");
    }

    // ------ Status (if / else if) ------
    // Returns the status based on the absence percentage
    static String getStatus(double percentage) {
        if (percentage >= DEPRIVATION_LIMIT) {
            return "Deprived";
        } else if (percentage >= WARNING_LIMIT) {
            return "Warning";
        } else {
            return "Safe";
        }
    }
    //===============================================================================
    // PROGRAMMER 2: LOOPS
    //===============================================================================
   
    
    //----- Loop 1: for loop (repeat course data entry) 
     static void addMultipleCourses() {
         int freeSlots = MAX_COURSES - courseCount; // courses that can still be added
         if (freeSlots == 0) {
             System.out.println("You cannot add more courses.");
             return;
         }
         
         //The while loop inside readIntInRange re-asks until the number is valid 
         int howMany = readIntInRange ("How many courses do you want to add? ", 1, freeSlots);
         
         //for loop: runs addCourse() once for each course the user specified 
         for (int i =1; i <= howMany; i++) {
          System.out.println("--- Course " + i + " of " + howMany + " ---");
          addCourse();
         }
     }
      // ------- Loop 2: while loops (re-asks until the number is between min and max 
   static int readIntInRange(String message, int min, int max) {
        int value = readInt(message);

        while (value < min || value > max) {
            System.out.println("Invalid! Enter a number from " + min + " to " + max + ".");
            value = readInt(message);
        }
        return value;
    }
    // Loop 2 (while): re-asks until the number is positive
    static int readPositiveInt(String message) {
        int value = readInt(message);

        while (value <= 0) {
            System.out.println("Invalid! Hours must be positive.");
            value = readInt(message);
        }
        return value;
    }
     // Loop 3 (do-while): in main(), repeats the menu until Exit
    // Loop 4 (for): displays all courses and the average absence
    static void showResultsTable() {
        if (courseCount == 0) {
            System.out.println("No courses added yet.");
            return;
        }

        double sumPercentages = 0;

        System.out.println();
        System.out.printf("%-20s %-8s %-8s %-10s %-10s%n",
                "Course", "Total", "Absent", "Absence %", "Status");
        System.out.println("------------------------------------------------------------");
        
        
        for (int i = 0; i < courseCount; i++) {
         double percentage = calculateAbsencePercentage(absentHours[i], totalHours[i]);
            sumPercentages += percentage;

            System.out.printf("%-20s %-8d %-8d %-10.1f %-10s%n",
                    courseNames[i], totalHours[i], absentHours[i],
                    percentage, getStatus(percentage));
        }

        System.out.println("------------------------------------------------------------");
        System.out.printf("Overall average absence: %.1f%%%n", sumPercentages / courseCount);
    }

    //===============================================================================
    // PROGRAMMER 3: METHODS AND STRUCTURE
    //===============================================================================

    // Calculates the absence percentage = absent hours / total hours * 100
    static double calculateAbsencePercentage(int absent, int total) {
        if (total <= 0) {
            return 0; // avoids division by zero
        }
        return (absent * 100.0) / total;
    }

    // Calculates how many more hours the student can miss before deprivation
    static double remainingAllowedAbsence(int total, int absent) {
        double maxAllowed = total * DEPRIVATION_LIMIT / 100.0; // 25% of total hours
        double remaining = maxAllowed - absent;
        return Math.max(remaining, 0); // never negative
    }

    // Reads a whole number safely: if the user types letters or leaves it empty,
    // it shows an error and asks again instead of crashing
    static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Invalid! Please enter a whole number.");
            }
        }
    }

    // Prints the final report: results table, then remaining hours per course
    static void printReport() {
        if (courseCount == 0) {
            System.out.println("No courses added yet.");
            return;
        }

        System.out.println();
        System.out.println("================ FINAL ABSENCE REPORT ================");
        showResultsTable(); // Programmer 2: table of all courses + average

        System.out.println();
        System.out.println("Remaining allowed absence before deprivation:");
        for (int i = 0; i < courseCount; i++) {
            double percentage = calculateAbsencePercentage(absentHours[i], totalHours[i]);
            String status = getStatus(percentage);
            if (status.equals("Deprived")) {
                System.out.printf("- %-20s : 0 hours (%s!)%n", courseNames[i], status);
            } else {
                System.out.printf("- %-20s : %.1f hours left (%s)%n",
                        courseNames[i], remainingAllowedAbsence(totalHours[i], absentHours[i]), status);
            }
        }
        System.out.println("======================================================");
    }
}