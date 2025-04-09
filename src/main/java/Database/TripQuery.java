package Database;

import java.beans.Statement;
import java.sql.Connection;



public class TripQuery extends DbQuery{
    public TripQuery(Connection connection) {
        super(connection);
    }

    @Override
    public Statement queryDb(Statement query) {
        // Stub method
        return null;
    }
}
