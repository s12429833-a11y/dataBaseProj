
package com.mycompany.databaseproj;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class WalletDAO {

    private Connection getConnection() throws SQLException {

        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection failed!");
        }

        return con;
    }

    // Add balance
    public boolean addBalance(int playerId, double amount,
                              String description) throws SQLException {

        return updateBalance(
                playerId,
                amount,
                "ADD",
                "ADMIN",
                description
        );
    }

    // Deduct balance
    public boolean deductBalance(int playerId, double amount,
                                 String source,
                                 String description) throws SQLException {

        if (!source.equals("GAMING") && !source.equals("MENU")) {
            throw new IllegalArgumentException("Invalid transaction source");
        }

        return updateBalance(
                playerId,
                amount,
                "DEDUCT",
                source,
                description
        );
    }

    // Normal wallet transaction
    private boolean updateBalance(int playerId, double amount,
                                  String type, String source,
                                  String description) throws SQLException {

        if (amount <= 0) {
            return false;
        }

        BigDecimal transactionAmount = BigDecimal.valueOf(amount);

        String updateSql;

        if (type.equals("ADD")) {

            updateSql = """
                    UPDATE public.player
                    SET balance = balance + ?
                    WHERE player_id = ?
                    RETURNING balance
                    """;

        } else {

            updateSql = """
                    UPDATE public.player
                    SET balance = balance - ?
                    WHERE player_id = ?
                    AND balance >= ?
                    RETURNING balance
                    """;
        }

        String insertSql = """
                INSERT INTO public.wallet_transactions
                (player_id, type, source, amount, balance_after, description)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {

                BigDecimal newBalance;

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                    ps.setBigDecimal(1, transactionAmount);
                    ps.setInt(2, playerId);

                    if (type.equals("DEDUCT")) {
                        ps.setBigDecimal(3, transactionAmount);
                    }

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        newBalance = rs.getBigDecimal("balance");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                    ps.setInt(1, playerId);
                    ps.setString(2, type);
                    ps.setString(3, source);
                    ps.setBigDecimal(4, transactionAmount);
                    ps.setBigDecimal(5, newBalance);
                    ps.setString(6, description);

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException ex) {

                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }

                throw ex;
            }
        }
    }

    /*
     * Deduct balance using an existing connection.
     *
     * This method does NOT commit or rollback.
     * The caller controls the transaction.
     */
    public boolean deductBalanceInTransaction(
            Connection con,
            int playerId,
            BigDecimal amount,
            String source,
            String description) throws SQLException {

        if (con == null || amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (!source.equals("GAMING") && !source.equals("MENU")) {
            throw new IllegalArgumentException("Invalid transaction source");
        }

        String updateSql = """
                UPDATE public.player
                SET balance = balance - ?
                WHERE player_id = ?
                AND balance >= ?
                RETURNING balance
                """;

        String insertSql = """
                INSERT INTO public.wallet_transactions
                (player_id, type, source, amount, balance_after, description)
                VALUES (?, 'DEDUCT', ?, ?, ?, ?)
                """;

        BigDecimal newBalance;

        try (PreparedStatement ps = con.prepareStatement(updateSql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, playerId);
            ps.setBigDecimal(3, amount);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return false;
                }

                newBalance = rs.getBigDecimal("balance");
            }
        }

        try (PreparedStatement ps = con.prepareStatement(insertSql)) {

            ps.setInt(1, playerId);
            ps.setString(2, source);
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, newBalance);
            ps.setString(5, description);

            ps.executeUpdate();
        }

        return true;
    }

    // Get all transactions
    public ArrayList<Transaction> getAllTransactions()
            throws SQLException {

        ArrayList<Transaction> transactions = new ArrayList<>();

        String sql = """
                SELECT *
                FROM public.wallet_transactions
                ORDER BY date_time DESC
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                transactions.add(mapTransaction(rs));
            }
        }

        return transactions;
    }

    // Get transactions for a specific player
    public ArrayList<Transaction> getPlayerTransactions(int playerId)
            throws SQLException {

        ArrayList<Transaction> transactions = new ArrayList<>();

        String sql = """
                SELECT *
                FROM public.wallet_transactions
                WHERE player_id = ?
                ORDER BY date_time DESC
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        }

        return transactions;
    }

    // Convert ResultSet into Transaction object
    private Transaction mapTransaction(ResultSet rs)
            throws SQLException {

        int transactionId = rs.getInt("transaction_id");
        int playerId = rs.getInt("player_id");

        String type = rs.getString("type");
        String source = rs.getString("source");

        double amount = rs.getBigDecimal("amount").doubleValue();

        double balanceAfter =
                rs.getBigDecimal("balance_after").doubleValue();

        Timestamp timestamp = rs.getTimestamp("date_time");

        LocalDateTime dateTime = timestamp == null
                ? null
                : timestamp.toLocalDateTime();

        String description = rs.getString("description");

        return new Transaction(
                transactionId,
                playerId,
                type,
                source,
                amount,
                balanceAfter,
                dateTime,
                description
        );
    }
}
