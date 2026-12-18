
package com.mycompany.databaseproj;

public class LoginSession {

    public static Player currentPlayer;
    public static employee currentEmployee;
    public static String role;

    public static void clear() {
        currentPlayer = null;
        currentEmployee = null;
        role = null;
    }
}
