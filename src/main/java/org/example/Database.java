package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class Database {
    MbusTelegramParser telegramParser;
    private static final String URL = "jdbc:sqlite:waterMeters.db";


    Database(MbusTelegramParser telegramParser) {
        this.telegramParser = telegramParser;
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public void initDatabase() {
            String createMeters = """
        CREATE TABLE IF NOT EXISTS Meters (
            meterId TEXT PRIMARY KEY,
            manufacturer TEXT,
            version INTEGER,
            medium TEXT
        );
    """;

            String createReadings = """
        CREATE TABLE IF NOT EXISTS Readings (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            meterId TEXT NOT NULL,
            accessNumber INTEGER,
            status TEXT,
            totalVolume REAL,               -- allow NULL instead of forcing NOT NULL
            timestamp DATETIME NOT NULL,
            FOREIGN KEY (meterId) REFERENCES Meters(meterId)
        );
    """;

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createMeters);
            stmt.execute(createReadings);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertMeter(String meterId, String manufacturer, int version, String medium) {
        String sql = """
            INSERT INTO Meters (meterId, manufacturer, version, medium)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(meterId) DO UPDATE SET
                manufacturer = excluded.manufacturer,
                version = excluded.version,
                medium = excluded.medium;
        """;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, meterId);
            pstmt.setString(2, manufacturer);
            pstmt.setInt(3, version);
            pstmt.setString(4, medium);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Insert Readings row
    public void insertReading(String meterId, int accessNumber, String status, double totalVolume, String timestamp) {
        String sql = """
        INSERT INTO Readings (meterId, accessNumber, status, totalVolume, timestamp)
        VALUES (?, ?, ?, ?, ?);
    """;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, meterId);
            pstmt.setInt(2, accessNumber);
            pstmt.setString(3, status);

            if (totalVolume < 0) {
                pstmt.setNull(4, java.sql.Types.REAL); // safely store NULL
            } else {
                pstmt.setDouble(4, totalVolume);
            }

            pstmt.setString(5, timestamp); // format: "YYYY-MM-DD HH:MM:SS"
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

