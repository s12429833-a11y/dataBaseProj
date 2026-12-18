/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;

import java.time.LocalDateTime;

public class Transaction {

    private int transactionId;
    private int playerId;

    private String type;//ADD.DEDUCT
    private String source;//ADMING ,GAMING, MENU

    private double amount;
    private double balanceAfter;

    private LocalDateTime dateTime;
    private String description;

    public Transaction(int transactionId, int playerId,
                       String type, String source,
                       double amount, double balanceAfter,
                       LocalDateTime dateTime, String description) {

        this.transactionId = transactionId;
        this.playerId = playerId;
        this.type = type;
        this.source = source;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.dateTime = dateTime;
        this.description = description;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getType() {
        return type;
    }

    public String getSource() {
        return source;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getDescription() {
        return description;
    }
}