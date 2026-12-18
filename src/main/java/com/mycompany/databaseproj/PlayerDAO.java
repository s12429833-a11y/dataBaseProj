
package com.mycompany.databaseproj;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PlayerDAO {

    private Connection getConnection() throws SQLException {
        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException("Could not connect to database!");
        }

        return con;
    }

    private Player mapPlayer(ResultSet rs) throws SQLException {
        return new Player(
                rs.getInt("player_id"),
                rs.getString("nickname"),
                rs.getString("password_hash"),
                rs.getString("phone_number"),
                rs.getDouble("balance"),
                rs.getString("profilepicture"),
                rs.getBoolean("active"),
                rs.getString("email")
        );
    }

    public ArrayList<Player> getAllPlayers() throws SQLException {
        ArrayList<Player> players = new ArrayList<>();

        String sql = """
            SELECT *
            FROM player
            ORDER BY player_id
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                players.add(mapPlayer(rs));
            }
        }

        return players;
    }

    public Player getPlayerById(int playerId) throws SQLException {
        String sql = """
            SELECT *
            FROM player
            WHERE player_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPlayer(rs);
                }
            }
        }

        return null;
    }

    public int addPlayer(Player player) throws SQLException {
        String sql = """
            INSERT INTO player
            (nickname, password_hash, phone_number,
             email, balance, profilepicture, active)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            RETURNING player_id
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, player.getNickname());
            ps.setString(2, player.getPasswordHash());
            ps.setString(3, player.getPhoneNum());
            ps.setString(4, player.getEmail());
            ps.setDouble(5, player.getBalance());
            ps.setString(6, player.getImagePath());
            ps.setBoolean(7, player.isActive());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("player_id");
                }
            }
        }

        return -1;
    }

    public boolean updatePlayer(Player player) throws SQLException {
        String sql = """
            UPDATE player
            SET nickname = ?,
                password_hash = ?,
                phone_number = ?,
                email = ?,
                balance = ?,
                profilepicture = ?,
                active = ?
            WHERE player_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, player.getNickname());
            ps.setString(2, player.getPasswordHash());
            ps.setString(3, player.getPhoneNum());
            ps.setString(4, player.getEmail());
            ps.setDouble(5, player.getBalance());
            ps.setString(6, player.getImagePath());
            ps.setBoolean(7, player.isActive());
            ps.setInt(8, player.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletePlayer(int playerId) throws SQLException {
        String sql = """
            DELETE FROM player
            WHERE player_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateBalance(int playerId, double newBalance)
            throws SQLException {

        if (newBalance < 0) {
            throw new IllegalArgumentException(
                    "Balance cannot be negative!"
            );
        }

        String sql = """
            UPDATE player
            SET balance = ?
            WHERE player_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, newBalance);
            ps.setInt(2, playerId);

            return ps.executeUpdate() > 0;
        }
    }

    // Update profile information
    public boolean updateProfileInfo(
            int playerId,
            String nickname,
            String email,
            String phone) throws SQLException {

        String sql = """
            UPDATE player
            SET nickname = ?,
                email = ?,
                phone_number = ?
            WHERE player_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nickname);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setInt(4, playerId);

            return ps.executeUpdate() > 0;
        }
    }

    // Update profile picture path
    public boolean updateProfilePicture(
            int playerId,
            String imagePath) throws SQLException {

        String sql = """
            UPDATE player
            SET profilepicture = ?
            WHERE player_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, imagePath);
            ps.setInt(2, playerId);

            return ps.executeUpdate() > 0;
        }
    }

    // Update password hash
    public boolean updatePasswordHash(
            int playerId,
            String passwordHash) throws SQLException {

        String sql = """
            UPDATE player
            SET password_hash = ?
            WHERE player_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, passwordHash);
            ps.setInt(2, playerId);

            return ps.executeUpdate() > 0;
        }
    }
}
