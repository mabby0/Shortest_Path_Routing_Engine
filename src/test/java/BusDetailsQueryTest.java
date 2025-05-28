import org.junit.jupiter.api.Test;

import Database.Queries.BusDetailsQuery;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class BusDetailsQueryTest {

    @Test
    public void testGetLongName() {
        BusDetailsQuery query = new BusDetailsQuery();
        String tripId = "";
        String result = query.getLongName(tripId);
        assertNotNull(result);
        System.out.println("Long name: " + result);
    }

    @Test
    public void testGetShortName() {
        BusDetailsQuery query = new BusDetailsQuery();
        String tripId = ""; 
        String result = query.getShortName(tripId);
        assertNotNull(result);
        System.out.println("Short name: " + result);
    }

    @Test
    public void testGetHeadsign() {
       BusDetailsQuery query = new BusDetailsQuery();
    
        List<String> tripIds = new ArrayList<>();
        tripIds.add("");
        tripIds.add("");

        List<String> headsigns = new ArrayList<>();

        for(String tripID : tripIds){
            headsigns.add(query.getHeadsign(tripID));
        }

        assertNotNull(headsigns, "Headsigns list should not be null");
        assertFalse(headsigns.isEmpty(), "Headsigns list should not be empty");
        
        for (String headsign : headsigns) {
            System.out.println("Headsign: " + headsign);
        }
    }
}
