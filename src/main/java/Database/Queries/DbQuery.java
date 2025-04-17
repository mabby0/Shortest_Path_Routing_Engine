package Database.Queries;

import java.beans.Statement;
import java.sql.Connection;
import java.util.List;

public abstract class DbQuery {
    Connection connection;

    public DbQuery(Connection connection) {
        this.connection = connection;
    }

    public abstract List<?> queryDb(Statement query);
}
