package model;

public class City {

    private int id_city;
    private String name;

    public City(){}

    public City(int id_city, String name){
        this.id_city = id_city;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId_city() {
        return id_city;
    }

    public void setId_city(int id_city) {
        this.id_city = id_city;
    }
}
