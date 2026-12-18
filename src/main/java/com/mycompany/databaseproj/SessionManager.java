
package com.mycompany.databaseproj;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;

public class SessionManager {

    private final GamingSessionDAO sessionDAO;
    private final WalletManager walletManager;

    // Prevent showing the same warning repeatedly for one session
    private final HashSet<Integer> warnedSessions;

    public SessionManager(WalletManager manager) {
        this.walletManager = manager;
        this.sessionDAO = new GamingSessionDAO();
        this.warnedSessions = new HashSet<>();
    }

    // Find one session from PostgreSQL
    public Session findSession(int sessionId) {
        try {
            return sessionDAO.getSessionById(sessionId);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

   
public Session startSession(
        int playerId,
        int computerId,
        int employeeId,
        BigDecimal hourlyRate) {

    try {
        // 1. التأكد أن سعر الساعة صحيح
        if (hourlyRate == null || hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Invalid hourly rate.");
            return null;
        }

        // 2. التأكد أن اللاعب موجود
        Player player = walletManager.findPlayer(playerId);

        if (player == null) {
            System.out.println("Player does not exist.");
            return null;
        }

        // 3. التأكد أن رصيد اللاعب أكبر من صفر
        if (player.getBalance() <= 0) {
            System.out.println("Player has insufficient balance.");
            return null;
        }

        // 4. منع اللاعب من فتح أكثر من Session نشطة
        if (sessionDAO.hasActiveSession(playerId)) {
            System.out.println("Player already has an active session.");
            return null;
        }

        // 5. إنشاء وقت بداية الجلسة
        LocalDateTime now = LocalDateTime.now();

        // 6. إنشاء Session جديدة
        Session session = new Session(
                0,
                playerId,
                computerId,
                employeeId,
                now,
                null,
                hourlyRate,
                BigDecimal.ZERO,
                SessionStatus.ACTIVE,
                now
        );

        // 7. حفظ الجلسة في قاعدة البيانات
        int generatedId = sessionDAO.addSession(session);

        if (generatedId <= 0) {
            System.out.println("Failed to create session.");
            return null;
        }

        // 8. إرجاع الجلسة مع ID الذي أنشأته قاعدة البيانات
        return new Session(
                generatedId,
                playerId,
                computerId,
                employeeId,
                now,
                null,
                hourlyRate,
                BigDecimal.ZERO,
                SessionStatus.ACTIVE,
                now
        );

    } catch (Exception e) {
        System.out.println("Error starting session: " + e.getMessage());
        e.printStackTrace();
        return null;
    }
}


    // Calculate the session cost from its start time
    public BigDecimal calculateCost(Session session,
                                    LocalDateTime currentTime) {

        long elapsedMinutes = Duration.between(
                session.getStartTime(),
                currentTime
        ).toMinutes();

        if (elapsedMinutes < 0) {
            elapsedMinutes = 0;
        }

        return session.getHourlyRateAtStart()
                .multiply(BigDecimal.valueOf(elapsedMinutes))
                .divide(
                        BigDecimal.valueOf(60),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    // Update the player's charge and session information
    public synchronized String updateCharge(int sessionId) {

        Session session = findSession(sessionId);

        if (session == null ||
                session.getStatus() != SessionStatus.ACTIVE) {
            return "INACTIVE";
        }

        LocalDateTime now = LocalDateTime.now();

        // Calculate the total cost up to this moment
        BigDecimal newTotalCost = calculateCost(session, now);

        // Calculate only the amount that has not been charged yet
        BigDecimal amountToCharge = newTotalCost.subtract(
                session.getTotalCost()
        );

        if (amountToCharge.compareTo(BigDecimal.ZERO) < 0) {
            amountToCharge = BigDecimal.ZERO;
        }

        try {

            /*
             * This DAO method performs the following operations
             * together in one database transaction:
             *
             * 1. Locks the session and player records.
             * 2. Deducts the player's balance.
             * 3. Adds a wallet transaction.
             * 4. Updates the session total cost.
             * 5. Stops the session if the balance reaches zero.
             * 6. Releases the computer if the session stops.
             */
            boolean updated = sessionDAO.chargeSession(
                    sessionId,
                    amountToCharge,
                    now
            );

            if (!updated) {

                // Check whether the session became inactive
                Session latestSession = findSession(sessionId);

                if (latestSession == null ||
                        latestSession.getStatus() != SessionStatus.ACTIVE) {

                    warnedSessions.remove(sessionId);
                    return "INACTIVE";
                }

                return "ERROR";
            }

            // Reload the session after the database transaction
            session = findSession(sessionId);

            if (session == null) {
                return "ERROR";
            }

            // The DAO automatically stops the session
            // and releases the computer when the balance reaches zero
            if (session.getStatus()
                    == SessionStatus.STOPPED_INSUFFICIENT_BALANCE) {

                warnedSessions.remove(sessionId);
                return "STOPPED";
            }

            if (session.getStatus() != SessionStatus.ACTIVE) {
                warnedSessions.remove(sessionId);
                return "INACTIVE";
            }

            // Get the updated player balance from PostgreSQL
            Player updatedPlayer = walletManager.findPlayer(
                    session.getPlayerId()
            );

            if (updatedPlayer == null) {
                return "ERROR";
            }

            BigDecimal remainingBalance = BigDecimal.valueOf(
                    updatedPlayer.getBalance()
            );

            // Calculate how many minutes the remaining balance can cover
            BigDecimal remainingMinutes = remainingBalance
                    .multiply(BigDecimal.valueOf(60))
                    .divide(
                            session.getHourlyRateAtStart(),
                            2,
                            RoundingMode.HALF_UP
                    );

            // Warn the player when 15 minutes or less remain
            if (remainingMinutes.compareTo(
                    BigDecimal.valueOf(15)) <= 0) {

                if (!warnedSessions.contains(sessionId)) {
                    warnedSessions.add(sessionId);
                    return "WARNING";
                }

            } else {
                warnedSessions.remove(sessionId);
            }

            return "UPDATED";

        } catch (SQLException ex) {
            ex.printStackTrace();
            return "ERROR";
        }
    }

    // End an active session normally
    public synchronized boolean endSession(int sessionId) {

        Session session = findSession(sessionId);

        if (session == null ||
                session.getStatus() != SessionStatus.ACTIVE) {
            return false;
        }

        // Charge the player for the time used before ending
        String result = updateCharge(sessionId);

        if (result.equals("STOPPED") ||
                result.equals("INACTIVE") ||
                result.equals("ERROR")) {
            return false;
        }

        try {

            // Reload because updateCharge may have changed the session
            session = findSession(sessionId);

            if (session == null ||
                    session.getStatus() != SessionStatus.ACTIVE) {
                return false;
            }

            /*
             * completeSession updates the session status and end time,
             * and releases the computer in the same transaction.
             */
            boolean completed = sessionDAO.completeSession(
                    sessionId,
                    LocalDateTime.now()
            );

            if (completed) {
                warnedSessions.remove(sessionId);
            }

            return completed;

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // Get all gaming sessions
    public ArrayList<Session> getSessions() {
        try {
            return sessionDAO.getAllSessions();
        } catch (SQLException ex) {
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get all sessions belonging to a specific player
    public ArrayList<Session> getPlayerSessions(int playerId) {
        try {
            return sessionDAO.getPlayerSessions(playerId);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }
}
