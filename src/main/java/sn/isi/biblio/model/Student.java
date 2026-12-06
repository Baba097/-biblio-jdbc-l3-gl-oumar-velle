package sn.isi.biblio.model;

public class Student {
    Integer id;
    String StudentNumber;
    String lastName;
    String firstName;
    String email;
    String program;
    String level;

    public Student(Integer id, String StudentNumber, String lastName, String firstName, String email, String program, String level) {
        this.id = id;
        this.StudentNumber = StudentNumber;
        this.lastName = lastName;
        this.firstName = firstName;
        this.email = email;
        this.program = program;
        this.level = level;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getStudentNumber() {
        return StudentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        StudentNumber = studentNumber;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    @Override
    public String toString(){
        return "Student [id=" + id + ", StudentNumber=" + StudentNumber + ", lastName=" + lastName + ", firstName=" + firstName + ", email=" + email + ", program=" + program + ", level=" + level + "]";
    }
}
