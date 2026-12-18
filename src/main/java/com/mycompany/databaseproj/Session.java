/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author LENOVO
 */
public class Session {
    private int sessionId;
    private int playerId;
    private int computerId;
    private int employeeId;
    
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    
    private BigDecimal hourlyRateAtStart;
    private BigDecimal totalCost;
    
    private SessionStatus status;
    
    private LocalDateTime lastChargedAt;
    
    public Session(int sessionId, int playerId,

                   int computerId, int employeeId,

                   LocalDateTime startTime,

                   LocalDateTime endTime,

                   BigDecimal hourlyRateAtStart,

                   BigDecimal totalCost,

                   SessionStatus status,

                   LocalDateTime lastChargedAt) {

        this.sessionId = sessionId;

        this.playerId = playerId;

        this.computerId = computerId;

        this.employeeId = employeeId;

        this.startTime = startTime;

        this.endTime = endTime;

        this.hourlyRateAtStart = hourlyRateAtStart;

        this.totalCost = totalCost;

        this.status = status;

        this.lastChargedAt = lastChargedAt;

    }

    public int getSessionId() {

        return sessionId;

    }

    public int getPlayerId() {

        return playerId;

    }

    public int getComputerId() {

        return computerId;

    }

    public int getEmployeeId() {

        return employeeId;

    }

    public LocalDateTime getStartTime() {

        return startTime;

    }

    public LocalDateTime getEndTime() {

        return endTime;

    }

    public BigDecimal getHourlyRateAtStart() {

        return hourlyRateAtStart;

    }

    public BigDecimal getTotalCost() {

        return totalCost;

    }

    public SessionStatus getStatus() {

        return status;

    }

    public LocalDateTime getLastChargedAt() {

        return lastChargedAt;

    }

    public void setEndTime(LocalDateTime endTime) {

        this.endTime = endTime;

    }

    public void setTotalCost(BigDecimal totalCost) {

        this.totalCost = totalCost;

    }

    public void setStatus(SessionStatus status) {

        this.status = status;

    }

    public void setLastChargedAt(LocalDateTime lastChargedAt) {

        this.lastChargedAt = lastChargedAt;

    }

}


