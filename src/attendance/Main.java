package attendance;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static AttendanceService service;

    public static void main(String[] args) {
        try {
            service = new AttendanceService();
        } catch (IOException e) {
            System.out.println("FATAL: Could not load data. " + e.getMessage());
            return;
        }

        boolean exit = false;
        while (!exit) {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Teacher menu");
            System.out.println("2. Student menu");
            System.out.println("0. Exit");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> teacherMenu();
                case 2 -> studentMenu();
                case 0 -> exit = true;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void teacherMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nTEACHER MENU");
            System.out.println("1. Register student");
            System.out.println("2. View students");
            System.out.println("3. Mark or correct attendance");
            System.out.println("4. View all attendance");
            System.out.println("5. View reports");
            System.out.println("0. Back");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> registerStudent();
                case 2 -> viewStudents();
                case 3 -> markAttendance();
                case 4 -> viewAllAttendance();
                case 5 -> viewReports();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void studentMenu() {
        int id = readInt("Enter student ID: ");
        Student s = service.findStudentById(id);
        if (s == null) {
            System.out.println("No student found with ID " + id); return;
        }

        boolean back = false;
        while (!back) {
            System.out.println("\nSTUDENT MENU (Logged in: " + s.getName() + ")");
            System.out.println("1. View my profile");
            System.out.println("2. View my attendance");
            System.out.println("0. Back");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> s.showProfile();
                case 2 -> viewStudentAttendance(s);
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be blank."); return; }

        System.out.print("Enter roll number: ");
        String roll = scanner.nextLine().trim();
        if (roll.isEmpty()) { System.out.println("Roll number cannot be blank."); return; }
        if (service.rollNumberExists(roll)) {
            System.out.println("Roll number already exists."); return;
        }

        System.out.print("Enter department: ");
        String dept = scanner.nextLine().trim();
        if (dept.isEmpty()) { System.out.println("Department cannot be blank."); return; }

        try {
            service.registerStudent(name, roll, dept);
            System.out.println("Student saved. Attendance initialized to [0, 0, 0, 0, 0]");
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void viewStudents() {
        List<Student> students = service.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No records found."); return;
        }
        System.out.println("--- All Students ---");
        for (Student s : students) s.showProfile();
    }

    private static void markAttendance() {
        int id = readInt("Enter Student ID: ");
        Student s = service.findStudentById(id);
        if (s == null) {
            System.out.println("Student not found."); return;
        }

        int day = readInt("Enter day number (1-5): ");
        if (day < 1 || day > 5) {
            System.out.println("Invalid day. Must be 1 to 5."); return;
        }

        System.out.println("1. Present");
        System.out.println("2. Absent");
        int status = readInt("Enter status (1 or 2): ");
        if (status != 1 && status != 2) {
            System.out.println("Invalid status."); return;
        }

        try {
            if (service.markAttendance(id, day - 1, status)) {
                System.out.println("Attendance saved.");
            }
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void viewAllAttendance() {
        List<Student> students = service.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No records found."); return;
        }
        System.out.println("--- All Attendance Records ---");
        for (Student s : students) {
            viewStudentAttendance(s);
            System.out.println();
        }
    }

    private static void viewStudentAttendance(Student s) {
        String[] days = service.getDays();
        int[] att = s.getAttendance();
        int present = 0, absent = 0;

        System.out.println("Attendance for " + s.getName() + " (" + s.getRollNumber() + "):");
        for (int i = 0; i < 5; i++) {
            String statusStr = switch (att[i]) {
                case 1 -> "Present";
                case 2 -> "Absent";
                default -> "Not marked";
            };
            System.out.printf("%s: %s%n", days[i], statusStr);

            if (att[i] == 1) present++;
            else if (att[i] == 2) absent++;
        }

        int marked = present + absent;
        System.out.println("Present: " + present + " | Absent: " + absent + " | Not marked: " + (5 - marked));

        if (marked > 0) {
            double percent = (present * 100.0) / marked;
            System.out.printf("Attendance percentage: %.2f%%%n", percent);
        } else {
            System.out.println("Attendance not marked");
        }
    }

    private static void viewReports() {
        List<Student> students = service.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No records found."); return;
        }

        int totalPresent = 0, totalAbsent = 0, totalUnmarked = 0;
        for (Student s : students) {
            for (int val : s.getAttendance()) {
                if (val == 1) totalPresent++;
                else if (val == 2) totalAbsent++;
                else totalUnmarked++;
            }
        }

        System.out.println("\n=== CLASS ATTENDANCE REPORT ===");
        System.out.println("Total Students: " + students.size());
        System.out.println("Total Present Entries: " + totalPresent);
        System.out.println("Total Absent Entries: " + totalAbsent);
        System.out.println("Total Unmarked Entries: " + totalUnmarked);
        System.out.println("---------------------------------");

        for (Student s : students) {
            int p = 0, a = 0;
            for (int val : s.getAttendance()) {
                if (val == 1) p++;
                else if (val == 2) a++;
            }
            int marked = p + a;
            String percent = marked == 0 ? "N/A" : String.format("%.2f%%", (p * 100.0 / marked));
            System.out.printf("%s (%s) | P: %d | A: %d | Unmarked: %d | Percent: %s%n",
                    s.getName(), s.getRollNumber(), p, a, 5 - marked, percent);
        }

        System.out.print("\nSave report to file? (y/n): ");
        String ans = scanner.nextLine().trim();
        if (ans.equalsIgnoreCase("y")) {
            try {
                service.generateReport();
                System.out.println("Report saved successfully.");
            } catch (IOException e) {
                System.out.println("Error saving report: " + e.getMessage());
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}