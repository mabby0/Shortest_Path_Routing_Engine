package Database;

import java.sql.Connection;

public class Database {
    private static Connection instance;
    public String dbPath;

    private Database(String dbPath) {
        this.dbPath = dbPath;
    }

    public static Connection getDbConnection(String dbPath) {
        if (dbPath == null) dbPath = "helsinki";
        if (instance == null) {
            instance = new GtfsLoader(dbPath).loadGtfsFolder();
        }
        return instance;
    }
}
