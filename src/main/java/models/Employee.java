package models;

public class Employee {
    private int id;
    private String nik;
    private String name;

    public Employee() {
    }

    public Employee(int id, String nik, String name) {
        this.id = id;
        this.nik = nik;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
