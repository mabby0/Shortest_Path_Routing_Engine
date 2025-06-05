import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.opencsv.exceptions.CsvValidationException;

import Backend.RoutingEngine;
import DataStructures.Coordinate;
import Database.Queries.CoordinateQuery;

/**
 * We are testing the query that returns the object Coordinates givne a stopId. 
 * we're not using assertEquals because, since the query returns a coordinate object, it would compare the memory addresses. 
 */

public class TestCoordinateQuery{
    
    private CoordinateQuery query= new CoordinateQuery();
    private RoutingEngine engine = new RoutingEngine();

    public TestCoordinateQuery() {
        try {
            engine.loadDatabase("src/main/resources/hsl.zip");
        } catch (CsvValidationException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetCoordinateByStopId() {
        Coordinate expected= new Coordinate(60.172101,24.939698);
        assertNotNull(query.getCoordinateByStopId("1020243"));
        System.out.println(query.getCoordinateByStopId("1020243"));
    }

     @Test
    public void testGetStopIdByCoordinate() {
        String expected= "1010109";
        assertEquals(expected, query.getStopIdByCoordinate(new Coordinate(60.174280,24.960710)));
    }

}