
package com.mycompany.databaseproj;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginDAO {

    public boolean login(String username, String password)
            throws Exception {

        String hashedPassword = PasswordUtil.hashPassword(password);

        // =========================
        // FIRST: CHECK PLAYER
        // =========================

        String playerSQL = """
                SELECT *
                FROM public.player
                WHERE nickname = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(playerSQL)) {

            ps.setString(1, username);

            int playerID;
            String nickname;
            String storedPassword;
            String phoneNumber;
            double balance;
            String imagePath;
            String email;

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    storedPassword = rs.getString("password_hash");

                    if (storedPassword == null
                            || !storedPassword.equals(hashedPassword)) {
                        return false;
                    }

                    playerID = rs.getInt("player_id");
                    nickname = rs.getString("nickname");
                    phoneNumber = rs.getString("phone_number");
                    balance = rs.getDouble("balance");
                    imagePath = rs.getString("profilepicture");
                    email = rs.getString("email");
                } else {
                    playerID = -1;
                    nickname = null;
                    storedPassword = null;
                    phoneNumber = null;
                    balance = 0;
                    imagePath = null;
                    email = null;
                }
            }

            // Player found and password is correct
            if (playerID != -1) {

                // Set player online in database
                String updateSQL = """
                        UPDATE public.player
                        SET active = TRUE
                        WHERE player_id = ?
                        """;

                try (PreparedStatement updatePS =
                             con.prepareStatement(updateSQL)) {

                    updatePS.setInt(1, playerID);

                    int updatedRows = updatePS.executeUpdate();

                    if (updatedRows == 0) {
                        throw new Exception(
                                "Could not update player online status."
                        );
                    }
                }

                Player player = new Player(
                        playerID,
                        nickname,
                        storedPassword,
                        phoneNumber,
                        balance,
                        imagePath,
                        true,
                        email
                );

                LoginSession.clear();
                LoginSession.currentPlayer = player;
                LoginSession.role = "PLAYER";

                return true;
            }
        }

        // =========================
        // SECOND: CHECK EMPLOYEE
        // =========================

        String employeeSQL = """
                SELECT *
                FROM public.employee
                WHERE employee_name = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(employeeSQL)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword =
                            rs.getString("password_hash");

                    boolean active = rs.getBoolean("active");

                    if (!active) {
                        throw new Exception(
                                "This employee account is inactive."
                        );
                    }

                    if (storedPassword == null
                            || !storedPassword.equals(hashedPassword)) {
                        return false;
                    }

                    employee emp = new employee(
                            rs.getInt("employee_id"),
                            rs.getString("employee_name"),
                            rs.getString("phone_number"),
                            storedPassword,
                            rs.getString("email"),
                            employeePanel.EmployeeRole.valueOf(
                                    rs.getString("employee_role")
                            ),
                            rs.getString("imagepath"),
                            active
                    );

                    LoginSession.clear();
                    LoginSession.currentEmployee = emp;
                    LoginSession.role =
                            rs.getString("employee_role");

                    return true;
                }
            }
        }

        return false;
    }
}
