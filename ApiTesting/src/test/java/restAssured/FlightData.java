package restAssured;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)

public class FlightData {

    public String departureDate;
    public String arrivalDate;
    public String airline;
    public Double price;
    public String duration;


    public FlightData() {
    }

    public FlightData(String departureTime, String arrival_date, String airline, Double price, String duration) {
        this.departureDate = departureTime;
        this.arrivalDate = arrival_date;
        this.airline = airline;
        this.price = price;
        this.duration = duration;
    }

    public String getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(String departureDate) {
        this.departureDate = departureDate;
    }

    public String getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(String arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public String getAirline() {
        return airline;
    }

    public void setAirline(String airline) {
        this.airline = airline;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }
}
