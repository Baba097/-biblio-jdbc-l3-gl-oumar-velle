package sn.isi.biblio.model;

public class Category {
    Integer id;
    String label;

    public Category() {}

    public Category(Integer id, String label) {
        this.id = id;
        this.label = label;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return "Category [id=" + id + ", label=" + label + "]";
    }
}
