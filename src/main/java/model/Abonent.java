package model;

public class Abonent {

    private int id_abonent;
    private String phone_spot;
    private String inn;
    private String account_number;
    private String organisation_name;
    private int id_city;

    public Abonent() {}

    public Abonent(int id_abonent, String phone_spot, String inn,
                   String account_number, String organisation_name,
                   int id_city) {
        this.id_abonent = id_abonent;
        this.phone_spot = phone_spot;
        this.inn = inn;
        this.account_number = account_number;
        this.organisation_name = organisation_name;
        this.id_city = id_city;
    }

    public int getId_abonent() { return id_abonent; }
    public void setId_abonent(int id_abonent) { this.id_abonent = id_abonent; }

    public String getPhone_spot() { return phone_spot; }
    public void setPhone_spot(String phone_spot) { this.phone_spot = phone_spot; }

    public String getInn() { return inn; }
    public void setInn(String inn) { this.inn = inn; }

    public String getAccount_number() { return account_number; }
    public void setAccount_number(String account_number) { this.account_number = account_number; }

    public String getOrganisation_name() { return organisation_name; }
    public void setOrganisation_name(String organisation_name) { this.organisation_name = organisation_name; }

    public int getId_city() { return id_city; }
    public void setId_city(int id_city) { this.id_city = id_city; }
}