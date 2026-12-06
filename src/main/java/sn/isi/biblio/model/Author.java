package sn.isi.biblio.model;

public class Author {
    Integer id;
    String lastName;
    String firstName;
    String nationality;

    public Author(Integer id, String lastName, String firstName, String nationality){
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.nationality = nationality;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    @Override
    public String toString(){
        return "Author [id=" + id + ", lastName=" + lastName + ", firstName=" + firstName + ", nationality=" + nationality + "]";
    }

}
