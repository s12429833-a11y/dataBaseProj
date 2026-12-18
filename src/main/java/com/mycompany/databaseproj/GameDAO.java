
package com.mycompany.databaseproj;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class GameDAO {

    // Get database connection
    private Connection getConnection() throws SQLException {

        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection failed!");
        }

        return con;
    }

    // Convert ResultSet row into Game object
    private Game mapGame(ResultSet rs) throws SQLException {

        int gameId = rs.getInt("game_id");
        String name = rs.getString("game_name");

        String genreValue = rs.getString("genre");

        GameGenre genre = null;

        if (genreValue != null) {
            genre = GameGenre.valueOf(genreValue);
        }

        String age = rs.getString("age_rating");

        String ratingValue = rs.getString("global_rating");

        String imagePath = rs.getString("cover_image");
        String description = rs.getString("description");

        return new Game(
                gameId,
                name,
                genre,
                age,
                ratingValue,
                imagePath,
                description
        );
    }

    // Get all games
    public ArrayList<Game> getAllGames() throws SQLException {

        ArrayList<Game> games = new ArrayList<>();

        String sql = """
                SELECT game_id, game_name, genre, age_rating,
                       global_rating, cover_image, description
                FROM game
                ORDER BY game_id
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                games.add(mapGame(rs));
            }
        }

        return games;
    }

    // Get game by ID
    public Game getGameById(int gameId) throws SQLException {

        String sql = """
                SELECT game_id, game_name, genre, age_rating,
                       global_rating, cover_image, description
                FROM game
                WHERE game_id = ?
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, gameId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapGame(rs);
                }
            }
        }

        return null;
    }

    // Add new game
    // Returns the generated game ID
    public int addGame(Game game) throws SQLException {

        String sql = """
                INSERT INTO game
                (game_name, genre, age_rating, global_rating,
                 cover_image, description)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING game_id
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, game.name);

            if (game.genre != null) {
                ps.setObject(2, game.genre.name(), Types.OTHER);
            } else {
                ps.setNull(2, Types.OTHER);
            }

            ps.setString(3, game.age);

            if (game.rating != null && !game.rating.isBlank()) {
                ps.setBigDecimal(4, new BigDecimal(game.rating));
            } else {
                ps.setNull(4, Types.NUMERIC);
            }

            ps.setString(5, game.imagePath);
            ps.setString(6, game.description);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("game_id");
                }
            }
        }

        return -1;
    }

    // Update existing game
    public boolean updateGame(Game game) throws SQLException {

        String sql = """
                UPDATE game
                SET game_name = ?,
                    genre = ?,
                    age_rating = ?,
                    global_rating = ?,
                    cover_image = ?,
                    description = ?
                WHERE game_id = ?
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, game.name);

            if (game.genre != null) {
                ps.setObject(2, game.genre.name(), Types.OTHER);
            } else {
                ps.setNull(2, Types.OTHER);
            }

            ps.setString(3, game.age);

            if (game.rating != null && !game.rating.isBlank()) {
                ps.setBigDecimal(4, new BigDecimal(game.rating));
            } else {
                ps.setNull(4, Types.NUMERIC);
            }

            ps.setString(5, game.imagePath);
            ps.setString(6, game.description);
            ps.setInt(7, game.gameId);

            return ps.executeUpdate() > 0;
        }
    }

    // Delete game
    public boolean deleteGame(int gameId) throws SQLException {

        String sql = """
                DELETE FROM game
                WHERE game_id = ?
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, gameId);

            return ps.executeUpdate() > 0;
        }
    }
}
