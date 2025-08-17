package com.example;
import java.sql.*;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        String jdbcUrl = "jdbc:postgresql://localhost:5432/vyson";
        String username = "postgres";
        String password = "VoiceOver@123";
        Connection connection = null;
        //String query = "SELECT * FROM url_shortener";

        try {
            // Register the PostgreSQL driver
            Class.forName("org.postgresql.Driver");

            // Connect to the database
            connection = DriverManager.getConnection(jdbcUrl, username, password);
            //Statement statement = connection.createStatement();

            // 1000000 rows
            // insertUrlsBatch(connection, 1000000);
            // 1000000 * 10 rows
            // insertUrlsBatch(connection, 1000000 * 10);
            // 1000000 * 100 rows
            // insertUrlsBatch(connection, 1000000 * 100);
            List<String> shortCodes = List.of("code1001", "code1000996", "code230303", "code16000", "code998996");
            int timestoRunTheRetrieval = 1000000000;

            long queryExecutionStart = System.currentTimeMillis();
            for (int i = 0; i < timestoRunTheRetrieval; i++) {
                retrieveUrls(connection, shortCodes);
            }
            long queryExecutionEnd = System.currentTimeMillis();
            System.out.println("Query took " + (queryExecutionEnd - queryExecutionStart) + " ms");

        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Connection to database failed: " + e.getMessage());
        } finally {
            // Close the connection
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
    }

    public static void insertUrlsBatch(Connection connection, int numberOfRows) {

        String getMaxCodeSQL = "SELECT MAX(CAST(SUBSTRING(short_code FROM '\\d+') AS INTEGER)) AS max_code FROM url_shortener";
        String insertSQL = "INSERT INTO url_shortener (original_url, short_code) VALUES (?, ?)";

        try (PreparedStatement getMaxStmt = connection.prepareStatement(getMaxCodeSQL);
                PreparedStatement insertionStmt = connection.prepareStatement(insertSQL)) {
            ResultSet rs = getMaxStmt.executeQuery();
            int start = 0;
           
            if (rs.next()) {
                start = rs.getInt("max_code");
            }

            long queryExecutionStart = System.currentTimeMillis();
            connection.setAutoCommit(false);

            for (int i = 1; i <= numberOfRows; i++) {
                int next = start + i;
                String url = "https://example" + next + ".com";
                String shortCode = "code" + next;

                insertionStmt.setString(1, url);
                insertionStmt.setString(2, shortCode);
                insertionStmt.addBatch();

                if (i % 100 == 0) {
                    insertionStmt.executeBatch();
                }
            }

            insertionStmt.executeBatch();
            connection.commit();
            long queryExecutionEnd = System.currentTimeMillis();
            System.out.println("Query took " + (queryExecutionEnd - queryExecutionStart) + " ms");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void retrieveUrls(Connection connection, List<String> shortcodes) {

        String getOriginalUrlSQL = "SELECT original_url FROM url_shortener WHERE short_code IN (" +  
        shortcodes.stream().map(code -> "'" + code + "'").collect(Collectors.joining(", "))
        + ")";
        try (
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(getOriginalUrlSQL)
        ) {
            while (rs.next()) {
                String url = rs.getString("original_url");
                //System.out.println("Original URL: " + url);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}