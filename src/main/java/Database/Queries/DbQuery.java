package Database.Queries;

import Database.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;


public abstract class DbQuery {
    // hard-coding our already existing helsinki db path. Change this for loading generic gtfs data
    protected Connection connection = Database.getDbConnection("helsinki");
    protected ResultSet resultSet;
    protected PreparedStatement statement;

    public abstract List<?> queryDb(PreparedStatement query);
}
