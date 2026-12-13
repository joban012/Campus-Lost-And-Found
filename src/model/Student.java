package model;

public class Student extends User {
    private String studentId;
    private String course;
    private int year;

    public Student() {
        super();
    }

    public Student(String userId, String name, String email,
            String phoneNumber, String studentId,
            String course, int year) {

        super(userId, name, email, phoneNumber);

        this.studentId = studentId;
        this.course = course;
        this.year = year;
    }

    public Student(String userId, String name, String email,
            String phoneNumber, String password, String studentId,
            String course, int year) {

        super(userId, name, email, phoneNumber, password);

        this.studentId = studentId;
        this.course = course;
        this.year = year;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourse() {
        return course;
    }

    public int getYear() {
        return year;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setYear(int year) {
        this.year = year;
    }

    @Override
    public String toString() {
        return super.toString() +
                "\nRole: Student" +
                "\nStudent ID: " + studentId +
                "\nCourse: " + course +
                "\nYear: " + year;
    }
}
