
package com.mycompany.databaseproj;

public class employee {

    private final int employeeID;
    private String employeeName;
    private String phoneNumber;
    private String passwordHash;
    private String email;
    private employeePanel.EmployeeRole role;
    private String imagePath;
    private boolean active;

    // Constructor الجديد
    public employee(int employeeID, String employeeName,
            String phoneNumber, String passwordHash,
            String email, employeePanel.EmployeeRole role,
            String imagePath, boolean active) {

        this.employeeID = employeeID;
        this.employeeName = employeeName;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
        this.imagePath = imagePath;
        this.active = active;
    }

    // Constructor القديم للمحافظة على الأكواد السابقة
    public employee(int employeeID, String employeeName,
            String phoneNumber, String passwordHash,
            String email, employeePanel.EmployeeRole role,
            String imagePath) {

        this(employeeID, employeeName, phoneNumber,
                passwordHash, email, role, imagePath, true);
    }

    // Getters

    public int getEmployeeID() {
        return employeeID;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public employeePanel.EmployeeRole getRole() {
        return role;
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isActive() {
        return active;
    }

    // Setters

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(employeePanel.EmployeeRole role) {
        this.role = role;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
