/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author LENOVO
 */
public class DBConnection {
    
     private static final String URL =
     "jdbc:postgresql://ep-plain-grass-bgk4y0k9-pooler.c-9.eu-central-1.aws.neon.tech:5432/neondb?sslmode=require";

    private static final String USER = "neondb_owner";
    private final static String PASSWORD = System.getenv("NEON_DB_PASSWORD");
    
    
    public static Connection getConnection()
    {
        try{
            DriverManager.registerDriver(new org.postgresql.Driver());
            Connection con=DriverManager.getConnection(URL,USER,PASSWORD);
            System.out.println("Database connected successfully!");
            return con;
            
        } catch (SQLException ex) {
            System.getLogger(DBConnection.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return null;
        }
    }
    
}
