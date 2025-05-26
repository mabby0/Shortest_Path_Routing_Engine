package Database;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;

/**
 * The GtfsLoader class is responsible for loading GTFS data
 * from a folder containing `.txt` files into an SQLite database. Each `.txt` file is converted
 * into a corresponding table in the database, with the table structure and data matching the file's content. It also selects the first
 * day of the database and deletes all information about days that aren't this one
 */
public class GtfsLoader {
    private final Path folderPath;
    private static final Map<String, String> fieldTypes = new HashMap<>();
    private static final List<String> tableNames = new ArrayList<>();

    static {
        tableNames.add("calendar_dates");
        tableNames.add("calendar");
        tableNames.add("stops");
        tableNames.add("stop_times");
        tableNames.add("routes");
        tableNames.add("trips");
        tableNames.add("shapes");
    }

    static {
        //I've split these by fieldname : key // Type
        fieldTypes.put("route_id", "TEXT");
        fieldTypes.put("service_id", "TEXT");
        fieldTypes.put("agency_id", "TEXT");
        fieldTypes.put("route_short_name", "TEXT");
        fieldTypes.put("route_long_name", "TEXT");
        fieldTypes.put("route_desc", "TEXT");
        fieldTypes.put("route_type", "INTEGER");
        fieldTypes.put("trip_id", "TEXT");
        fieldTypes.put("stop_id", "INTEGER");
        fieldTypes.put("stop_sequence", "INTEGER");
        fieldTypes.put("stop_lat", "REAL");
        fieldTypes.put("stop_lon", "REAL");
        fieldTypes.put("stop_name", "TEXT");
        fieldTypes.put("arrival_time", "TEXT");
        fieldTypes.put("departure_time", "TEXT");
        fieldTypes.put("shape_seg_id", "TEXT");
        fieldTypes.put("shape_id", "TEXT");
        fieldTypes.put("shape_lat", "REAL");
        fieldTypes.put("shape_lon", "REAL");
        fieldTypes.put("shape_sequence", "INTEGER");

    }

    public GtfsLoader(String folderPath) {
        this.folderPath = Paths.get(folderPath);
    }
    
    /**
     * Loads the GTFS data from the folder into an SQLite database.
     * If the database already exists, it connects to it; otherwise, it creates a new database.
     *
     * @return A Connection object to the SQLite database, or null if an error occurs.
     */

    public Connection loadGtfsFolder() {
        File folder = this.folderPath.toFile();
        if (!folder.exists() || folder.isDirectory()) {
            System.err.println("Error: No GTF file found here:" + folderPath);
            return null;
        }

        String dbName = this.folderPath.getFileName().toString().replace(".zip", "");
        String dbPath = dbName + ".db";
        File dbFile = new File(dbPath);
        Connection connection = null;
        if (dbFile.exists() && !dbFile.isDirectory()) {
            connection = connectToExistingDb(dbPath);
        } else {
            connection = createDatabase(dbPath);
        }

        if (connection != null) {
            //DbQuery.setCity(dbName);
        }

        return connection;
    }

    private Connection connectToExistingDb(String dbPath) {
        try {
            String url = "jdbc:sqlite:" + dbPath;
            Connection connection = DriverManager.getConnection(url);
            System.err.println("Connection to SQLite has been established.");
            return connection;
        } catch (SQLException e) {
            System.err.println("Error while connecting to SQLite: " + e.getMessage());
            return null;
        }
    }

    private Connection createDatabase(String dbPath) {
        try {
            String url = "jdbc:sqlite:" + dbPath;
            Connection connection = DriverManager.getConnection(url);
            System.err.println("Connection to SQLite has been established.");

            File[] listOfFiles = getTxtFilesFromFolder();
            if (listOfFiles != null) {
                for (File file : listOfFiles) {
                    createTable(connection, file);
                }
            }

            createIndexes(connection);
            filterForFirstCalendarDay(connection);

            return connection;
        } catch (SQLException e) {
            System.err.println("Error while creating database: " + e.getMessage());
        }
        return null;
    }

