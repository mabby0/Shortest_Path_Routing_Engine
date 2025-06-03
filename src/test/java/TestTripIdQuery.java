import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.opencsv.exceptions.CsvValidationException;

import Backend.RoutingEngine;
import Database.Queries.DbQuery;
import Database.Queries.TripIdQuery;

public class TestTripIdQuery extends DbQuery{
/**
 * we're using Unit testing as we need to asses the functionality of our method getTripId.
 * We are gonna do so by using the assertEquals method to check if it returns the expected list of trips
 * we assert the follwoing values: 1050408, 1320(=10 pm), 60 to get the result: (the 35 rows below)
 * @throws CsvValidationException 
 */

 @Test

 void shoudlReturnArrayOfTrips() throws CsvValidationException{
    RoutingEngine engine = new RoutingEngine();
    engine.loadDatabase("src/main/resources/hsl.zip");
    TripIdQuery listGenerator= new TripIdQuery();
    listGenerator.getTripId("1050408", 1320, 60);
    List<String> expected = List.of(

    "1003_20240103_Ma_1_2157", 
    "1003_20240103_Ma_1_2209", 
    "1003_20240103_Ma_1_2222", 
    "1003_20240103_Ma_1_2242", 
    "1003H6_20240103_Ma_1_2232"
    );
    assertEquals(expected, listGenerator.getTripId("1050408", 1320, 60));

}

}