package restAssured;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import io.restassured.response.Response;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.junit.Test;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

import static io.restassured.RestAssured.given;

public class Part4 {


    @Test
    public void searchFlight() throws IOException {

        File file = new File("resources/searchFlightBody.json");

        Response response  = given()
                .baseUri("https://www.enuygun.com")
                .basePath("/ucak-bileti/arama/get-price-history/")
                .body(file).
                when()
                .post()
                .then()
                .statusCode(200)
                .extract().response();

        List<String> departureDate = response.jsonPath().getList("data.departure.departureDate");
        List<String> arrivalDate = response.jsonPath().getList("data.departure.arrivalDate");
        List<String> airlines = response.jsonPath().getList("data.departure.airline");
        List<Integer> prices = response.jsonPath().getList("data.departure.price");
        List<Integer> durations = response.jsonPath().getList("data.departure.duration");



        File csvFile = new File("resources/flights.csv");

        try (CSVWriter writer = new CSVWriter(new FileWriter(csvFile))) {
            String[] header = { "Departure", "Arrival", "Airline", "Price", "Duration" };
            writer.writeNext(header);

            for (int i = 0; i < response.jsonPath().getList("data.departure").size(); i++) {
                String[] data = { departureDate.get(i), arrivalDate.get(i), airlines.get(i), String.valueOf(prices.get(i).doubleValue()), String.valueOf(durations.get(i).doubleValue())};
                writer.writeNext(data);
            }
        }

        readFlightsFromCSV("resources/flights.csv");
        analyzePrices(response.jsonPath().getList("data.departure",FlightData.class));

        List<FlightData> flights = response.jsonPath().getList("data.departure",FlightData.class);
        Map<String, List<Double>> priceMap = new HashMap<>();

        for (FlightData flight : flights) {
            String airline = flight.getAirline();
            Double price = flight.getPrice();

            priceMap.computeIfAbsent(airline, k -> new ArrayList<>()).add(price);
        }

        generatePriceChart(priceMap);

        printPriceByTimeSlot(response.jsonPath().getList("data.departure",FlightData.class));


    }

    public static List<FlightData> readFlightsFromCSV(String filePath) throws IOException {
        List<FlightData> flights = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] nextLine;
            reader.readNext();
            while ((nextLine = reader.readNext()) != null) {
                String departureDate = nextLine[0];
                String arrivalDate = nextLine[1];
                String airline = nextLine[2];
                double price = Double.parseDouble(nextLine[3]);

                String duration = nextLine[4];

                flights.add(new FlightData(departureDate, arrivalDate,airline, price,  duration));
            }
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }
        return flights;
    }

    public static void analyzePrices(List<FlightData> flights) {
        Map<String, List<Double>> priceMap = new HashMap<>();

        for (FlightData flight : flights) {
            priceMap.putIfAbsent(flight.airline, new ArrayList<>());
            priceMap.get(flight.airline).add(flight.price);
        }

        for (String airline : priceMap.keySet()) {
            List<Double> prices = priceMap.get(airline);

            double min = Collections.min(prices);
            double max = Collections.max(prices);
            double avg = prices.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

            System.out.println("✈ " + airline);
            System.out.println("   ▸ Min: " + min + " TL");
            System.out.println("   ▸ Max: " + max + " TL");
            System.out.println("   ▸ Avg: " + avg + " TL\n");
        }
    }

    public static void generatePriceChart(Map<String, List<Double>> priceMap) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (String airline : priceMap.keySet()) {
            List<Double> prices = priceMap.get(airline);
            double avg = prices.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            dataset.addValue(avg, "Average Price", airline);
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                "Average Flight Prices by Airline",
                "Airline",
                "Price (TL)",
                dataset
        );

        try {
            ChartUtils.saveChartAsPNG(new File("price_chart.png"), barChart, 800, 600);
            System.out.println("Grafik kaydedildi: price_chart.png");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void printPriceByTimeSlot(List<FlightData> flights) {
        Map<String, List<Double>> timeSlots = new TreeMap<>();

        for (FlightData flight : flights) {
            String hour = flight.departureDate.substring(0, 12);
            String slot = hour + ":00 - " + hour + ":59";

            timeSlots.putIfAbsent(slot, new ArrayList<>());
            timeSlots.get(slot).add(flight.price);
        }

        for (String slot : timeSlots.keySet()) {
            List<Double> prices = timeSlots.get(slot);
            double avg = prices.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            System.out.println(slot + " → Ortalama Fiyat: " + avg + " TL");
        }
    }

}
