package Database;

import java.io.*;
import java.sql.*;

/**
 * The GtfsLoader class is responsible for loading GTFS data
 * from a folder containing `.txt` files into an SQLite database. Each `.txt` file is converted
 * into a corresponding table in the database, with the table structure and data matching the file's content.
 */
public class GtfsLoader {
    private String folderPath;
    private String folderName;

    public GtfsLoader(String folderPath) {
        this.folderPath = folderPath;
        this.folderName = folderPath.substring(folderPath.lastIndexOf("/") + 1);
    }
    
    /**
     * Loads the GTFS data from the folder into an SQLite database.
     * If the database already exists, it connects to it; otherwise, it creates a new database.
     *
     * @return A Connection object to the SQLite database, or null if an error occurs.
     */
    public Connection loadGtfsFolder() {
        String dbPath = folderName + ".db";
        File dbFile = new File(dbPath);
        if (dbFile.exists() && !dbFile.isDirectory()) {
            return connectToExistingDb(dbPath);
        } else {
            return createDatabase(dbPath);
        }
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
            return connection;
        } catch (SQLException e) {
            System.err.println("Error while creating database: " + e.getMessage());
        }
        return null;
    }

    private File[] getTxtFilesFromFolder() {
        File folder = new File(folderPath);
        return folder.listFiles((dir, name) -> name.endsWith(".txt"));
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
        return fileName.substring(0, fileName.indexOf("."));
    }

    private String[] getColumnsFromHeader(BufferedReader br, File file) throws IOException {
        String headerLine = br.readLine();
        if (headerLine == null) {
            System.err.println("File '" + file.getName() + "' is empty. Skipping.");
            return null;
        }
        return headerLine.split(",");
    }

    private void createTableInDatabase(Connection connection, String tableName, String[] columns) throws SQLException {
        StringBuilder createTableSQL = new StringBuilder("CREATE TABLE IF NOT EXISTS " + tableName + " (");
        for (int i = 0; i < columns.length; i++) {
            createTableSQL.append(columns[i]).append(" TEXT");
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