    private void createIndexes(Connection connection) {
        String[] indexSQLs = {
            "CREATE INDEX IF NOT EXISTS index_StopTimes_On_StopId_And_DepartureTime ON stop_times (stop_id, departure_time);",
            "CREATE INDEX IF NOT EXISTS index_StopTimes_On_ripId_And_StopSequence ON stop_times (trip_id, stop_sequence);",
            "CREATE INDEX IF NOT EXISTS idx_Stops_On_lat_lon ON stops (stop_lat, stop_lon);"
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : indexSQLs) {
                stmt.execute(sql);
                System.err.println("Index created: " + sql);
            }
        } catch (SQLException e) {
            System.err.println("Error creating indexes: " + e.getMessage());
        }
    }

    private void filterForFirstCalendarDay(Connection connection) {
        try (Statement stmt = connection.createStatement()) {
            String firstDate = null;
            ResultSet rs = stmt.executeQuery("SELECT start_date FROM calendar ORDER BY start_date LIMIT 1");
            if (rs.next()) {
                firstDate = rs.getString(1);
            }
            if (firstDate == null) {
                System.err.println("No start_date found in calendar table.");
                return;
            }
            Set<String> validServiceIds = new HashSet<>();
            rs = stmt.executeQuery("SELECT service_id, monday, tuesday, wednesday, thursday, friday, saturday, sunday, start_date, end_date FROM calendar");
            java.time.LocalDate date = java.time.LocalDate.parse(firstDate, java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
            int weekday = date.getDayOfWeek().getValue(); 
            while (rs.next()) {
                String sid = rs.getString("service_id");
                String sDate = rs.getString("start_date");
                String eDate = rs.getString("end_date");
                int weekdayVal = rs.getInt(1 + weekday);
                if (firstDate.compareTo(sDate) >= 0 && firstDate.compareTo(eDate) <= 0 && weekdayVal == 1) {
                    validServiceIds.add(sid);
                }
            }
            if (validServiceIds.isEmpty()) {
                System.err.println("No valid service_ids for date: " + firstDate);
                return;
            }
            String serviceIdList = "'" + String.join("','", validServiceIds) + "'";
            stmt.executeUpdate("DELETE FROM trips WHERE service_id NOT IN (" + serviceIdList + ")");
            stmt.executeUpdate("DELETE FROM stop_times WHERE trip_id NOT IN (SELECT trip_id FROM trips)");
            stmt.executeUpdate("DELETE FROM routes WHERE route_id NOT IN (SELECT DISTINCT route_id FROM trips)");
            stmt.executeUpdate("DELETE FROM shapes WHERE shape_id NOT IN (SELECT DISTINCT shape_id FROM trips)");
            stmt.executeUpdate("DELETE FROM stops WHERE stop_id NOT IN (SELECT DISTINCT stop_id FROM stop_times)");
            System.err.println("Database filtered for first calendar day: " + firstDate);
        } catch (Exception e) {
            System.err.println("Error filtering for first calendar day: " + e.getMessage());
        }
    }

    private File[] getTxtFilesFromFolder() {
        File folder = this.folderPath.toFile();
        //now pulling out only the tables we use
        return folder.listFiles((_, name) -> name.endsWith(".txt") && (tableNames.contains(name.toLowerCase().substring(0, name.toLowerCase().indexOf(".")))));
    }

    private void createTable(Connection connection, File file) {
        String tableName = getTableNameFromFile(file);

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String[] columns = getColumnsFromHeader(br, file);
            if (columns == null) return;

            createTableInDatabase(connection, tableName, columns);
            insertDataIntoTable(connection, tableName, columns, br, file);
        } catch (IOException | SQLException e) {
            System.err.println("Error processing file '" + file.getName() + "': " + e.getMessage());
        }
    }

    private String getTableNameFromFile(File file) {
        String fileName = file.getName();
        if (tableNames.contains(fileName.substring(0, fileName.indexOf(".")))) {
        return fileName.substring(0, fileName.indexOf("."));
        }
        else {
            return null;
        }
    }

    private String[] getColumnsFromHeader(BufferedReader br, File file) throws IOException {
        String headerLine = br.readLine();
        if (headerLine == null) {
            System.err.println("File '" + file.getName() + "' is empty. Skipping.");
            return null;
        }
        return headerLine.split(",");
    }
// now will write the db with a specific type and default to strings if we have not specified in the map :)
    private void createTableInDatabase(Connection connection, String tableName, String[] columns) throws SQLException {
            StringBuilder createTableSQL = new StringBuilder("CREATE TABLE IF NOT EXISTS " + tableName + " (");
            for (int i = 0; i < columns.length; i++) {
                if (fieldTypes.containsKey(columns[i])){
                    String type = fieldTypes.get(columns[i]);
                    createTableSQL.append(columns[i]).append(" "+ type);
                }
                else{
                    createTableSQL.append(columns[i]).append(" TEXT");
                }
                if (i < columns.length - 1) {
                    createTableSQL.append(", ");
                }
            }
            createTableSQL.append(");");

            try (Statement stmt = connection.createStatement()) {
                stmt.execute(createTableSQL.toString());
                System.err.println("Table '" + tableName + "' has been created.");
            }
    }

    private void insertDataIntoTable(Connection connection, String tableName, String[] columns, BufferedReader br, File file) throws SQLException, IOException {
        String insertSQL = buildInsertSQL(tableName, columns);

        connection.setAutoCommit(false);
        try (PreparedStatement pstmt = connection.prepareStatement(insertSQL)) {
            batchInsertRows(br, pstmt, file);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            System.err.println("Error inserting data from file '" + file.getName() + "': " + e.getMessage());
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private String buildInsertSQL(String tableName, String[] columns) {
        StringBuilder insertSQL = new StringBuilder("INSERT INTO " + tableName + " VALUES (");
        for (int i = 0; i < columns.length; i++) {
            insertSQL.append("?");
            if (i < columns.length - 1) {
                insertSQL.append(", ");
            }
        }
        insertSQL.append(");");
        return insertSQL.toString();
    }

    private void batchInsertRows(BufferedReader br, PreparedStatement pstmt, File file) throws IOException, SQLException {
        String line;
        int batchSize = 1000;
        int count = 0;

        while ((line = br.readLine()) != null) {
            String[] values = line.split(",");
            for (int i = 0; i < values.length; i++) {
                pstmt.setString(i + 1, values[i]);
            }
            pstmt.addBatch();
            count++;

            if (count % batchSize == 0) {
                pstmt.executeBatch();
            }
        }
        pstmt.executeBatch();
        System.err.println("Data from file '" + file.getName() + "' has been inserted.");
    }

    public void closeConnection(Connection connection) {
        try {
            if (connection != null) {
                connection.close();
                System.err.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}