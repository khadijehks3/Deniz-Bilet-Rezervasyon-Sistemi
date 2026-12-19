package model;

public class Passenger extends Person {
    private String nationality;

    public Passenger() {}

    public Passenger(int id, String fullName, String email, String phone, String nationality) {
        super(id, fullName, email, phone);
        this.nationality = nationality;
    }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    @Override
    public String getRoleLabel() {
        return "Yolcu";
    }
}
