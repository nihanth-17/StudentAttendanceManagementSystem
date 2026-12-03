package attendance;

public class Teacher extends User {
    public Teacher() {
        super(0, "Class Teacher");
    }

    @Override
    public void showProfile() {
        System.out.println("Role: Teacher | ID: " + getId() + " | Name: " + getName());
    }
}