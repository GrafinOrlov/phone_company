package model;

import java.math.BigDecimal;

public class TarifPrice {

    private int id_city_to;
    private String time_of_day;
    private BigDecimal price;

    public TarifPrice(){}

    public TarifPrice(int id_city_to, String time_of_day, BigDecimal price){
        this.id_city_to = id_city_to;
        this.time_of_day = time_of_day;
        this.price = price;
    }

    public void setId_city_to(int id_city_to) {this.id_city_to = id_city_to;}

    public int getId_city_to() {return id_city_to;}

    public void setPrice(BigDecimal price) {this.price = price;}

    public BigDecimal getPrice() {return price;}

    public void setTime_of_day(String time_of_day) {this.time_of_day = time_of_day;}

    public String getTime_of_day() {return time_of_day;}
}
