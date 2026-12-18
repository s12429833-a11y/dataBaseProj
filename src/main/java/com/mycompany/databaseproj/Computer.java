/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;

import java.math.BigDecimal;

public class Computer {

    private int computerId;
    private String computerName;
    private ComputerStatus status;
    private BigDecimal hourlyRate;
    

    public Computer(
            int computerId,
            String computerName,
            ComputerStatus status,
            BigDecimal hourlyRate
    ) {
        this.computerId = computerId;
        this.computerName = computerName;
        this.status = status;
        this.hourlyRate = hourlyRate;
    }

    public int getComputerId() {
        return computerId;
    }

    public void setComputerId(int computerId) {
        this.computerId = computerId;
    }

    public String getComputerName() {
        return computerName;
    }

    public void setComputerName(String computerName) {
        this.computerName = computerName;
    }

    public ComputerStatus getStatus() {
        return status;
    }

    public void setStatus(ComputerStatus status) {
        this.status = status;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
}