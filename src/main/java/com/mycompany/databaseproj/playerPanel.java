/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.databaseproj;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author LENOVO
 */
public class playerPanel extends javax.swing.JPanel {

    /**
     * Creates new form playerPanel
     */
    public playerPanel() {

        // Main Panel
       setLayout(new MigLayout(
        "insets 25, fillx, top",
        "[grow]",
        "[]"
       ));

        setBackground(new Color(15, 19, 43));

        JPanel header = new JPanel(

                new MigLayout(

                        "insets 0, fillx",

                        "[grow][]",

                        "[]"

                )

        );

        header.setOpaque(false);

        JLabel title = new JLabel("<html>Players<br>Management</html>");

        title.setFont(

                new Font("Poppins", Font.BOLD, 30)

        );

        title.setForeground(Color.WHITE);

        JLabel subTitle = new JLabel(
                "Manage your gaming community"
        );

        subTitle.setFont(

                new Font("Poppins", Font.PLAIN, 13)

        );

        subTitle.setForeground(

                new Color(170, 170, 195)

        );

       
        JPanel textPanel = new JPanel(

                new MigLayout(
                        "insets 0, wrap 1",
                        "[left]",
                        "[]2[]"
                )

        );

        textPanel.setOpaque(false);

        textPanel.add(title);

        textPanel.add(subTitle);

       JButton addPlayer = new JButton("+ Add Player");

addPlayer.setFont(new Font("Poppins", Font.BOLD, 20));
addPlayer.setForeground(new Color(170, 140, 225));

addPlayer.setOpaque(false);
addPlayer.setContentAreaFilled(false);
addPlayer.setBorderPainted(false);
addPlayer.setFocusPainted(false);

addPlayer.setCursor(
        new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
);

addPlayer.setPreferredSize(new Dimension(130, 45));

// Hover Effect
addPlayer.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseEntered(java.awt.event.MouseEvent e) {
        addPlayer.setForeground(new Color(205, 180, 250));
    }

    @Override
    public void mouseExited(java.awt.event.MouseEvent e) {
        addPlayer.setForeground(new Color(170, 140, 225));
    }
});

header.add(textPanel, "growx");
header.add(addPlayer, "right, top");

       

        add(header, "growx, wrap");
        
        JPanel cardsPanel = new JPanel(new MigLayout(
        "insets 0, fillx, gap 14",
        "[grow,fill][grow,fill][grow,fill]",
        "[]"));

        cardsPanel.setOpaque(false);
        
        JPanel totalPlayers =createCard("248","Total Players","/images/users.png");
        JPanel activePlayers=createCard("18","Active Now","/images/gamepad.png");
        JPanel totalBalance= createCard("$620","Total Balance","/images/wallet.png");
        
        cardsPanel.add(totalPlayers, "growx, h 155!");
        cardsPanel.add(activePlayers, "growx, h 155!");
        cardsPanel.add(totalBalance, "growx, h 155!");

         add(cardsPanel, "growx, wrap");
   
         
        JPanel searchPanel = new JPanel(
        new MigLayout(
                "insets 0, fillx",
                "[grow]",
                "[]"
        )
        );

       searchPanel.setOpaque(false);


       CustomTextField searchField = new CustomTextField();

     searchField.setPlaceholder("Search players...");
     searchField.setIcon("/images/searchIcon.png");


      searchPanel.add(searchField, "growx, h 55!");
      add(searchPanel, "growx, gaptop 20, wrap");
      

     JPanel playersGrid = new JPanel(new MigLayout(
        "insets 0, fillx, gap 14",
        "[grow,fill][grow,fill]",
        "[]"
    ));

    playersGrid.setOpaque(false);


     playersGrid.add(
        createPlayerCard("Shadow", "001", "$25.00", true, "SH","/characters/black_sunglasses_guy.png"),
        "growx, h 230!"
      );

playersGrid.add(
        createPlayerCard("Dragon", "002", "$12.50", false, "DR",""),
        "growx, h 230!"
);

playersGrid.add(
        createPlayerCard("Nova", "003", "$40.00", true, "NV","/characters/cyan_girl.png"),
        "growx, h 230!, wrap"
);

playersGrid.add(
        createPlayerCard("Sniper", "004", "$8.00", false, "SN","/characters/red_hoodie_guy.png"),
        "growx, h 230!"
);

