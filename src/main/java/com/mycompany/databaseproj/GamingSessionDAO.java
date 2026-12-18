
package com.mycompany.databaseproj;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class GamingSessionDAO {

    private final WalletDAO walletDAO = new WalletDAO();
    private final ComputerDAO computerDAO = new ComputerDAO();

    // Get database connection
    private Connection getConnection() throws SQLException {

        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection failed!");
        }

        return con;
    }

    // Convert ResultSet into Session object
    private Session mapSession(ResultSet rs) throws SQLException {

        Timestamp startTimestamp = rs.getTimestamp("start_time");
        Timestamp endTimestamp = rs.getTimestamp("end_time");
        Timestamp lastChargeTimestamp = rs.getTimestamp("last_charge_at");

        LocalDateTime startTime = startTimestamp == null
                ? null : startTimestamp.toLocalDateTime();

        LocalDateTime endTime = endTimestamp == null
                ? null : endTimestamp.toLocalDateTime();

        LocalDateTime lastChargedAt = lastChargeTimestamp == null
                ? null : lastChargeTimestamp.toLocalDateTime();

        return new Session(
                rs.getInt("session_id"),
                rs.getInt("player_id"),
                rs.getInt("computer_id"),
                rs.getInt("employee_id"),
                startTime,
                endTime,
                rs.getBigDecimal("hourly_rate_at_start"),
                rs.getBigDecimal("total_cost"),
                SessionStatus.valueOf(rs.getString("status")),
                lastChargedAt
        );
    }

    // Add session and reserve computer in ONE transaction
    public int addSession(Session session) throws SQLException {

        String sql = """
                INSERT INTO public.gaming_session
                (
                    start_time,
                    end_time,
                    hourly_rate_at_start,
                    total_cost,
                    status,
                    last_charge_at,
                    player_id,
                    computer_id,
                    employee_id
                )
                VALUES (?, ?, ?, ?, CAST(? AS public.session_status),
                        ?, ?, ?, ?)
                RETURNING session_id
                """;

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {

                // Reserve computer only if it is AVAILABLE
                boolean reserved = computerDAO.markComputerInUseIfAvailable(
                        con,
                        session.getComputerId()
                );

                if (!reserved) {
                    con.rollback();
                    return -1;
                }

                int generatedId;

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setTimestamp(
                            1,
                            Timestamp.valueOf(session.getStartTime())
                    );

                    if (session.getEndTime() == null) {
                        ps.setNull(2, Types.TIMESTAMP);
                    } else {
                        ps.setTimestamp(
                                2,
                                Timestamp.valueOf(session.getEndTime())
                        );
                    }

                    ps.setBigDecimal(3, session.getHourlyRateAtStart());
                    ps.setBigDecimal(4, session.getTotalCost());
                    ps.setString(5, session.getStatus().name());

                    if (session.getLastChargedAt() == null) {
                        ps.setNull(6, Types.TIMESTAMP);
                    } else {
                        ps.setTimestamp(
                                6,
                                Timestamp.valueOf(session.getLastChargedAt())
                        );
                    }

                    ps.setInt(7, session.getPlayerId());
                    ps.setInt(8, session.getComputerId());
                    ps.setInt(9, session.getEmployeeId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }

                        generatedId = rs.getInt("session_id");
                    }
                }

                con.commit();
                return generatedId;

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

    // Get session by ID
    public Session getSessionById(int sessionId) throws SQLException {

        String sql = """
                SELECT *
                FROM public.gaming_session
                WHERE session_id = ?
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, sessionId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapSession(rs);
                }
            }
        }

        return null;
    }

    // Get all sessions
    public ArrayList<Session> getAllSessions() throws SQLException {

        ArrayList<Session> sessions = new ArrayList<>();

        String sql = """
                SELECT *
                FROM public.gaming_session
                ORDER BY start_time DESC
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sessions.add(mapSession(rs));
            }
        }

        return sessions;
    }

    // Get sessions for a specific player
    public ArrayList<Session> getPlayerSessions(int playerId)
            throws SQLException {

        ArrayList<Session> sessions = new ArrayList<>();

        String sql = """
                SELECT *
                FROM public.gaming_session
                WHERE player_id = ?
                ORDER BY start_time DESC
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    sessions.add(mapSession(rs));
                }
            }
        }

        return sessions;
    }

    // Update session details
    public boolean updateSession(Session session) throws SQLException {

        String sql = """
                UPDATE public.gaming_session
                SET end_time = ?,
                    total_cost = ?,
                    status = CAST(? AS public.session_status),
                    last_charge_at = ?
                WHERE session_id = ?
                """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (session.getEndTime() == null) {
                ps.setNull(1, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(
                        1,
                        Timestamp.valueOf(session.getEndTime())
                );
            }

            ps.setBigDecimal(2, session.getTotalCost());
            ps.setString(3, session.getStatus().name());

            if (session.getLastChargedAt() == null) {
                ps.setNull(4, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(
                        4,
                        Timestamp.valueOf(session.getLastChargedAt())
                );
            }

            ps.setInt(5, session.getSessionId());

            return ps.executeUpdate() > 0;
        }
    }

    /*
     * Deduct wallet balance, insert wallet transaction,
     * update session cost and possibly release computer.
     *
     * All operations use ONE database transaction.
     */
    public boolean chargeSession(
            int sessionId,
            BigDecimal requestedCharge,
            LocalDateTime now) throws SQLException {

        if (requestedCharge == null
                || requestedCharge.compareTo(BigDecimal.ZERO) < 0
                || now == null) {
            return false;
        }

        String sessionSql = """
                SELECT player_id, computer_id, total_cost, status
                FROM public.gaming_session
                WHERE session_id = ?
                FOR UPDATE
                """;

        String balanceSql = """
                SELECT balance
                FROM public.player
                WHERE player_id = ?
                FOR UPDATE
                """;

        String updateSessionSql = """
                UPDATE public.gaming_session
                SET total_cost = ?,
                    last_charge_at = ?,
                    status = CAST(? AS public.session_status),
                    end_time = ?
                WHERE session_id = ?
                """;

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {

                int playerId;
                int computerId;
                BigDecimal oldTotalCost;

                // Lock session row
                try (PreparedStatement ps = con.prepareStatement(sessionSql)) {

                    ps.setInt(1, sessionId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        playerId = rs.getInt("player_id");
                        computerId = rs.getInt("computer_id");
                        oldTotalCost = rs.getBigDecimal("total_cost");

                        if (!SessionStatus.ACTIVE.name().equals(
                                rs.getString("status"))) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Lock player row and read current balance
                BigDecimal currentBalance;

                try (PreparedStatement ps = con.prepareStatement(balanceSql)) {

                    ps.setInt(1, playerId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        currentBalance = rs.getBigDecimal("balance");
                    }
                }

                if (currentBalance == null) {
                    con.rollback();
                    return false;
                }

                // Never deduct more than the available balance
                BigDecimal actualCharge = requestedCharge.min(currentBalance);

                BigDecimal newBalance = currentBalance;
                BigDecimal newTotalCost = oldTotalCost;

                if (actualCharge.compareTo(BigDecimal.ZERO) > 0) {

                    boolean deducted = walletDAO.deductBalanceInTransaction(
                            con,
                            playerId,
                            actualCharge,
                            "GAMING",
                            "Gaming session #" + sessionId
                    );

                    if (!deducted) {
                        con.rollback();
                        return false;
                    }

                    newBalance = currentBalance.subtract(actualCharge);
                    newTotalCost = oldTotalCost.add(actualCharge);
                }

                boolean insufficientBalance =
                        newBalance.compareTo(BigDecimal.ZERO) <= 0;

                SessionStatus newStatus = insufficientBalance
                        ? SessionStatus.STOPPED_INSUFFICIENT_BALANCE
                        : SessionStatus.ACTIVE;

                // Update session
                try (PreparedStatement ps =
                             con.prepareStatement(updateSessionSql)) {

                    ps.setBigDecimal(1, newTotalCost);
                    ps.setTimestamp(2, Timestamp.valueOf(now));
                    ps.setString(3, newStatus.name());

                    if (insufficientBalance) {
                        ps.setTimestamp(4, Timestamp.valueOf(now));
                    } else {
                        ps.setNull(4, Types.TIMESTAMP);
                    }

                    ps.setInt(5, sessionId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                // Release computer if the session stopped
                if (insufficientBalance) {

                    boolean released = computerDAO.markComputerAvailable(
                            con,
                            computerId
                    );

                    if (!released) {
                        con.rollback();
                        return false;
                    }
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

    // Stop session and release computer in ONE transaction
    public boolean stopSessionForInsufficientBalance(
            int sessionId,
            LocalDateTime now) throws SQLException {

        return finishSession(
                sessionId,
                now,
                SessionStatus.STOPPED_INSUFFICIENT_BALANCE
        );
    }

    // Complete session and release computer in ONE transaction
    public boolean completeSession(
            int sessionId,
            LocalDateTime now) throws SQLException {

        return finishSession(
                sessionId,
                now,
                SessionStatus.COMPLETED
        );
    }

    // Shared method for completing or stopping a session
    private boolean finishSession(
            int sessionId,
            LocalDateTime now,
            SessionStatus finalStatus) throws SQLException {

        String selectSql = """
                SELECT computer_id
                FROM public.gaming_session
                WHERE session_id = ?
                AND status = CAST('ACTIVE' AS public.session_status)
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE public.gaming_session
                SET status = CAST(? AS public.session_status),
                    end_time = ?,
                    last_charge_at = ?
                WHERE session_id = ?
                AND status = CAST('ACTIVE' AS public.session_status)
                """;

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {

                int computerId;

                // Lock active session
                try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                    ps.setInt(1, sessionId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        computerId = rs.getInt("computer_id");
                    }
                }

                // Update session status
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                    ps.setString(1, finalStatus.name());
                    ps.setTimestamp(2, Timestamp.valueOf(now));
                    ps.setTimestamp(3, Timestamp.valueOf(now));
                    ps.setInt(4, sessionId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                // Release computer
                boolean released = computerDAO.markComputerAvailable(
                        con,
                        computerId
                );

                if (!released) {
                    con.rollback();
                    return false;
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
    
    
    public boolean hasActiveSession(int playerId) throws SQLException {

    String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM public.gaming_session
                WHERE player_id = ?
                AND status = CAST('ACTIVE' AS public.session_status)
            )
            """;

    try (Connection con = getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, playerId);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getBoolean(1);
        }
    }
}
    
    
   public void endAllActiveSessions(int playerId) throws SQLException {

    String releaseComputersSQL = """
        UPDATE public.computer
        SET status = 'AVAILABLE'
        WHERE computer_id IN (
            SELECT computer_id
            FROM public.gaming_session
            WHERE player_id = ?
              AND status = 'ACTIVE'
        )
        """;

    String endSessionsSQL = """
        UPDATE public.gaming_session
        SET status = 'COMPLETED',
            end_time = CURRENT_TIMESTAMP
        WHERE player_id = ?
          AND status = 'ACTIVE'
        """;

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try {

            // Release computers
            try (PreparedStatement pst =
                    con.prepareStatement(releaseComputersSQL)) {

                pst.setInt(1, playerId);
                pst.executeUpdate();
            }

            // Complete player's active sessions
            try (PreparedStatement pst =
                    con.prepareStatement(endSessionsSQL)) {

                pst.setInt(1, playerId);
                pst.executeUpdate();
            }

            con.commit();

        } catch (SQLException ex) {

            con.rollback();
            throw ex;

        } finally {

            con.setAutoCommit(true);
        }
    }
}
}
