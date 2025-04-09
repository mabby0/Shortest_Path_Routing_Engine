package Database;

import java.beans.Statement;
import java.sql.Connection;

public abstract class DbQuery {
    Connection connection;

    public DbQuery(Connection connection) {
        this.connection = connection;
    }

    public abstract Statement queryDb(Statement query);
}