add(playersGrid, "growx, gaptop 20, wrap");
      
      
      

    }
    
    
    
private JPanel createPlayerCard(
        String name,
        String playerID,
        String balance,
        boolean active,
        String initial,
        String imagePath) {

    JPanel card = new JPanel(
            new MigLayout(
                    "insets 15, fillx, wrap 1",
                    "[grow]",
                    "[]10[]10[]push[]"
            )
    ) {
        @Override
        protected void paintComponent(Graphics g) {

            java.awt.Graphics2D g2 =
                    (java.awt.Graphics2D) g.create();

            g2.setRenderingHint(
                    java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(35, 42, 78));

            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(),
                    22, 22
            );

            g2.dispose();
        }
    };

    card.setOpaque(false);

    // Header
    JPanel header = new JPanel(new MigLayout(
            "insets 0, fillx",
            "[52!][grow][]",
            "[]"
    ));

    header.setOpaque(false);

    // Avatar
    JLabel avatar = new JLabel() {
        @Override
        protected void paintComponent(Graphics g) {

            if (getIcon() == null) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                // Outer circle
                g2.setColor(new Color(155, 125, 220));
                g2.fillOval(0, 0, getWidth(), getHeight());

                // Inner circle
                g2.setColor(new Color(105, 65, 180));
                g2.fillOval(
                        3, 3,
                        getWidth() - 6,
                        getHeight() - 6
                );

                g2.dispose();
            }

            super.paintComponent(g);
        }
    };

    avatar.setPreferredSize(new Dimension(52, 52));
    avatar.setHorizontalAlignment(JLabel.CENTER);
    avatar.setForeground(Color.WHITE);
    avatar.setFont(new Font("Poppins", Font.BOLD, 16));

    URL imageURL = null;

    if (imagePath != null && !imagePath.isBlank()) {
        imageURL = getClass().getResource(imagePath);
    }

    if (imageURL != null) {

        ImageIcon original = new ImageIcon(imageURL);

        Image scaled = original.getImage().getScaledInstance(
                52, 52,
                Image.SCALE_SMOOTH
        );

        avatar.setIcon(new ImageIcon(scaled));

    } else {
        avatar.setText(initial);
    }

    // Player Information
    JPanel playerInfo = new JPanel(new MigLayout(
            "insets 0, wrap 1",
            "[left]",
            "[]2[]"
    ));

    playerInfo.setOpaque(false);

    JLabel playerName = new JLabel(name);
    playerName.setFont(new Font("Poppins", Font.BOLD, 17));
    playerName.setForeground(Color.WHITE);

    // Status Panel
    JPanel statusPanel = new JPanel(new MigLayout(
            "insets 0, gap 5",
            "[]5[]",
            "[]"
    ));

    statusPanel.setOpaque(false);

    JLabel statusDot = new JLabel() {
        @Override
        protected void paintComponent(Graphics g) {

            java.awt.Graphics2D g2 =
                    (java.awt.Graphics2D) g.create();

            g2.setRenderingHint(
                    java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(active
                    ? new Color(75, 215, 165)
                    : new Color(135, 143, 165));

            g2.fillOval(0, 0, 9, 9);

            g2.dispose();
        }
    };

    statusDot.setPreferredSize(new Dimension(9, 9));

    JLabel statusText = new JLabel(
            active ? "Active" : "Offline"
    );

    statusText.setFont(new Font("Poppins", Font.PLAIN, 12));

    statusText.setForeground(active
            ? new Color(89, 214, 184)
            : new Color(174, 183, 220));

    statusPanel.add(statusDot, "w 9!, h 9!");
    statusPanel.add(statusText);

    playerInfo.add(playerName);
    playerInfo.add(statusPanel);

    // More Options
    JLabel more = new JLabel("•••");
    more.setFont(new Font("Poppins", Font.BOLD, 16));
    more.setForeground(new Color(174, 183, 220));

    header.add(avatar);
    header.add(playerInfo, "growx");
    header.add(more, "right, top");

    card.add(header, "growx, wrap");

    // Separator
    JSeparator separator = new JSeparator();
    separator.setForeground(new Color(75, 88, 125));

    card.add(separator, "growx, h 1!, wrap");

    // Player ID
    JLabel idLabel = new JLabel("PLAYER ID: " + playerID);
    idLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
    idLabel.setForeground(new Color(174, 183, 220));

    card.add(idLabel, "right, wrap");

    // Balance Panel
    JPanel balancePanel = new JPanel(new MigLayout(
            "insets 0, fillx",
            "[grow][]",
            "[]"
    ));

    balancePanel.setOpaque(false);

    JLabel balanceValue = new JLabel(balance);
    balanceValue.setFont(new Font("Poppins", Font.BOLD, 22));
    balanceValue.setForeground(new Color(88, 197, 232));

    JLabel balanceText = new JLabel("Balance");
    balanceText.setFont(new Font("Poppins", Font.PLAIN, 12));
    balanceText.setForeground(new Color(174, 183, 220));

    balancePanel.add(balanceValue);
    balancePanel.add(balanceText, "right");

    card.add(balancePanel, "growx, wrap");

    // Buttons
    JPanel buttonsPanel = new JPanel(new MigLayout(
            "insets 0, fillx, gap 7",
            "[grow,fill][grow,fill]",
            "[]"
    ));

    buttonsPanel.setOpaque(false);

    GameSideButton detailsButton =
            new GameSideButton("Details", "");

    GameSideButton editButton =
            new GameSideButton("Edit", "");

    buttonsPanel.add(detailsButton, "growx, h 42!");
    buttonsPanel.add(editButton, "growx, h 42!");

    detailsButton.setButtonColors(
            new Color(48, 35, 79),
            new Color(76, 55, 120)
    );

    detailsButton.setBorderColors(
            new Color(145, 105, 220),
            new Color(185, 155, 245)
    );

    editButton.setButtonColors(
            new Color(42, 57, 82),
            new Color(59, 78, 110)
    );

    editButton.setBorderColors(
            new Color(91, 113, 151),
            new Color(130, 153, 190)
    );

    detailsButton.setFont(new Font("Poppins", Font.BOLD, 12));
    editButton.setFont(new Font("Poppins", Font.BOLD, 12));

    detailsButton.setForeground(Color.WHITE);
    editButton.setForeground(Color.WHITE);

    detailsButton.setPreferredSize(new Dimension(100, 42));
    editButton.setPreferredSize(new Dimension(100, 42));

    card.add(buttonsPanel, "growx");

    return card;
}

    private JPanel createCard(String value, String description, String imagePath) {

    JPanel card = new JPanel(
            new MigLayout(
                    "insets 16, fill, wrap 1",
                    "[grow]",
                    "[]push[]2[]"
            )
    ) {
        @Override
        protected void paintComponent(java.awt.Graphics g) {

            java.awt.Graphics2D g2 =
                    (java.awt.Graphics2D) g.create();

            g2.setRenderingHint(
                    java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(35, 42, 78));

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    22, 22
            );

            g2.dispose();
        }
    };

    card.setOpaque(false);

   
    JLabel icon = new JLabel();

    java.net.URL imageURL = getClass().getResource(imagePath);

    if (imageURL != null) {

        javax.swing.ImageIcon original =
                new javax.swing.ImageIcon(imageURL);

        java.awt.Image scaled = original.getImage()
                .getScaledInstance(
                        25, 25,
                        java.awt.Image.SCALE_SMOOTH
                );

        icon.setIcon(new javax.swing.ImageIcon(scaled));
    }

  
    JLabel valueLabel = new JLabel(value);

    valueLabel.setFont(
            new Font("Poppins", Font.BOLD, 30)
    );

    valueLabel.setForeground(Color.WHITE);

   
    JLabel descriptionLabel = new JLabel(description);

    descriptionLabel.setFont(
            new Font("Poppins", Font.PLAIN, 13)
    );

    descriptionLabel.setForeground(
            new Color(174, 183, 220)
    );

    card.add(icon, "right");
    card.add(valueLabel, "right");
    card.add(descriptionLabel, "right");

    return card;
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

    public class Player {

    private int id;
    private String nickname;
    private String passwordHash;
    private String phoneNum;
    private double balance;
    private String imagePath;
    private boolean active;

    public Player(int id, String nickname, String passwordHash,
                  String phoneNum, double balance,
                  String imagePath, boolean active) {

        this.id = id;
        this.nickname = nickname;
        this.passwordHash = passwordHash;
        this.phoneNum = phoneNum;
        this.balance = balance;
        this.imagePath = imagePath;
        this.active = active;
    }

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

    public double getBalance() {
        return balance;
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isActive() {
        return active;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}