import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import Database.Queries.DbQuery;
import Database.Queries.TripIdQuery;

public class TestTripIdQuery extends DbQuery{
// /**
//  * we're using Unit testing as we need to asses the functionality of our method getTripId.
//  * We are gonna do so by using the assertEquals method to check if it returns the expected list of trips
//  * we assert the follwoing values: 1050408, 1320(=10 pm), 60 to get the result: (the 35 rows below)
//  */
// @Test

// void shoudlReturnArrayOfTrips(){
//     TripIdQuery listGenerator= new TripIdQuery();
//     //listGenerator.getTripId(1050408, 1320, 60);
//     List<String> expected = List.of(
//     "1003_20240103_Ke_1_2157",
//     "1003_20240103_Ke_1_2209", 
//     "1003_20240103_Ke_1_2222", 
//     "1003_20240103_Ke_1_2242",
//     "1003_20240103_La_1_2205",
//     "1003_20240103_La_1_2217",
//     "1003_20240103_La_1_2232", 
//     "1003_20240103_La_1_2252", 
//     "1003_20240103_Ma_1_2157", 
//     "1003_20240103_Ma_1_2209", 
//     "1003_20240103_Ma_1_2222", 
//     "1003_20240103_Ma_1_2242", 
//     "1003_20240103_Pe_1_2157", 
//     "1003_20240103_Pe_1_2209", 
//     "1003_20240103_Pe_1_2222", 
//     "1003_20240103_Pe_1_2242", 
//     "1003_20240103_Su_1_2156", 
//     "1003_20240103_Su_1_2211", 
//     "1003_20240103_Su_1_2227", 
//     "1003_20240103_Su_1_2244", 
//     "1003_20240103_Ti_1_2157", 
//     "1003_20240103_Ti_1_2209", 
//     "1003_20240103_Ti_1_2222", 
//     "1003_20240103_Ti_1_2242", 
//     "1003_20240103_To_1_2157", 
//     "1003_20240103_To_1_2209", 
//     "1003_20240103_To_1_2222", 
//     "1003_20240103_To_1_2242",
//     "1003H4_20240103_Su_1_2249",
//     "1003H6_20240103_Ke_1_2232",
//     "1003H6_20240103_La_1_2238",
//     "1003H6_20240103_Ma_1_2232",
//     "1003H6_20240103_Pe_1_2232",
//     "1003H6_20240103_Ti_1_2232",
//     "1003H6_20240103_To_1_2232"
//     );
//     assertEquals(expected, listGenerator.getTripId(1050408, 1320, 60));

// }

}