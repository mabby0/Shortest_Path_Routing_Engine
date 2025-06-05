import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.opencsv.exceptions.CsvValidationException;

import Backend.RoutingEngine;
import Database.Queries.BusDetailsQuery;


public class TestBusNamequery {
/**
 * we're using Unit testing as we need to asses the functionality of our method getLongName.
 * We are gonna do so by using the assertEquals method to check if it returns the expected list of trips
 * we assert the follwoing value: 1001_20240103_Ke_1_0628 to get the result: Eira - Töölö - Sörnäinen (M) - Käpylä
 * @throws CsvValidationException 
 */

 @Test
    void testGetLongName() throws CsvValidationException{

        RoutingEngine engine = new RoutingEngine();
        engine.loadDatabase("src/main/resources/hsl.zip");

        BusDetailsQuery query= new BusDetailsQuery();
        String actual= query.getLongName("1001_20240103_Ke_1_0628");
        String expected= "Eira - Töölö - Sörnäinen (M) - Käpylä";
        assertEquals(expected, actual);
    }
 @Test
    public void testGetShortName() throws CsvValidationException {

        RoutingEngine engine = new RoutingEngine();
        engine.loadDatabase("src/main/resources/hsl.zip");
        
        BusDetailsQuery query = new BusDetailsQuery();
        String tripId = "1001_20240103_Ke_1_0628"; 
        String result = query.getShortName(tripId);
        assertNotNull(result);
        System.out.println("Short name: " + result);
    }

}