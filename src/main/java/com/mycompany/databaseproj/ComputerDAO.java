
package com.mycompany.databaseproj;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ComputerDAO {

    // Get all computers
    public ArrayList<Computer> getAllComputers() {

        ArrayList<Computer> computers = new ArrayList<>();

        String sql = """
                SELECT *
                FROM public.computer
                ORDER BY computer_id
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return computers;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Computer computer = new Computer(
                            rs.getInt("computer_id"),
                            rs.getString("computer_name"),
                            ComputerStatus.valueOf(rs.getString("status")),
                            rs.getBigDecimal("hourly_rate")
                    );

                    computers.add(computer);
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        return computers;
    }

    // Add computer
    public Computer addComputer(
            String computerName,
            ComputerStatus status,
            BigDecimal hourlyRate) {

        String sql = """
                INSERT INTO public.computer
                    (computer_name, status, hourly_rate)
                VALUES (?, CAST(? AS comp_status), ?)
                RETURNING computer_id
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setString(1, computerName);
                ps.setString(2, status.name());
                ps.setBigDecimal(3, hourlyRate);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        int newId = rs.getInt("computer_id");

                        return new Computer(
                                newId,
                                computerName,
                                status,
                                hourlyRate
                        );
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Update computer information
    public boolean updateComputer(Computer computer) {

        String sql = """
                UPDATE public.computer
                SET computer_name = ?,
                    status = CAST(? AS comp_status),
                    hourly_rate = ?
                WHERE computer_id = ?
                """;

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setString(1, computer.getComputerName());
                ps.setString(2, computer.getStatus().name());
                ps.setBigDecimal(3, computer.getHourlyRate());
                ps.setInt(4, computer.getComputerId());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update computer status using an existing connection
    // The caller controls commit and rollback.
    public boolean updateComputerStatus(
            Connection connection,
            int computerId,
            ComputerStatus status) throws SQLException {

        String sql = """
                UPDATE public.computer
                SET status = CAST(? AS comp_status)
                WHERE computer_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, computerId);

            return ps.executeUpdate() > 0;
        }
    }

    // Change computer from AVAILABLE to IN_USE only
    // Prevents two sessions from using the same computer.
    public boolean markComputerInUseIfAvailable(
            Connection connection,
            int computerId) throws SQLException {

        String sql = """
                UPDATE public.computer
                SET status = CAST('IN_USE' AS comp_status)
                WHERE computer_id = ?
                AND status = CAST('AVAILABLE' AS comp_status)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, computerId);

            return ps.executeUpdate() > 0;
        }
    }

    // Return computer to AVAILABLE only if it is IN_USE
    public boolean markComputerAvailable(
            Connection connection,
            int computerId) throws SQLException {

        String sql = """
                UPDATE public.computer
                SET status = CAST('AVAILABLE' AS comp_status)
                WHERE computer_id = ?
                AND status = CAST('IN_USE' AS comp_status)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, computerId);

            return ps.executeUpdate() > 0;
        }
    }
}
