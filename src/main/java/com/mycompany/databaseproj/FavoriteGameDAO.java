/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FavoriteGameDAO {

    // إضافة لعبة للمفضلة
    public boolean addFavorite(int playerId, int gameId) {
        String sql = """
                INSERT INTO public.favorite_game (player_id, game_id)
                VALUES (?, ?)
                ON CONFLICT (player_id, game_id) DO NOTHING
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, playerId);
                ps.setInt(2, gameId);

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // حذف لعبة من المفضلة
    public boolean removeFavorite(int playerId, int gameId) {
        String sql = """
                DELETE FROM public.favorite_game
                WHERE player_id = ? AND game_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, playerId);
                ps.setInt(2, gameId);

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // جلب أرقام الألعاب المفضلة للاعب
    public ArrayList<Integer> getFavoriteGameIds(int playerId) {
        ArrayList<Integer> gameIds = new ArrayList<>();

        String sql = """
                SELECT game_id
                FROM public.favorite_game
                WHERE player_id = ?
                ORDER BY game_id
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return gameIds;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, playerId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        gameIds.add(rs.getInt("game_id"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return gameIds;
    }

    // فحص إذا اللعبة موجودة بمفضلة اللاعب
    public boolean isFavorite(int playerId, int gameId) {
        String sql = """
                SELECT 1
                FROM public.favorite_game
                WHERE player_id = ? AND game_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, playerId);
                ps.setInt(2, gameId);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}