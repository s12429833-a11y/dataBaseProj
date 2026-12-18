

package com.mycompany.databaseproj;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Color;
import java.util.ArrayList;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import net.miginfocom.swing.MigLayout;

public class logRegPanel extends javax.swing.JLayeredPane {

    private imagePanel signInPanel, signUpPanel;

    private JLabel signIn, signUp;

    private CustomTextField logNameField;
    private CustomTextField createNameField;
    private CustomTextField Email;
    private CustomTextField phoneNum;

    private CustomPasswordField logPassField;
    private CustomPasswordField createPassField;

    private ModernButton BsignIn, BsignUp;

    private final LoginDAO loginDAO = new LoginDAO();
    private final PlayerDAO playerDAO = new PlayerDAO();

    public logRegPanel() {

        initComponents();
        init();

        signUpPanel.setVisible(true);
        signInPanel.setVisible(false);
    }

    private void init() {

        setLayout(new CardLayout());

        // Sign In Panel
        signInPanel = new imagePanel("/images/coverImage.png");

        signInPanel.setLayout(
                new MigLayout(
                        "wrap",
                        "push[center]push",
                        "push[]25[]10[]10[]25[]push"
                )
        );

        // Sign Up Panel
        signUpPanel = new imagePanel("/images/coverImage.png");

        signUpPanel.setLayout(
                new MigLayout(
                        "wrap",
                        "push[center]push",
                        "200[]15[]10[]10[]10[]20[]"
                )
        );

        add(signInPanel, "signIn");
        add(signUpPanel, "signUp");

        // =========================
        // SIGN IN
        // =========================

        signIn = new JLabel("Sign in to start your adventure!");

        signIn.setFont(new Font("Poppins", Font.BOLD, 22));
        signIn.setForeground(Color.WHITE);

        signInPanel.add(signIn);

        logNameField = new CustomTextField();

        logNameField.setPlaceholder("Nickname / Employee Name");
        logNameField.setIcon("/images/nameIcon.png");

        signInPanel.add(logNameField);

        logPassField = new CustomPasswordField();

        logPassField.setPlaceholder("Password");
        logPassField.setIcon("/images/passwordIcon.png");

        signInPanel.add(logPassField);

        BsignIn = new ModernButton("Sign In");

        BsignIn.setPreferredSize(new Dimension(200, 50));

        BsignIn.addActionListener(e -> performLogin());

        signInPanel.add(BsignIn);

        // =========================
        // SIGN UP
        // =========================

        signUp = new JLabel("Create your account");

        signUp.setFont(new Font("Poppins", Font.BOLD, 22));
        signUp.setForeground(Color.WHITE);

        signUpPanel.add(signUp);

        createNameField = new CustomTextField();

        createNameField.setPlaceholder("Nickname");
        createNameField.setIcon("/images/nameIcon.png");

        signUpPanel.add(createNameField);

        Email = new CustomTextField();

        Email.setPlaceholder("Email");
        Email.setIcon("/images/Email.png");

        signUpPanel.add(Email);

        phoneNum = new CustomTextField();

        phoneNum.setPlaceholder("Phone Number");
        phoneNum.setIcon("/images/Phone.png");

        signUpPanel.add(phoneNum);

        createPassField = new CustomPasswordField();

        createPassField.setPlaceholder("Password");
        createPassField.setIcon("/images/passwordIcon.png");

        signUpPanel.add(createPassField);

        BsignUp = new ModernButton("Sign Up");

        BsignUp.setPreferredSize(new Dimension(200, 50));

        // Sign Up Button Action
        BsignUp.addActionListener(e -> performSignUp());

        signUpPanel.add(BsignUp);
    }

    // =========================
    // LOGIN
    // =========================

    private void performLogin() {

        String username = logNameField.getText().trim();

        char[] passwordChars = logPassField.getPassword();
        String password = new String(passwordChars);

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            boolean success = loginDAO.login(username, password);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Welcome!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

               new mainFrame().setVisible(true);
               

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();

        } finally {

            logPassField.setText("");
        }
    }

    // =========================
    // SIGN UP
    // =========================

    private void performSignUp() {

        String nickname = createNameField.getText().trim();
        String email = Email.getText().trim();
        String phone = phoneNum.getText().trim();

        char[] passwordChars = createPassField.getPassword();
        String password = new String(passwordChars);

        // Check empty fields
        if (nickname.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Check email format
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            // Check if nickname already exists
            ArrayList<Player> existingPlayers =
                    playerDAO.getAllPlayers();

            for (Player p : existingPlayers) {

                if (p.getNickname() != null
                        && p.getNickname().equalsIgnoreCase(nickname)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "This nickname is already taken.",
                            "Nickname Exists",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }
            }

            // Hash password using the same SHA-256 method
            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            // Create new player
            Player newPlayer = new Player(
                    0,
                    nickname,
                    hashedPassword,
                    phone,
                    0.0,
                    null,
                    false,
                    email
            );

            // Save player in PostgreSQL
            int generatedID = playerDAO.addPlayer(newPlayer);

            if (generatedID > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Your account has been created successfully!",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Clear Sign Up fields
                createNameField.setText("");
                Email.setText("");
                phoneNum.setText("");
                createPassField.setText("");

                // Move to Sign In
                logNameField.setText(nickname);
                logPassField.setText("");

                showRegister(false);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not create your account.",
                        "Registration Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Registration Error:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();

        } finally {

            createPassField.setText("");
        }
    }

    // =========================
    // SWITCH BETWEEN PANELS
    // =========================

    void showRegister(boolean login) {

        if (!login) {

            signInPanel.setVisible(true);
            signUpPanel.setVisible(false);

        } else {

            signInPanel.setVisible(false);
            signUpPanel.setVisible(true);
        }
    }




    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

   

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
