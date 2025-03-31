package Database;

import Data.*;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Database{
    private List<Agency> agencies;
    private List<Stop> stops;
    private List<StopTime> stopTimes;
    private List<Trip> trips;
    private List<Route> routes;
    private List<CalendarDate> calendarDates;
    private List<Calendar> calendars;

    // this class will have methods to search for a specific object/ information in the database

    // for example...
    public Trip searchTrip(String tripId) {
        for (Trip trip : trips) {
            if (trip.getTripId().equals(tripId)) {
                return trip;
            }
        }
        return null;
    }
}