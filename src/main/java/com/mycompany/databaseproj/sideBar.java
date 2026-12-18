
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionListener;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import net.miginfocom.swing.MigLayout;


public class sideBar extends imagePanel {
    public String role;
    public JLabel GC,line1;
    public MigLayout layout;
    public ActionListener event;
    
 
    
    
    public sideBar(String role) {
        super("/images/sideBarImage.jpeg");
        this.role=role;
        init();
    }
    private void init()
{
    layout = new MigLayout(
    "wrap 1, insets 130 10 10 10, gapx 0, gapy 10",
    "[grow]",
    ""
);

    setLayout(layout);

    GC = new JLabel("GAME CAFÉ");
    GC.setFont(new Font("Poppins", Font.BOLD, 20));
    GC.setForeground(Color.WHITE);
    add(GC, "center, gapbottom 8");

    line1 = new JLabel("PLAY  •  EAT  •  ENJOY");
    line1.setForeground(new Color(170, 170, 195));
    line1.setFont(new Font("Poppins", Font.BOLD, 12));
    add(line1, "center, gapbottom 20");

    addMenuItem();
}
    
    public void addMenuItem()
    {  
        ButtonGroup buttonGroup = new javax.swing.ButtonGroup();

        switch (role) {
            case "ADMIN" -> {
                buttonGroup.add(addButton("Dashboard","/images/dashboard.png"));
                buttonGroup.add(addButton("My profile","/images/profile.png"));
                buttonGroup.add(addButton("Players","/images/players.png"));
                buttonGroup.add(addButton("Employees","/images/employees.png"));
                buttonGroup.add(addButton("Games","/images/games.png"));
                buttonGroup.add(addButton("Players Wallets","/images/total_balance.png"));
                buttonGroup.add(addButton("Computers","/images/computers.png"));
                buttonGroup.add(addButton("Menu Items","/images/menu.png"));
                buttonGroup.add(addButton("Orders","/images/orders.png"));
            }
            case "CASHIER" -> {
                buttonGroup.add( addButton("Dashboard","/images/coverImage.png"));
                 buttonGroup.add(addButton("Players","/images/players.png"));
                 buttonGroup.add(addButton("Computers","/images/computers.png"));
                 buttonGroup.add(addButton("Players Wallets","/images/total_balance.png"));
            }
            case "CHEF" -> {
                buttonGroup.add( addButton("Dashboard","/images/Email.png"));
                buttonGroup.add( addButton("Menu Items","/images/menu.png"));
                 buttonGroup.add(addButton("Orders","/images/orders.png"));
            }
            default -> {
                 buttonGroup.add(addButton("Dashboard","/images/homeIcon.png"));
                buttonGroup.add( addButton("My profile","/images/profile.png"));
                buttonGroup.add( addButton("Games","/images/games.png"));
                 buttonGroup.add(addButton("Employees","/images/employees.png"));
                 buttonGroup.add(addButton("Players","/images/players.png"));
                buttonGroup.add( addButton("Menu Items","/images/menu.png"));
                 buttonGroup.add(addButton("Orders","/images/orders.png"));
            }
        }
        // Logout Button
JButton logoutButton = new JButton("Log Out");

ImageIcon originalIcon = new ImageIcon(
        getClass().getResource("/images/logout.png")
);

Image smallImage = originalIcon.getImage().getScaledInstance(
        20, 20, Image.SCALE_SMOOTH
);

logoutButton.setIcon(new ImageIcon(smallImage));

logoutButton.setFont(new Font("Poppins", Font.BOLD, 18));
logoutButton.setForeground(Color.white);

logoutButton.setOpaque(false);
logoutButton.setContentAreaFilled(false);
logoutButton.setBorderPainted(false);
logoutButton.setFocusPainted(false);

logoutButton.setCursor(
        new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
);

logoutButton.setHorizontalAlignment(JButton.CENTER);
logoutButton.setIconTextGap(12);

logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseEntered(java.awt.event.MouseEvent e) {
        logoutButton.setForeground(new Color(205, 180, 250));
    }

    @Override
    public void mouseExited(java.awt.event.MouseEvent e) {
        logoutButton.setForeground(Color.white);
    }
});

    logoutButton.addActionListener(e -> {

    int confirm = JOptionPane.showConfirmDialog(
            null,
            "Thanks for being part of GameCafe. Until we meet again, keep gaming! 💜\nAre you sure you want to log out?",
            "Goodbye!",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
    );

    if (confirm == JOptionPane.YES_OPTION) {

        java.awt.Window window =
                javax.swing.SwingUtilities
                        .getWindowAncestor(this);

        if (window instanceof mainFrame) {
            ((mainFrame) window).logout();
        }
    }
});


add(logoutButton, "center, w 270!, h 45!, gaptop 25");
        
    }
    
    
    public GameSideButton addButton(String buttonName,String imagePath)
    {
        GameSideButton tmp=new GameSideButton(buttonName,imagePath);
        tmp.setActionCommand(buttonName);
        if (event!=null)
        {
            tmp.addActionListener(event);
        }
       add(tmp, "center, w 270!, h 45!");
        return tmp;
    }
    
    public void addEvent(ActionListener event)
    {
        this.event=event;
           for (java.awt.Component component : getComponents()) {

            if (component instanceof GameSideButton) {
                ((GameSideButton) component).addActionListener(event);
            }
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
