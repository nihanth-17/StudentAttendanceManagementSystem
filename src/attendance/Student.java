package attendance;

public class Student extends User {
    private final String rollNumber;
    private final String department;
    private final int[] attendance;

    public Student(int id, String name, String rollNumber, String department, int[] attendance) {
        super(id, name);
        this.rollNumber = rollNumber;
        this.department = department;
        this.attendance = attendance.clone(); // defensive copy
    }

    public String getRollNumber() { return rollNumber; }
    public String getDepartment() { return department; }

    public int[] getAttendance() { return attendance.clone(); }

    public void markDay(int dayIndex, int status) {
        if (dayIndex >= 0 && dayIndex < 5) {
            this.attendance[dayIndex] = status;
        }
    }

    @Override
    public void showProfile() {
        System.out.printf("ID: %d | Name: %s | Roll No: %s | Dept: %s%n",
                getId(), getName(), rollNumber, department);
    }
}