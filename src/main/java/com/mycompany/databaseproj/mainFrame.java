

package com.mycompany.databaseproj;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class mainFrame extends javax.swing.JFrame {

    private ArrayList<Player> players = new ArrayList<>();

    private final sideBar sidebar;

    private playerPanel2 playerpanel;
    private playerPanel2 Adminplayerpanel;

    private JPanel pages;
    private CardLayout layout;

    private String role;

    private gameInfo gameInfoPanel;
    private WalletManager walletManager;

    private Player currentPlayer;
    private employee currentEmployee;

    private boolean isPlayer;
    private boolean isEmployee;

    private PlayersWalletsPanel walletPanel;
    private OrdersPanel playerOrders;
    private ComputersPanel computerPanel;
    
    private SessionManager sessionmanager;
    private ScheduledExecutorService sessionChargeExecutor;
    
    private  DashboardPanel empDash;
    private  DashboardPanel Dash;
    

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(mainFrame.class.getName());

    // Constructor
    public mainFrame() {
        this(LoginSession.currentPlayer, LoginSession.currentEmployee);
    }

    // Constructor receives logged-in account
    public mainFrame(Player loggedInPlayer, employee loggedInEmployee) {

        initComponents();
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        // Save logged-in account
        currentPlayer = loggedInPlayer;
        currentEmployee = loggedInEmployee;

        // Check login
        if (currentPlayer == null && currentEmployee == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No logged-in account was found.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );

            dispose();
            throw new IllegalStateException("No logged-in account.");
        }

        // Determine account type
        isPlayer = currentPlayer != null;
        isEmployee = !isPlayer;

        if (isPlayer) {
            role = "PLAYER";
        } else {
            role = currentEmployee.getRole().name();
        }

        // Load players from database
        loadPlayersFromDatabase();

        // Main pages
        pages = new JPanel();
        layout = new CardLayout();
        pages.setLayout(layout);

        sidebar = new sideBar(role);
        walletManager = new WalletManager();
        sessionmanager =
                new SessionManager(walletManager);

         if (isEmployee){
       empDash=new DashboardPanel(true,walletManager,sessionmanager,currentPlayer);
        pages.add(empDash,"empDash");
         }
         else
         {
        Dash=new DashboardPanel(false,walletManager,sessionmanager,currentPlayer);
        pages.add(Dash,"Dash");
         }
        
        
        // Profile
        if (isPlayer) {

            ProfilePanel playerProfile =
                    new ProfilePanel(currentPlayer);

            pages.add(playerProfile, "playerProfile");

        } else {

            ProfilePanel empProfile =
                    new ProfilePanel(currentEmployee);

            pages.add(empProfile, "empProfile");
        }

        // Players panels
        playerpanel = new playerPanel2(false, players);
        pages.add(playerpanel, "player");

        Adminplayerpanel = new playerPanel2(true, players);
        pages.add(Adminplayerpanel, "Adminplayer");

       

        walletPanel = new PlayersWalletsPanel(
                players,
                walletManager
        );

        pages.add(walletPanel, "Wallet");

        // Games
        // Create only the correct GamesPanel for the logged-in account
        if (isEmployee) {

            GamesPanel adminGamepanel = new GamesPanel(true);

            pages.add(adminGamepanel, "adminGames");

        } else {

            GamesPanel playerGamepanel = new GamesPanel(
                    false,
                    currentPlayer.getId()
            );

            pages.add(playerGamepanel, "Games");
        }

        // Employees
        employeePanel adminEmpPanel = new employeePanel(true);
        pages.add(adminEmpPanel, "adminEmp");

        employeePanel EmpPanel = new employeePanel(false);
        pages.add(EmpPanel, "Emp");

       
        
        
        
        
        
        // Computers
      
        computerPanel = new ComputersPanel(
                walletManager,
                sessionmanager
        );

        pages.add(computerPanel, "computers");
        
        
        
        // Orders
        ArrayList<Order> orders = new ArrayList<>();

        int loggedInPlayerId =
                currentPlayer != null
                        ? currentPlayer.getId()
                        : -1;

        // Menu
        MenuPanel adminMenu = new MenuPanel(
                true,
                walletManager,
                loggedInPlayerId,
                orders
        );

        MenuPanel menu = new MenuPanel(
                false,
                walletManager,
                loggedInPlayerId,
                orders
        );

        pages.add(adminMenu, "adminMenu");
        pages.add(menu, "Menu");

        // Player orders
        playerOrders = new OrdersPanel(
                true,
                orders,
                loggedInPlayerId
        );

        // Employee orders
        OrdersPanel employeeOrders = new OrdersPanel(
                false,
                orders,
                loggedInPlayerId
        );

        pages.add(playerOrders, "playerOrders");
        pages.add(employeeOrders, "employeeOrders");

        // Main layout
        getContentPane().setLayout(new BorderLayout());

        getContentPane().add(sidebar, BorderLayout.WEST);
        getContentPane().add(pages, BorderLayout.CENTER);

        sidebar.setPreferredSize(
                new java.awt.Dimension(300, 700)
        );

        pack();
        setLocationRelativeTo(null);

        // Sidebar events
        sidebar.addEvent(e -> {

            String command = e.getActionCommand();

            if (command.equals("Players")) {

                if (isEmployee) {
                    refreshPlayerPanel();
                    layout.show(pages, "Adminplayer");
                    
                } else {
                    layout.show(pages, "player");
                }

            } else if (command.equals("Games")) {

                if (isEmployee) {
                    layout.show(pages, "adminGames");
                } else {
                    layout.show(pages, "Games");
                }

            } else if (command.equals("Employees")) {

                if (isEmployee) {
                    layout.show(pages, "adminEmp");
                } else {
                    layout.show(pages, "Emp");
                }

            } else if (command.equals("Menu Items")) {

                if (isEmployee) {
                    layout.show(pages, "adminMenu");
                } else {
                    layout.show(pages, "Menu");
                }

            } else if (command.equals("Players Wallets")) {

                if (isEmployee) {
                    refreshWalletPanel();
                    layout.show(pages, "Wallet");
                }

            } else if (command.equals("Orders")) {

                if (isPlayer) {
                    layout.show(pages, "playerOrders");
                } else {
                    layout.show(pages, "employeeOrders");
                }
                refreshOrdersPanel();

            } else if (command.equals("My profile")) {

                if (isPlayer) {
                    layout.show(pages, "playerProfile");
                } else {
                    layout.show(pages, "empProfile");
                }

            } else if (command.equals("Computers")) {

                layout.show(pages, "computers");
            }
            else if(command.equals("Dashboard")) {

                if (isEmployee) {
                    empDash.refreshDashboard();
                    layout.show(pages, "empDash");
                    
                }
                else {
                    Dash.refreshDashboard();
                    layout.show(pages, "Dash");
                
                }
            }
            
            

        });
        
        
        startSessionCharging();
        
        addWindowListener(new java.awt.event.WindowAdapter() {

    @Override
    public void windowClosed(java.awt.event.WindowEvent e) {
        stopSessionCharging();
    }

});
    }

   private void stopSessionCharging() {

    if (sessionChargeExecutor != null) {

        sessionChargeExecutor.shutdownNow();

        sessionChargeExecutor = null;
    }
} 
    
