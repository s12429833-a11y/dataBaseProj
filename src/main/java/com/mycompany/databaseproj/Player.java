
package com.mycompany.databaseproj;

public class Player {

    private int id;
    private String nickname;
    private String passwordHash;
    private String phoneNum;
    private String email;
    private double balance;
    private String imagePath;
    private boolean active;

    // Constructor الجديد
    public Player(int id, String nickname, String passwordHash,
            String phoneNum, double balance,
            String imagePath, boolean active, String email) {

        this.id = id;
        this.nickname = nickname;
        this.passwordHash = passwordHash;
        this.phoneNum = phoneNum;
        this.balance = balance;
        this.imagePath = imagePath;
        this.active = active;
        this.email = email;
    }

    // Constructor القديم للمحافظة على الأكواد السابقة
    public Player(int id, String nickname, String passwordHash,
            String phoneNum, double balance,
            String imagePath, boolean active) {

        this(id, nickname, passwordHash, phoneNum,
                balance, imagePath, active, null);
    }

    // Getters

    public int getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPhoneNum() {
        return phoneNum;
    }

    public String getEmail() {
        return email;
    }

    public double getBalance() {
        return balance;
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isActive() {
        return active;
    }

    // Setters

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
