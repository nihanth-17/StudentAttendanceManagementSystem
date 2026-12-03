package attendance;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileManager {
    public static final String DATA_DIR = "data";
    public static final String STUDENTS_FILE = DATA_DIR + "/students.txt";
    public static final String REPORT_FILE = DATA_DIR + "/report.txt";

    public static void ensureDataDir() throws IOException {
        Path dir = Paths.get(DATA_DIR);
        if (!Files.exists(dir)) Files.createDirectories(dir);
    }

    public static List<Student> loadStudents() throws IOException {
        ensureDataDir();
        List<Student> students = new ArrayList<>();
        Path path = Paths.get(STUDENTS_FILE);
        if (!Files.exists(path)) return students;

        Set<Integer> seenIds = new HashSet<>();
        Set<String> seenRolls = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] f = line.split("\\|", -1);
                if (f.length != 5) throw new IOException("Invalid field count at line " + lineNo);

                try {
                    int id = Integer.parseInt(f[0]);
                    if (id <= 0 || !seenIds.add(id)) throw new IOException("Invalid/Duplicate ID at line " + lineNo);

                    String name = f[1];
                    String roll = f[2];
                    String dept = f[3];
                    String[] attStr = f[4].split(",");

                    if (name.isBlank() || roll.isBlank() || dept.isBlank())
                        throw new IOException("Blank field at line " + lineNo);
                    if (attStr.length != 5)
                        throw new IOException("Attendance must have 5 values at line " + lineNo);

                    String rollKey = roll.trim().toUpperCase(Locale.ROOT);
                    if (!seenRolls.add(rollKey)) throw new IOException("Duplicate roll number at line " + lineNo);

                    int[] attendance = new int[5];
                    for (int i = 0; i < 5; i++) {
                        int val = Integer.parseInt(attStr[i].trim());
                        if (val < 0 || val > 2) throw new IOException("Invalid attendance value at line " + lineNo);
                        attendance[i] = val;
                    }

                    students.add(new Student(id, name, roll, dept, attendance));
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid number format at line " + lineNo);
                }
            }
        }
        return students;
    }

    public static void saveStudents(List<Student> students) throws IOException {
        ensureDataDir();
        Path target = Paths.get(STUDENTS_FILE);
        Path temp = Paths.get(STUDENTS_FILE + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (Student s : students) {
                int[] att = s.getAttendance();
                String attStr = att[0] + "," + att[1] + "," + att[2] + "," + att[3] + "," + att[4];
                writer.write(String.join("|",
                        String.valueOf(s.getId()),
                        s.getName(),
                        s.getRollNumber(),
                        s.getDepartment(),
                        attStr));
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void saveReport(int studentCount, int totalPresent, int totalAbsent, int totalUnmarked, List<Student> students) throws IOException {
        ensureDataDir();
        Path target = Paths.get(REPORT_FILE);
        Path temp = Paths.get(REPORT_FILE + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            writer.write("=== ATTENDANCE REPORT ===");
            writer.newLine();
            writer.write("Total Students: " + studentCount);
            writer.newLine();
            writer.write("Total Present Entries: " + totalPresent);
            writer.newLine();
            writer.write("Total Absent Entries: " + totalAbsent);
            writer.newLine();
            writer.write("Total Unmarked Entries: " + totalUnmarked);
            writer.newLine();
            writer.write("-------------------------");
            writer.newLine();

            for (Student s : students) {
                int p = 0, a = 0;
                for (int val : s.getAttendance()) {
                    if (val == 1) p++;
                    else if (val == 2) a++;
                }
                int marked = p + a;
                String percentStr = marked == 0 ? "N/A" : String.format("%.2f%%", (p * 100.0 / marked));

                writer.write(String.format("%s (%s) | Present: %d | Absent: %d | Unmarked: %d | Percent: %s%n",
                        s.getName(), s.getRollNumber(), p, a, 5 - marked, percentStr));
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }
}