package attendance;

import java.io.IOException;
import java.util.*;

public class AttendanceService {
    private final Teacher teacher = new Teacher();
    private final List<Student> students = new ArrayList<>();
    private final Set<String> rollNumberSet = new HashSet<>();
    private final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    public AttendanceService() throws IOException {
        List<Student> loaded = FileManager.loadStudents();
        for (Student s : loaded) {
            students.add(s);
            rollNumberSet.add(s.getRollNumber().trim().toUpperCase(Locale.ROOT));
        }
    }

    public Teacher getTeacher() { return teacher; }
    public List<Student> getAllStudents() { return Collections.unmodifiableList(students); }
    public String[] getDays() { return DAYS.clone(); }

    public boolean rollNumberExists(String roll) {
        return rollNumberSet.contains(roll.trim().toUpperCase(Locale.ROOT));
    }

    public Student findStudentById(int id) {
        for (Student s : students) if (s.getId() == id) return s;
        return null;
    }

    public int nextStudentId() {
        int max = 0;
        for (Student s : students) if (s.getId() > max) max = s.getId();
        return max + 1;
    }

    public void registerStudent(String name, String roll, String dept) throws IOException {
        int id = nextStudentId();
        int[] attendance = new int[5]; // initialized to 0
        Student s = new Student(id, name, roll, dept, attendance);

        students.add(s);
        rollNumberSet.add(roll.trim().toUpperCase(Locale.ROOT));

        try {
            FileManager.saveStudents(students);
        } catch (IOException e) {
            students.remove(s);
            rollNumberSet.remove(roll.trim().toUpperCase(Locale.ROOT));
            throw e;
        }
    }

    public boolean markAttendance(int studentId, int dayIndex, int status) throws IOException {
        Student s = findStudentById(studentId);
        if (s == null) return false;

        int[] oldAtt = s.getAttendance();
        s.markDay(dayIndex, status);

        try {
            FileManager.saveStudents(students);
            return true;
        } catch (IOException e) {
            s.markDay(dayIndex, oldAtt[dayIndex]); // rollback
            throw e;
        }
    }

    public void generateReport() throws IOException {
        int totalPresent = 0, totalAbsent = 0, totalUnmarked = 0;

        for (Student s : students) {
            for (int val : s.getAttendance()) {
                if (val == 1) totalPresent++;
                else if (val == 2) totalAbsent++;
                else totalUnmarked++;
            }
        }

        FileManager.saveReport(students.size(), totalPresent, totalAbsent, totalUnmarked, students);
    }
}