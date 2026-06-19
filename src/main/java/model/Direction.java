package model;

public class Direction {
    private int id_city_from;
    private int id_city_to;

    public Direction(){}

    public Direction(int id_city_from, int id_city_to){
        this.id_city_from = id_city_from;
        this.id_city_to = id_city_to;
    }

    public void setId_city_from(int id_city_from) {this.id_city_from = id_city_from;}

    public int getId_city_from() {return id_city_from;}

    public void setId_city_to(int id_city_to) {this.id_city_to = id_city_to;}

    public int getId_city_to() {return id_city_to;}
}
