
package com.mycompany.databaseproj;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class EmployeeDAO {

    private Connection getConnection() throws SQLException {
        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException("Could not connect to database!");
        }

        return con;
    }

    private employee mapEmployee(ResultSet rs) throws SQLException {

        employeePanel.EmployeeRole role =
                employeePanel.EmployeeRole.valueOf(
                        rs.getString("employee_role")
                );

        return new employee(
                rs.getInt("employee_id"),
                rs.getString("employee_name"),
                rs.getString("phone_number"),
                rs.getString("password_hash"),
                rs.getString("email"),
                role,
                rs.getString("imagepath"),
                rs.getBoolean("active")
        );
    }

    public ArrayList<employee> getAllEmployees() throws SQLException {
        ArrayList<employee> employees = new ArrayList<>();

        String sql = """
            SELECT *
            FROM employee
            ORDER BY employee_id
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                employees.add(mapEmployee(rs));
            }
        }

        return employees;
    }

    public employee getEmployeeById(int employeeID) throws SQLException {
        String sql = """
            SELECT *
            FROM employee
            WHERE employee_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeID);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapEmployee(rs);
                }
            }
        }

        return null;
    }

    public int addEmployee(employee emp) throws SQLException {
        String sql = """
            INSERT INTO employee
            (employee_name, phone_number, password_hash,
             employee_role, email, imagepath, active)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            RETURNING employee_id
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, emp.getEmployeeName());
            ps.setString(2, emp.getPhoneNumber());
            ps.setString(3, emp.getPasswordHash());

            ps.setObject(4, emp.getRole().name(), Types.OTHER);

            ps.setString(5, emp.getEmail());
            ps.setString(6, emp.getImagePath());
            ps.setBoolean(7, emp.isActive());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("employee_id");
                }
            }
        }

        return -1;
    }

    public boolean updateEmployee(employee emp) throws SQLException {
        String sql = """
            UPDATE employee
            SET employee_name = ?,
                phone_number = ?,
                password_hash = ?,
                employee_role = ?,
                email = ?,
                imagepath = ?,
                active = ?
            WHERE employee_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, emp.getEmployeeName());
            ps.setString(2, emp.getPhoneNumber());
            ps.setString(3, emp.getPasswordHash());

            ps.setObject(4, emp.getRole().name(), Types.OTHER);

            ps.setString(5, emp.getEmail());
            ps.setString(6, emp.getImagePath());
            ps.setBoolean(7, emp.isActive());
            ps.setInt(8, emp.getEmployeeID());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteEmployee(int employeeID) throws SQLException {
        String sql = """
            DELETE FROM employee
            WHERE employee_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeID);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateActiveStatus(int employeeID, boolean active)
            throws SQLException {

        String sql = """
            UPDATE employee
            SET active = ?
            WHERE employee_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, employeeID);

            return ps.executeUpdate() > 0;
        }
    }

    // Update profile information
    public boolean updateProfileInfo(
            int employeeId,
            String name,
            String email,
            String phone) throws SQLException {

        String sql = """
            UPDATE employee
            SET employee_name = ?,
                email = ?,
                phone_number = ?
            WHERE employee_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setInt(4, employeeId);

            return ps.executeUpdate() > 0;
        }
    }

    // Update profile picture path
    public boolean updateProfilePicture(
            int employeeId,
            String imagePath) throws SQLException {

        String sql = """
            UPDATE employee
            SET imagepath = ?
            WHERE employee_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, imagePath);
            ps.setInt(2, employeeId);

            return ps.executeUpdate() > 0;
        }
    }

    // Update password hash
    public boolean updatePasswordHash(
            int employeeId,
            String passwordHash) throws SQLException {

        String sql = """
            UPDATE employee
            SET password_hash = ?
            WHERE employee_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, passwordHash);
            ps.setInt(2, employeeId);

            return ps.executeUpdate() > 0;
        }
    }
}