private void startSessionCharging() {

    // Prevent creating more than one timer
    if (sessionChargeExecutor != null
            && !sessionChargeExecutor.isShutdown()) {
        return;
    }

    sessionChargeExecutor =
            Executors.newSingleThreadScheduledExecutor();

    // Check active sessions every 60 seconds
    sessionChargeExecutor.scheduleAtFixedRate(() -> {

        try {

            ArrayList<Session> sessions =
                    sessionmanager.getSessions();

            boolean refreshNeeded = false;

            for (Session session : sessions) {

                if (session.getStatus() != SessionStatus.ACTIVE) {
                    continue;
                }

                String result =
                        sessionmanager.updateCharge(
                                session.getSessionId()
                        );

                if ("UPDATED".equals(result)) {
                    refreshNeeded = true;
                }

                else if ("WARNING".equals(result)) {

                    refreshNeeded = true;

                    SwingUtilities.invokeLater(() -> {

                        JOptionPane.showMessageDialog(
                                this,
                                "Player #" + session.getPlayerId()
                                + " has 15 minutes or less remaining balance.",
                                "Low Balance Warning",
                                JOptionPane.WARNING_MESSAGE
                        );

                    });
                }

                else if ("STOPPED".equals(result)) {

                    refreshNeeded = true;

                    SwingUtilities.invokeLater(() -> {

                        JOptionPane.showMessageDialog(
                                this,
                                "Gaming session #" + session.getSessionId()
                                + " stopped because the player's balance "
                                + "is insufficient.",
                                "Session Stopped",
                                JOptionPane.WARNING_MESSAGE
                        );

                    });
                }

                else if ("ERROR".equals(result)) {

                    System.err.println(
                            "Could not charge session #"
                            + session.getSessionId()
                    );
                }
            }

            // Refresh Swing panels after database updates
            if (refreshNeeded) {

                SwingUtilities.invokeLater(() -> {

                    refreshBalanceRelatedPanels();

                    if (computerPanel != null) {
                        computerPanel.refreshComputers();
                    }

                });
            }

        } catch (Exception ex) {

            System.err.println(
                    "Session charging error: " + ex.getMessage()
            );

            ex.printStackTrace();
        }

    }, 60, 60, TimeUnit.SECONDS);
}

    
    
    private void loadPlayersFromDatabase() {

        try {

            PlayerDAO playerDAO = new PlayerDAO();

            players = playerDAO.getAllPlayers();

            // Make sure logged-in player exists in list
            if (currentPlayer != null) {

                boolean found = false;

                for (Player p : players) {

                    if (p.getId() == currentPlayer.getId()) {
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    players.add(currentPlayer);
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load players from database:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();

            if (players == null) {
                players = new ArrayList<>();
            }
        }
    }

    public static void main(String args[]) {

        try {

            for (javax.swing.UIManager.LookAndFeelInfo info
                    : javax.swing.UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {

                    javax.swing.UIManager.setLookAndFeel(
                            info.getClassName()
                    );

                    break;
                }
            }

        } catch (ReflectiveOperationException
                | javax.swing.UnsupportedLookAndFeelException ex) {

            logger.log(
                    java.util.logging.Level.SEVERE,
                    null,
                    ex
            );
        }

        java.awt.EventQueue.invokeLater(() -> {
            new DataBaseProj().setVisible(true);
        });
    }

    public void showGameInfo(Game game) {

        gameInfoPanel = new gameInfo(game);

        pages.add(gameInfoPanel, "gameInfo");

        layout.show(pages, "gameInfo");

        pages.revalidate();
        pages.repaint();
    }

    void refreshWalletPanel() {

        if (walletPanel != null) {
            walletPanel.refreshPlayers();
        }
    }

    void refreshPlayerPanel() {

        if (Adminplayerpanel != null) {
            Adminplayerpanel.refreshPlayers();
        }
    }

    void refreshOrdersPanel() {

        if (playerOrders != null) {
            playerOrders.refreshOrders();
        }
    }

    public void refreshBalanceRelatedPanels() {

        if (walletPanel != null) {
            walletPanel.refreshPlayers();
        }

        if (Adminplayerpanel != null) {
            Adminplayerpanel.refreshPlayers();
        }

        if (playerpanel != null) {
            playerpanel.refreshPlayers();
        }
    }


  
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    void showGamesPanel() {
        layout.show(pages,"Games");
    }

    void showMenuPanel() {
        layout.show(pages,"Menu");
    }
    
    
    void logout() {

    try {

        if (isPlayer && currentPlayer != null) {

            int playerId = currentPlayer.getId();

            // End all active gaming sessions directly in PostgreSQL
            GamingSessionDAO sessionDAO = new GamingSessionDAO();

            sessionDAO.endAllActiveSessions(playerId);

            // Set player inactive in PostgreSQL
            PlayerDAO playerDAO = new PlayerDAO();

            currentPlayer.setActive(false);
            playerDAO.updatePlayer(currentPlayer);
        }

        // Close main frame
        dispose();

    } catch (Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                "Logout failed:\n" + ex.getMessage(),
                "Logout Error",
                JOptionPane.ERROR_MESSAGE
        );

        ex.printStackTrace();
    }
}

  
    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
