package Database.Queries;

import Database.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public abstract class DbQuery {

    //we can keep using the getDbConnection method but make DbQury usable as an instance or use method that can be called once in main class...
    protected static Connection connection = Database.getDbConnection("helsinki");
    protected ResultSet resultSet;
    protected PreparedStatement statement;

    public static void setCity(String cityFile) {
    //shoudl I add method to hard close the previous connection?   
        connection = Database.getDbConnection(cityFile);
    }
}
