
package com.mycompany.databaseproj;

import java.sql.SQLException;
import java.util.ArrayList;

public class WalletManager {

    private final WalletDAO walletDAO;
    private final PlayerDAO playerDAO;

    public WalletManager() {

        walletDAO = new WalletDAO();
        playerDAO = new PlayerDAO();
    }

    // Find player from database
    public Player findPlayer(int playerId) {

        try {
            return playerDAO.getPlayerById(playerId);

        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // Add balance
    public boolean addBalance(
            int playerId,
            double amount,
            String description) {

        if (amount <= 0) {
            return false;
        }

        try {
            return walletDAO.addBalance(
                    playerId,
                    amount,
                    description
            );

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // Deduct balance
    public boolean deductBalance(
            int playerId,
            double amount,
            String source,
            String description) {

        if (amount <= 0) {
            return false;
        }

        try {
            return walletDAO.deductBalance(
                    playerId,
                    amount,
                    source,
                    description
            );

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // Get all transactions
    public ArrayList<Transaction> getTransactions() {

        try {
            return walletDAO.getAllTransactions();

        } catch (SQLException ex) {
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get transactions for a specific player
    public ArrayList<Transaction> getPlayerTransactions(int playerId) {

        try {
            return walletDAO.getPlayerTransactions(playerId);

        } catch (SQLException ex) {
            ex.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    
    
    
}
