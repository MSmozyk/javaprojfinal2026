package com.gametracker;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// All SQLite operations are kept separate from the user interface.
public class Database {
    private static final String URL = "jdbc:sqlite:games.db";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public void initialize() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS games (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL CHECK(length(trim(title)) > 0),
                    platform TEXT NOT NULL CHECK(length(trim(platform)) > 0),
                    status TEXT NOT NULL CHECK(status IN
                        ('Not Started', 'Completed', 'Dropped')),
                    rating REAL CHECK(rating BETWEEN 0 AND 10),
                    hours_played REAL NOT NULL DEFAULT 0 CHECK(hours_played >= 0),
                    notes TEXT NOT NULL DEFAULT ''
                )
                """;
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    public List<Game> getAllGames() throws SQLException {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT * FROM games ORDER BY title COLLATE NOCASE, id";
        try (Connection conn = connect(); Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                double value = rs.getDouble("rating");
                Double rating = rs.wasNull() ? null : value;
                games.add(new Game(rs.getInt("id"), rs.getString("title"),
                        rs.getString("platform"), rs.getString("status"), rating,
                        rs.getDouble("hours_played"), rs.getString("notes")));
            }
        }
        return games;
    }

    public void addGame(Game game) throws SQLException {
        String sql = "INSERT INTO games (title, platform, status, rating, hours_played, notes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            setGameValues(stmt, game);
            stmt.executeUpdate();
        }
    }

    public void updateGame(Game game) throws SQLException {
        String sql = "UPDATE games SET title=?, platform=?, status=?, rating=?, hours_played=?, notes=? WHERE id=?";
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            setGameValues(stmt, game);
            stmt.setInt(7, game.getId());
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("The selected game no longer exists.");
            }
        }
    }

    public void deleteGame(int id) throws SQLException {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM games WHERE id=?")) {
            stmt.setInt(1, id);
            if (stmt.executeUpdate() != 1) {
                throw new SQLException("The selected game no longer exists.");
            }
        }
    }

    // Use parameters instead of concatenating user input into SQL.
    private void setGameValues(PreparedStatement stmt, Game game) throws SQLException {
        stmt.setString(1, game.getTitle());
        stmt.setString(2, game.getPlatform());
        stmt.setString(3, game.getStatus());
        if (game.getRating() == null) {
            stmt.setNull(4, Types.REAL);
        } else {
            stmt.setDouble(4, game.getRating());
        }
        stmt.setDouble(5, game.getHoursPlayed());
        stmt.setString(6, game.getNotes());
    }
}
