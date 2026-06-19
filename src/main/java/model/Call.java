package model;


import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;
public class Call {
    private int id_call;
    private int id_abonent_calling;
    private int id_abonent_accepting;
    private LocalDate date;
    private LocalTime start_time;
    private int duration_min;
    private String time_of_day;
    private BigDecimal price;

    public Call(){}

    public Call(int id_call, int id_abonent_calling, int id_abonent_accepting,
                LocalDate date, LocalTime start_time, int duration_min,
                String time_of_day, BigDecimal price) {
        this.id_call = id_call;
        this.id_abonent_calling = id_abonent_calling;
        this.id_abonent_accepting = id_abonent_accepting;
        this.date = date;
        this.start_time = start_time;
        this.duration_min = duration_min;
        this.time_of_day = time_of_day;
        this.price = price;
    }

    public void setId_call(int id_call) {this.id_call = id_call;}
    public int getId_call() {return id_call;}

    public void setId_abonent_calling(int id_abonent_calling) {this.id_abonent_calling = id_abonent_calling;}
    public int getId_abonent_calling() {return id_abonent_calling;}

    public void setId_abonent_accepting(int id_abonent_accepting) {this.id_abonent_accepting = id_abonent_accepting;}
    public int getId_abonent_accepting() {return id_abonent_accepting;}

    public void setDate(LocalDate date) { this.date = date; }
    public LocalDate getDate() { return date; }

    public void setStart_time(LocalTime start_time) { this.start_time = start_time; }
    public LocalTime getStart_time() { return start_time; }

    public void setDuration_min(int duration_min) { this.duration_min = duration_min; }
    public int getDuration_min() { return duration_min; }

    public void setTime_of_day(String time_of_day) { this.time_of_day = time_of_day; }
    public String getTime_of_day() { return time_of_day; }

    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getPrice() { return price; }
}
