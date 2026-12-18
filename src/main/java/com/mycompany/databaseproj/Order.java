/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;


public class Order {

    private Integer orderId; 
    private MenuItem item;
    private int quantity;
    private int playerId;
    private Integer employeeId;

    private final String[] statuses = {
        "Preparing",
        "Prepared",
        "Cancelled"
    };

    private String status = statuses[0];

    public Order(MenuItem item, int quantity, int playerId) {
        this.item = item;
        this.quantity = quantity;
        this.playerId = playerId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPlayerId() {
        return playerId;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public String[] getStatuses() {
        return statuses;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}