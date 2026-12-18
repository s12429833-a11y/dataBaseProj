/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class MenuItemDAO {

    // جلب كل الأصناف
    public ArrayList<MenuItem> getAllMenuItems() {
        ArrayList<MenuItem> items = new ArrayList<>();

        String sql = """
                SELECT item_id, name, price, is_food, available, image_path
                FROM public.menu_items
                ORDER BY item_id
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return items;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    MenuItem item = new MenuItem(
                            rs.getInt("item_id"),
                            rs.getString("name"),
                            rs.getBigDecimal("price"),
                            rs.getBoolean("is_food"),
                            rs.getBoolean("available"),
                            rs.getString("image_path")
                    );

                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    // إضافة صنف جديد؛ قاعدة البيانات تولّد item_id
    public MenuItem addMenuItem(MenuItem item) {
        String sql = """
                INSERT INTO public.menu_items
                    (name, price, is_food, available, image_path)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return null;
            }

            try (PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            )) {
                ps.setString(1, item.getName());
                ps.setBigDecimal(2, item.getPrice());
                ps.setBoolean(3, item.isFood());
                ps.setBoolean(4, item.isAvailable());
                ps.setString(5, item.getImagePath());

                int rowsInserted = ps.executeUpdate();

                if (rowsInserted == 0) {
                    return null;
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        item.setId(keys.getInt(1));
                        return item;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // تعديل صنف موجود باستخدام ID
    public boolean updateMenuItem(MenuItem item) {
        String sql = """
                UPDATE public.menu_items
                SET name = ?,
                    price = ?,
                    is_food = ?,
                    available = ?,
                    image_path = ?
                WHERE item_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, item.getName());
                ps.setBigDecimal(2, item.getPrice());
                ps.setBoolean(3, item.isFood());
                ps.setBoolean(4, item.isAvailable());
                ps.setString(5, item.getImagePath());
                ps.setInt(6, item.getId());

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // حذف صنف باستخدام ID
    public boolean deleteMenuItem(int itemId) {
        String sql = """
                DELETE FROM public.menu_items
                WHERE item_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, itemId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}