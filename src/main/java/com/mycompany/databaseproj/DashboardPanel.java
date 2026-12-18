
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import net.miginfocom.swing.MigLayout;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.swing.JRViewer;

public class DashboardPanel extends javax.swing.JPanel {

    private final Color background = new Color(15, 18, 43);
    private final Color cardColor = new Color(39, 44, 76);
    private final Color muted = new Color(170, 170, 195);
    private final Color lightPurple = new Color(215, 195, 245);

    private boolean isAdmin;

    private int activeSessions;
    private int availablePCs;
    private int totalPCs;
    private int preparingOrders;

    private BigDecimal todayRevenue = BigDecimal.ZERO;

    private ArrayList<Order> orders = new ArrayList<>();
    private ArrayList<Transaction> transactions = new ArrayList<>();
    private ArrayList<Computer> computers = new ArrayList<>();
    private ArrayList<Game> games = new ArrayList<>();

    private final WalletManager walletManager;
    private final SessionManager sessionManager;

    private final ComputerDAO computerDAO = new ComputerDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final WalletDAO walletDAO = new WalletDAO();
    private final GameDAO gameDAO = new GameDAO();
    private final PlayerDAO playerDAO = new PlayerDAO();

    private Player player;

    public DashboardPanel(
            boolean isAdmin,
            WalletManager walletManager,
            SessionManager sessionManager,
            Player player) {

        initComponents();

        this.isAdmin = isAdmin;
        this.walletManager = walletManager;
        this.sessionManager = sessionManager;
        this.player = player;

        setBackground(background);

        try {
            loadDashboardData();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        buildDashboard();
    }

    // =========================================================
    // BUILD DASHBOARD
    // =========================================================

   
private void buildDashboard() {

    removeAll();

    setLayout(new MigLayout(
            "fillx, insets 10 20 20 20, wrap 1, gapy 0",
            "[grow, fill]",
            "[]"
    ));

    setBackground(background);

    if (isAdmin) {

        add(
                createAdminDashboardHeader(),
                "growx, top"
        );

        add(
                createDashboardStatsPanel(
                        activeSessions,
                        availablePCs,
                        totalPCs,
                        preparingOrders,
                        todayRevenue
                ),
                "growx, gaptop 14, top"
        );

        add(
                createDashboardOverviewHeader(),
                "growx, gaptop 14, top"
        );

        add(
                createDashboardOverviewPanels(
                        orders,
                        computers,
                        sessionManager,
                        walletManager
                ),
                "growx, gaptop 10, top"
        );

    } else {

        add(
                createPlayerDashboardHeader(player),
                "growx, top"
        );

        add(
                createQuickAccessPanel(),
                "growx, gaptop 12, top"
        );

        add(
                createPopularGamesPanel(games),
                "growx, gaptop 14, top"
        );
    }

    revalidate();
    repaint();
}


    // =========================================================
    // REFRESH DASHBOARD
    // =========================================================

    public void refreshDashboard() {

        try {

            // Refresh the player's latest information from database.
            if (!isAdmin && player != null) {

                Player updatedPlayer =
                        playerDAO.getPlayerById(player.getId());

                if (updatedPlayer != null) {
                    player = updatedPlayer;
                }
            }

            // Reload dashboard information.
            loadDashboardData();

            // Swing components must be updated on the EDT.
            if (SwingUtilities.isEventDispatchThread()) {

                buildDashboard();

            } else {

                SwingUtilities.invokeLater(
                        this::buildDashboard
                );
            }

        } catch (SQLException ex) {

            ex.printStackTrace();
        }
    }

    // =========================================================
    // DATABASE LOADING
    // =========================================================

    private void loadDashboardData() throws SQLException {

        games = gameDAO.getAllGames();
        computers = computerDAO.getAllComputers();

        if (games == null) {
            games = new ArrayList<>();
        }

        if (computers == null) {
            computers = new ArrayList<>();
        }

        if (!isAdmin) {
            return;
        }

        ArrayList<MenuItem> menuItems =
                menuItemDAO.getAllMenuItems();

        if (menuItems == null) {
            menuItems = new ArrayList<>();
        }

        orders = orderDAO.getAllOrders(menuItems);

        if (orders == null) {
            orders = new ArrayList<>();
        }

        try {

            transactions = walletDAO.getAllTransactions();

            if (transactions == null) {
                transactions = new ArrayList<>();
            }

        } catch (SQLException ex) {

            ex.printStackTrace();
            transactions = new ArrayList<>();
        }

        calculateDashboardStatistics();
    }

    private void calculateDashboardStatistics() {

        activeSessions = 0;
        availablePCs = 0;
        totalPCs = computers.size();
        preparingOrders = 0;
        todayRevenue = BigDecimal.ZERO;

        if (sessionManager != null) {

            ArrayList<Session> sessions =
                    sessionManager.getSessions();

            if (sessions != null) {

                for (Session session : sessions) {

                    if (session != null
                            && session.getStatus() == SessionStatus.ACTIVE) {

                        activeSessions++;
                    }
                }
            }
        }

        for (Computer computer : computers) {

            if (computer == null || computer.getStatus() == null) {
                continue;
            }

            if (computer.getStatus().name()
                    .equalsIgnoreCase("AVAILABLE")) {

                availablePCs++;
            }
        }

        Set<Integer> preparingOrderIds = new HashSet<>();

        for (Order order : orders) {

            if (order == null || order.getOrderId() == null) {
                continue;
            }

            if ("PREPARING".equalsIgnoreCase(order.getStatus())) {
                preparingOrderIds.add(order.getOrderId());
            }
        }

        preparingOrders = preparingOrderIds.size();

        BigDecimal[] weeklyRevenue =
                calculateWeeklyRevenue(transactions);

        todayRevenue = weeklyRevenue[6];
    }

    // =========================================================
    // ADMIN DASHBOARD HEADER
    // =========================================================

    private JPanel createAdminDashboardHeader() {

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 0",
                "[grow, fill]",
                "[]10[]3[]"
        ));

        header.setOpaque(false);

        JLabel sectionLabel = new JLabel("GAMECAFE / ADMIN");
        sectionLabel.setFont(new Font("Poppins", Font.BOLD, 14));
        sectionLabel.setForeground(new Color(215, 195, 245));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Poppins", Font.BOLD, 34));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Welcome back. Here's what's happening today."
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 16));
        subtitle.setForeground(muted);

        header.add(sectionLabel);
        header.add(title);
        header.add(subtitle);

        return header;
    }

    // =========================================================
    // ADMIN STATISTICS
    // =========================================================

    private JPanel createStatCard(
            String titleText,
            String valueText,
            String noteText,
            Color valueColor) {

        JPanel card = new JPanel(new MigLayout(
                "insets 18, fillx, wrap 1",
                "[grow, fill]",
                "[]push[]"
        )) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(cardColor);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        22, 22
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Poppins", Font.PLAIN, 13));
        title.setForeground(muted);

        card.add(title, "left, wrap");

        JPanel valueRow = new JPanel(
                new java.awt.FlowLayout(
                        java.awt.FlowLayout.LEFT, 6, 0
                )
        );

        valueRow.setOpaque(false);

        JLabel value = new JLabel(valueText);
        value.setFont(new Font("Poppins", Font.BOLD, 25));
        value.setForeground(valueColor);

        valueRow.add(value);

        if (noteText != null && !noteText.isBlank()) {

            JLabel note = new JLabel(noteText);
            note.setFont(new Font("Poppins", Font.PLAIN, 12));
            note.setForeground(new Color(40, 205, 135));

            valueRow.add(note);
        }

        card.add(valueRow, "growx, bottom");

        return card;
    }

    private JPanel createDashboardStatsPanel(
            int activeSessions,
            int availablePCs,
            int totalPCs,
            int preparingOrders,
            BigDecimal todayRevenue) {

        JPanel statsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 14",
                "[grow, fill][grow, fill][grow, fill][grow, fill]",
                "[]"
        ));

        statsPanel.setOpaque(false);

        statsPanel.add(
                createStatCard(
                        "ACTIVE SESSIONS",
                        String.format("%02d", activeSessions),
                        "",
                        Color.WHITE
                ),
                "growx, h 135!"
        );

        statsPanel.add(
                createStatCard(
                        "AVAILABLE PCs",
                        String.format("%02d", availablePCs),
                        "of " + totalPCs + " total",
                        Color.WHITE
                ),
                "growx, h 135!"
        );

        statsPanel.add(
                createStatCard(
                        "PREPARING ORDERS",
                        String.format("%02d", preparingOrders),
                        "",
                        Color.WHITE
                ),
                "growx, h 135!"
        );

        String revenueText = "NIS " + todayRevenue
                .setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();

        statsPanel.add(
                createStatCard(
                        "TODAY'S REVENUE",
                        revenueText,
                        "",
                        Color.WHITE
                ),
                "growx, h 135!"
        );

        return statsPanel;
    }

    // =========================================================
    // ADMIN OVERVIEW HEADER
    // =========================================================

    private JPanel createDashboardOverviewHeader() {

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 4",
                "[grow, fill]",
                "[][]"
        ));

        header.setOpaque(false);

        JLabel title = new JLabel("Cafe Overview");
        title.setFont(new Font("Poppins", Font.BOLD, 23));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Live sessions, sales performance, and popular menu items at a glance."
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 14));
        subtitle.setForeground(muted);

        header.add(title);
        header.add(subtitle);

        return header;
    }

    // =========================================================
    // POPULAR MENU ITEMS
    // =========================================================

    private JPanel createPopularMenuItemsPanel(
            ArrayList<Order> orders) {

        JPanel card = new JPanel(new MigLayout(
                "insets 20, fillx, wrap 1, gapy 14",
                "[grow, fill]",
                "[]"
        )) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(cardColor);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        22, 22
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        JPanel heading = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[][grow, fill]",
                "[]"
        ));

        heading.setOpaque(false);

        JLabel title = new JLabel("Popular Menu Items");
        title.setFont(new Font("Poppins", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        heading.add(title, "gapleft 12");

        JLabel subtitle = new JLabel(
                "Top-selling items from your orders"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        subtitle.setForeground(muted);

        card.add(heading, "growx");
        card.add(subtitle, "gapbottom 12");

        Map<String, Integer> sales =
                countMenuItemSales(orders);

        List<Map.Entry<String, Integer>> topItems =
                new ArrayList<>(sales.entrySet());

        topItems.sort(
                Map.Entry.<String, Integer>comparingByValue()
                        .reversed()
        );

        int maxSales = topItems.isEmpty()
                ? 1
                : topItems.get(0).getValue();

        int itemsToShow = Math.min(4, topItems.size());

        if (itemsToShow == 0) {

            JLabel emptyLabel =
                    new JLabel("No sales to show yet");

            emptyLabel.setFont(
                    new Font("Poppins", Font.PLAIN, 13)
            );

            emptyLabel.setForeground(muted);

            card.add(
                    emptyLabel,
                    "gaptop 20, gapbottom 20"
            );

        } else {

            for (int i = 0; i < itemsToShow; i++) {

                Map.Entry<String, Integer> item =
                        topItems.get(i);

                card.add(
                        createPopularItemRow(
                                item.getKey(),
                                item.getValue(),
                                maxSales
                        ),
                        "growx"
                );
            }
        }

        GameSideButton reportButton =
                new GameSideButton("View menu report ->", " ");

        reportButton.setButtonColors(
                new Color(65, 39, 98),
                new Color(85, 52, 120)
        );

        reportButton.setBorderColors(
                new Color(105, 75, 140),
                new Color(190, 155, 230)
        );

        reportButton.setForeground(Color.WHITE);
        reportButton.setFont(new Font("Poppins", Font.BOLD, 13));
        reportButton.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(
                reportButton,
                "w 210!, h 46!, gaptop 10, center"
        );

        reportButton.addActionListener(e -> {

            try (InputStream ins =
                    new FileInputStream(
                            new File("Menu_Reportjrxml.jrxml")
                    );
                 Connection con = DBConnection.getConnection()) {

                JasperDesign jd = JRXmlLoader.load(ins);
                JasperReport jr = JasperCompileManager.compileReport(jd);
                JasperPrint jp = JasperFillManager.fillReport(
                        jr, null, con
                );

                JFrame f = new JFrame("Menu_Report");
                f.pack();
                f.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
                f.getContentPane().add(new JRViewer(jp));
                
                f.setVisible(true);

            } catch (JRException | FileNotFoundException ex) {

                ex.printStackTrace();

            } catch (SQLException ex) {

                ex.printStackTrace();
            } catch (IOException ex) {
                System.getLogger(DashboardPanel.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        });

        return card;
    }

    private Map<String, Integer> countMenuItemSales(
            ArrayList<Order> orders) {

        Map<String, Integer> sales = new LinkedHashMap<>();

        if (orders == null) {
            return sales;
        }

        for (Order order : orders) {

            if (order == null
                    || order.getItem() == null
                    || "CANCELLED".equalsIgnoreCase(
                            order.getStatus())) {
                continue;
            }

            String itemName = order.getItem().getName();

            if (itemName == null) {
                continue;
            }

            int quantity = order.getQuantity();

            sales.put(
                    itemName,
                    sales.getOrDefault(itemName, 0) + quantity
            );
        }

        return sales;
    }

    private JPanel createPopularItemRow(
            String itemName,
            int salesCount,
            int maxSales) {

        JPanel row = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 8",
                "[grow, fill]",
                "[][]"
        ));

        row.setOpaque(false);

        JPanel textRow = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[]"
        ));

        textRow.setOpaque(false);

        JLabel nameLabel = new JLabel(itemName);
        nameLabel.setFont(new Font("Poppins", Font.BOLD, 13));
        nameLabel.setForeground(Color.WHITE);

        JLabel salesLabel = new JLabel(salesCount + " sold");
        salesLabel.setFont(new Font("Poppins", Font.BOLD, 12));
        salesLabel.setForeground(lightPurple);

        textRow.add(nameLabel);
        textRow.add(salesLabel, "right");

        double ratio = (double) salesCount / maxSales;

        JPanel bar = new JPanel() {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                int arc = getHeight();

                g2.setColor(new Color(28, 32, 59));
                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), arc, arc
                );

                g2.setColor(new Color(166, 120, 212));

                int fillWidth = (int) (getWidth() * ratio);

                if (fillWidth > 0) {
                    g2.fillRoundRect(
                            0, 0, fillWidth, getHeight(), arc, arc
                    );
                }

                g2.dispose();
            }
        };

        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 10));

        row.add(textRow, "growx");
        row.add(bar, "growx, h 10!");

        return row;
    }

    // =========================================================
    // REVENUE OVERVIEW
    // =========================================================

    private JPanel createRevenueOverviewPanel(
            ArrayList<Transaction> transactions) {

        BigDecimal[] dailyRevenue =
                calculateWeeklyRevenue(transactions);

        BigDecimal weeklyTotal = BigDecimal.ZERO;

        for (BigDecimal dailyAmount : dailyRevenue) {
            weeklyTotal = weeklyTotal.add(dailyAmount);
        }

        JPanel card = new JPanel(new MigLayout(
                "insets 5, wrap 1, gapy 0",
                "[]",
                "[]"
        )) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(cardColor);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        22, 22
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        JPanel heading = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[][grow]",
                "[]"
        ));

        heading.setOpaque(false);

        JLabel title = new JLabel("Revenue Overview");
        title.setFont(new Font("Poppins", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        heading.add(title, "gapleft 12");

        JLabel subtitle = new JLabel(
                "Revenue from the past seven days"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        subtitle.setForeground(muted);

        JLabel periodLabel = new JLabel("THIS WEEK");
        periodLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
        periodLabel.setForeground(muted);

        JLabel totalLabel = new JLabel(
                "NIS " + weeklyTotal.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                ).toPlainString()
        );

        totalLabel.setFont(new Font("Poppins", Font.BOLD, 28));
        totalLabel.setForeground(Color.WHITE);

        JPanel chart = createWeeklyRevenueChart(dailyRevenue);
        chart.setPreferredSize(new Dimension(350, 110));

        GameSideButton reportButton =
                new GameSideButton("Open revenue report  ->", " ");

        reportButton.setButtonColors(
                new Color(65, 39, 98),
                new Color(85, 52, 120)
        );

        reportButton.setBorderColors(
                new Color(105, 75, 140),
                new Color(190, 155, 230)
        );

        reportButton.setForeground(Color.WHITE);
        reportButton.setFont(new Font("Poppins", Font.BOLD, 13));
        reportButton.setHorizontalAlignment(SwingConstants.CENTER);
        reportButton.setPreferredSize(new Dimension(80, 46));

        reportButton.addActionListener(e -> {

            try (InputStream ins =
                    new FileInputStream(new File("rawan.jrxml"));
                 Connection con = DBConnection.getConnection()) {

                JasperDesign jd = JRXmlLoader.load(ins);
                JasperReport jr = JasperCompileManager.compileReport(jd);
                JasperPrint jp = JasperFillManager.fillReport(
                        jr, null, con
                );

                JFrame f = new JFrame("Revenue Report");
                f.pack();
                f.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
                f.getContentPane().add(new JRViewer(jp));
                f.setVisible(true);

            } catch (JRException | FileNotFoundException ex) {

                ex.printStackTrace();

            } catch (SQLException ex) {

                ex.printStackTrace();
            } catch (IOException ex) {
                System.getLogger(DashboardPanel.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        });

        card.add(heading, "growx");
        card.add(subtitle);
        card.add(periodLabel, "gaptop 16");
        card.add(totalLabel);
        card.add(chart, "w 350!, h 200!");
        card.add(reportButton, "w 210!, h 46!, center");

        return card;
    }

    private BigDecimal[] calculateWeeklyRevenue(
            ArrayList<Transaction> transactions) {

        BigDecimal[] dailyRevenue = new BigDecimal[7];

        for (int i = 0; i < dailyRevenue.length; i++) {
            dailyRevenue[i] = BigDecimal.ZERO;
        }

        if (transactions == null) {
            return dailyRevenue;
        }

        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.minusDays(6);

        for (Transaction transaction : transactions) {

            if (transaction == null
                    || transaction.getDateTime() == null
                    || !"DEDUCT".equalsIgnoreCase(
                            transaction.getType())) {
                continue;
            }

            boolean revenueSource =
                    "MENU".equalsIgnoreCase(transaction.getSource())
                    || "GAMING".equalsIgnoreCase(transaction.getSource());

            if (!revenueSource) {
                continue;
            }

            LocalDate transactionDate =
                    transaction.getDateTime().toLocalDate();

            if (transactionDate.isBefore(firstDay)
                    || transactionDate.isAfter(today)) {
                continue;
            }

            int dayIndex = (int)
                    java.time.temporal.ChronoUnit.DAYS.between(
                            firstDay,
                            transactionDate
                    );

            dailyRevenue[dayIndex] =
                    dailyRevenue[dayIndex].add(
                            BigDecimal.valueOf(transaction.getAmount())
                    );
        }

        return dailyRevenue;
    }

    // =========================================================
    // WEEKLY REVENUE CHART
    // =========================================================

    private JPanel createWeeklyRevenueChart(
            BigDecimal[] dailyRevenue) {

        JPanel chart = new JPanel() {

            private final String[] dayLabels = new String[7];

            {
                LocalDate firstDay = LocalDate.now().minusDays(6);

                for (int i = 0; i < dayLabels.length; i++) {

                    dayLabels[i] = firstDay.plusDays(i)
                            .getDayOfWeek()
                            .getDisplayName(
                                    TextStyle.SHORT,
                                    Locale.ENGLISH
                            )
                            .toUpperCase(Locale.ENGLISH);
                }
            }

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                super.paintComponent(g);

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                int left = 28;
                int right = 12;
                int top = 20;
                int bottom = 35;

                int chartWidth = getWidth() - left - right;
                int chartHeight = getHeight() - top - bottom;

                BigDecimal maxRevenue = BigDecimal.ZERO;

                for (BigDecimal amount : dailyRevenue) {

                    if (amount.compareTo(maxRevenue) > 0) {
                        maxRevenue = amount;
                    }
                }

                if (maxRevenue.compareTo(BigDecimal.ZERO) == 0) {
                    maxRevenue = BigDecimal.ONE;
                }

                g2.setColor(new Color(57, 61, 91));

                for (int i = 0; i < 3; i++) {

                    int y = top + chartHeight * i / 2;

                    g2.drawLine(
                            left, y,
                            left + chartWidth, y
                    );
                }

                int[] xPoints = new int[7];
                int[] yPoints = new int[7];

                for (int i = 0; i < 7; i++) {

                    xPoints[i] = left + chartWidth * i / 6;

                    double ratio =
                            dailyRevenue[i].doubleValue()
                            / maxRevenue.doubleValue();

                    yPoints[i] = top + chartHeight
                            - (int) (chartHeight * ratio);
                }

                java.awt.geom.Path2D area =
                        new java.awt.geom.Path2D.Double();

                area.moveTo(xPoints[0], top + chartHeight);

                for (int i = 0; i < 7; i++) {
                    area.lineTo(xPoints[i], yPoints[i]);
                }

                area.lineTo(xPoints[6], top + chartHeight);
                area.closePath();

                g2.setColor(new Color(128, 79, 165, 55));
                g2.fill(area);

                g2.setColor(new Color(198, 158, 245));

                g2.setStroke(new java.awt.BasicStroke(
                        3.5f,
                        java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND
                ));

                for (int i = 0; i < 6; i++) {

                    g2.drawLine(
                            xPoints[i], yPoints[i],
                            xPoints[i + 1], yPoints[i + 1]
                    );
                }

                g2.setFont(new Font("Poppins", Font.PLAIN, 10));
                g2.setColor(muted);

                java.awt.FontMetrics metrics = g2.getFontMetrics();

                for (int i = 0; i < 7; i++) {

                    int labelX = xPoints[i]
                            - metrics.stringWidth(dayLabels[i]) / 2;

                    g2.drawString(
                            dayLabels[i],
                            labelX,
                            getHeight() - 10
                    );
                }

                g2.dispose();
            }
        };

        chart.setOpaque(false);

        return chart;
    }

    // =========================================================
    // LIVE SESSIONS
    // =========================================================

    private JPanel createLiveSessionsPanel(
            ArrayList<Session> sessions,
            ArrayList<Computer> computers,
            WalletManager walletManager) {

        JPanel card = new JPanel(new MigLayout(
                "insets 20, fill, wrap 1, gapy 10",
                "[]",
                "[]5[]12[]10[grow, fill]"
        )) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(cardColor);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        22, 22
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        JPanel heading = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[][grow]",
                "[]"
        ));

        heading.setOpaque(false);

        JLabel title = new JLabel("Live Sessions");
        title.setFont(new Font("Poppins", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        heading.add(title, "gapleft 12");

        JLabel subtitle = new JLabel(
                "Who's playing, and which PCs are in use?"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        subtitle.setForeground(muted);

        JPanel columnHeader = new JPanel(new MigLayout(
                "insets 10 14, fillx",
                "[30!][30!][50!]",
                "[]"
        ));

        columnHeader.setBackground(new Color(28, 32, 59));

        JLabel pcPlayerHeader = new JLabel("PC / PLAYER");
        JLabel timeHeader = new JLabel("TIME");
        JLabel statusHeader = new JLabel("STATUS");

        for (JLabel label : new JLabel[]{
            pcPlayerHeader, timeHeader, statusHeader
        }) {

            label.setFont(new Font("Poppins", Font.PLAIN, 11));
            label.setForeground(muted);
        }

        columnHeader.add(pcPlayerHeader);
        columnHeader.add(timeHeader, "center");
        columnHeader.add(statusHeader, "center");

        JPanel rowsHolder = new JPanel(new MigLayout(
                "insets 4 5, fillx, wrap 1, gapy 9",
                "[]",
                "[]"
        ));

        rowsHolder.setOpaque(false);

        int visibleSessions = 0;

        if (sessions != null) {

            for (Session session : sessions) {

                if (session == null
                        || session.getStatus() != SessionStatus.ACTIVE) {
                    continue;
                }

                String computerName =
                        "PC-" + session.getComputerId();

                if (computers != null) {

                    for (Computer computer : computers) {

                        if (computer != null
                                && computer.getComputerId()
                                == session.getComputerId()) {

                            computerName = computer.getComputerName();
                            break;
                        }
                    }
                }

                Player sessionPlayer = null;

                if (walletManager != null) {

                    sessionPlayer = walletManager.findPlayer(
                            session.getPlayerId()
                    );
                }

                String playerName =
                        sessionPlayer == null
                        ? "Unknown Player"
                        : sessionPlayer.getNickname();

                if (playerName == null) {
                    playerName = "Unknown Player";
                }

                String elapsedTime = "00:00";

                if (session.getStartTime() != null) {

                    long totalMinutes = Math.max(
                            0,
                            Duration.between(
                                    session.getStartTime(),
                                    LocalDateTime.now()
                            ).toMinutes()
                    );

                    elapsedTime = String.format(
                            "%02d:%02d",
                            totalMinutes / 60,
                            totalMinutes % 60
                    );
                }

                rowsHolder.add(
                        createLiveSessionRow(
                                computerName,
                                playerName,
                                elapsedTime
                        ),
                        "growx"
                );

                visibleSessions++;
            }
        }

        if (visibleSessions == 0) {

            JLabel emptyLabel =
                    new JLabel("No computers are in use");

            emptyLabel.setFont(new Font("Poppins", Font.PLAIN, 13));
            emptyLabel.setForeground(muted);

            rowsHolder.add(emptyLabel, "gaptop 16");
        }

        JScrollPane scrollPane = new JScrollPane(
                rowsHolder,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setPreferredSize(new Dimension(420, 250));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(cardColor);

        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();

        verticalBar.setPreferredSize(new Dimension(8, 0));
        verticalBar.setUnitIncrement(16);
        verticalBar.setOpaque(false);
        verticalBar.setBorder(BorderFactory.createEmptyBorder());

        verticalBar.setUI(
                new javax.swing.plaf.basic.BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(155, 115, 205);
                trackColor = cardColor;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return emptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return emptyButton();
            }

            private JButton emptyButton() {

                JButton button = new JButton();

                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));

                return button;
            }

            @Override
            protected void paintTrack(
                    java.awt.Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds) {
            }

            @Override
            protected void paintThumb(
                    java.awt.Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds) {

                if (bounds.isEmpty()) {
                    return;
                }

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(155, 115, 205));

                g2.fillRoundRect(
                        bounds.x + 2,
                        bounds.y + 2,
                        bounds.width - 4,
                        bounds.height - 4,
                        8, 8
                );

                g2.dispose();
            }
        });

        card.add(heading, "growx");
        card.add(subtitle);
        card.add(columnHeader, "growx");
        card.add(scrollPane, "grow");

        return card;
    }

    private JPanel createLiveSessionRow(
            String computerName,
            String playerName,
            String elapsedTime) {

        JPanel row = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[30!][30!][50!]",
                "[]"
        ));

        row.setOpaque(false);

        JPanel playerInfo = new JPanel(new MigLayout(
                "insets 0, wrap 1, gapy 3",
                "[grow]",
                "[][]"
        ));

        playerInfo.setOpaque(false);

        JLabel computerLabel = new JLabel(computerName);
        computerLabel.setFont(new Font("Poppins", Font.BOLD, 13));
        computerLabel.setForeground(Color.WHITE);

        JLabel playerLabel = new JLabel(playerName);
        playerLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
        playerLabel.setForeground(muted);

        playerInfo.add(computerLabel);
        playerInfo.add(playerLabel);

        JLabel timeLabel = new JLabel(elapsedTime);
        timeLabel.setFont(new Font("Poppins", Font.PLAIN, 13));
        timeLabel.setForeground(Color.WHITE);

        JLabel statusLabel = new JLabel(
                "IN USE",
                SwingConstants.CENTER
        ) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(78, 46, 48));

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        20, 20
                );

                g2.setFont(getFont());
                g2.setColor(new Color(245, 130, 75));

                java.awt.FontMetrics fm = g2.getFontMetrics();

                int x = (getWidth() - fm.stringWidth(getText())) / 2;

                int y = (getHeight() - fm.getHeight()) / 2
                        + fm.getAscent();

                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };

        statusLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        statusLabel.setPreferredSize(new Dimension(92, 28));
        statusLabel.setOpaque(false);

        row.add(playerInfo, "growx");
        row.add(timeLabel, "center");
        row.add(statusLabel, "center");

        return row;
    }

    private JPanel createDashboardOverviewPanels(
            ArrayList<Order> orders,
            ArrayList<Computer> computers,
            SessionManager sessionManager,
            WalletManager walletManager) {

        ArrayList<Session> sessions =
                sessionManager == null
                ? new ArrayList<>()
                : sessionManager.getSessions();

        JPanel liveSessions = createLiveSessionsPanel(
                sessions, computers, walletManager
        );

        JPanel revenue = createRevenueOverviewPanel(transactions);
        JPanel popularItems = createPopularMenuItemsPanel(orders);

        JPanel panels = new JPanel(new MigLayout(
                "insets 0, fillx, gap 14",
                "[grow 0.001, fill][grow 0.01, fill][grow 3, fill]",
                "[420!]"
        ));

        panels.setOpaque(false);

        panels.add(liveSessions, "growx, h 370!");
        panels.add(revenue, "growx, h 370!");
        panels.add(popularItems, "growx, h 370!");

        return panels;
    }

    // =========================================================
    // PLAYER DASHBOARD HEADER
    // =========================================================

    private JPanel createPlayerDashboardHeader(Player player) {

        Color playerCardColor = new Color(54, 38, 73);
        Color playerLightPurple = new Color(215, 195, 245);
        Color playerMuted = new Color(185, 175, 200);
        Color walletPurple = new Color(76, 43, 112);

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 6",
                "[grow, fill]",
                "[]"
        ));

        header.setOpaque(false);

        JLabel brandLabel = new JLabel("GAMECAFE");
        brandLabel.setFont(new Font("Poppins", Font.BOLD, 25));
        brandLabel.setForeground(Color.WHITE);

        JPanel brandRow = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow, fill]",
                "[]"
        ));

        brandRow.setOpaque(false);
        brandRow.add(brandLabel, "left");

        JPanel welcomeCard = new JPanel(new MigLayout(
                "insets 18, fillx, wrap 1, gapy 8",
                "[grow, fill]",
                "[][]6[]"
        )) {
            

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(playerCardColor);

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        22, 22
                );

                g2.dispose();
                super.paintComponent(g);
            }
        };

        welcomeCard.setOpaque(false);

        JLabel welcomeLabel = new JLabel("WELCOME BACK!");
        welcomeLabel.setFont(new Font("Poppins", Font.BOLD, 13));
        welcomeLabel.setForeground(playerLightPurple);

        String playerName =
                player == null || player.getNickname() == null
                ? "Player"
                : player.getNickname();

        JPanel greetingLabel = new JPanel(
        new FlowLayout(FlowLayout.LEFT, 8, 0)
);

greetingLabel.setOpaque(false);

JLabel waveLabel = new JLabel(GameCafeIcons.waveIcon());

JLabel greetingText = new JLabel("Hey, " + playerName);
greetingText.setFont(new Font("Poppins", Font.BOLD, 26));
greetingText.setForeground(Color.WHITE);

greetingLabel.add(waveLabel);
greetingLabel.add(greetingText);

        JLabel subtitleLabel = new JLabel(
                "Ready for an exciting gaming experience?"
        );

        subtitleLabel.setFont(new Font("Poppins", Font.PLAIN, 15));
        subtitleLabel.setForeground(playerMuted);

        JPanel divider = new JPanel();
        divider.setBackground(new Color(90, 72, 108));
        divider.setPreferredSize(new Dimension(1, 1));

        JPanel balanceRow = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow, fill][]",
                "[]"
        ));

        balanceRow.setOpaque(false);

        JPanel balanceText = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 2",
                "[grow, fill]",
                "[][]"
        ));

        balanceText.setOpaque(false);

        JLabel balanceTitle = new JLabel("YOUR BALANCE");
        balanceTitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        balanceTitle.setForeground(playerMuted);

        String balance = player == null
                ? "NIS 0.00"
                : String.format(
                        Locale.US,
                        "NIS %.2f",
                        player.getBalance()
                );

        JLabel balanceValue = new JLabel(balance);
        balanceValue.setFont(new Font("Poppins", Font.BOLD, 27));
        balanceValue.setForeground(Color.WHITE);

        balanceText.add(balanceTitle, "growx");
        balanceText.add(balanceValue, "growx");

        JLabel walletIcon = new JLabel() {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(walletPurple);

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        14, 14
                );

                g2.setColor(Color.WHITE);

                g2.setStroke(new java.awt.BasicStroke(
                        2.2f,
                        java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND
                ));

                g2.drawRoundRect(15, 19, 27, 21, 4, 4);
                g2.drawLine(15, 23, 38, 23);
                g2.drawRoundRect(33, 27, 11, 9, 3, 3);
                g2.fillOval(36, 30, 3, 3);

                g2.dispose();
            }
        };

        walletIcon.setPreferredSize(new Dimension(56, 56));
        walletIcon.setOpaque(false);

        balanceRow.add(balanceText, "growx");
        balanceRow.add(walletIcon, "right");

        welcomeCard.add(welcomeLabel, "growx");
        welcomeCard.add(greetingLabel, "growx");
        welcomeCard.add(subtitleLabel, "growx");
        welcomeCard.add(divider, "growx, h 1!");
        welcomeCard.add(balanceRow, "growx");

        header.add(brandRow, "growx");
        header.add(welcomeCard, "growx");

        return header;
    }

    // =========================================================
    // QUICK ACCESS
    // =========================================================

    private JPanel createQuickAccessPanel() {

        JPanel quickAccess = new JPanel(new MigLayout(
                "insets 0, wrap 1, gapy 10",
                "[grow, fill]",
                "[][]"
        ));

        quickAccess.setOpaque(false);

        JLabel title = new JLabel("Quick Access");
        title.setFont(new Font("Poppins", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JPanel cards = new JPanel(new MigLayout(
                "insets 0, gap 12",
                "[220!][220!]",
                "[145!]"
        ));

        cards.setOpaque(false);

        cards.add(
                createQuickAccessCard(
                        "Games",
                        "Explore all games",
                        "Explore",
                        true
                ),
                "w 220!, h 145!"
        );

        cards.add(
                createQuickAccessCard(
                        "My Orders",
                        "Order food & drinks",
                        "Order Now",
                        false
                ),
                "w 220!, h 145!"
        );

        quickAccess.add(title, "left");
        quickAccess.add(cards, "center");

        return quickAccess;
    }

    private JPanel createQuickAccessCard(
            String titleText,
            String descriptionText,
            String buttonText,
            boolean gamesIcon) {

        Color playerCardColor = new Color(54, 38, 73);
        Color clickedColor = new Color(39, 27, 54);
        Color playerMuted = new Color(185, 175, 200);
        Color playerLightPurple = new Color(215, 195, 245);

        JPanel card = new JPanel(new MigLayout(
                "insets 12, fill, wrap 1, gapy 4",
                "[grow, fill]",
                "[][grow][]"
        )) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(playerCardColor);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        20, 20
                );

                g2.dispose();
                super.paintComponent(g);
            }
        };

        card.setOpaque(false);
        card.setPreferredSize(new Dimension(220, 145));

        JPanel contentRow = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[][grow, fill]",
                "[]"
        ));

        contentRow.setOpaque(false);

        JLabel icon = createQuickAccessIcon(gamesIcon);
        icon.setPreferredSize(new Dimension(30, 30));

        JPanel textPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 4",
                "[grow, fill]",
                "[][]"
        ));

        textPanel.setOpaque(false);

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Poppins", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel description = new JLabel(descriptionText);
        description.setFont(new Font("Poppins", Font.PLAIN, 11));
        description.setForeground(playerMuted);
        description.setHorizontalAlignment(SwingConstants.RIGHT);

        textPanel.add(title, "growx");
        textPanel.add(description, "growx");

        contentRow.add(icon, "left");
        contentRow.add(textPanel, "growx");

        GameSideButton actionButton =
                new GameSideButton(buttonText + "  ->", " ");

        actionButton.setButtonColors(playerCardColor, clickedColor);
        actionButton.setBorderColors(playerCardColor, clickedColor);
        actionButton.setForeground(playerLightPurple);
        actionButton.setFont(new Font("Poppins", Font.BOLD, 12));
        actionButton.setHorizontalAlignment(SwingConstants.CENTER);
        actionButton.setPreferredSize(new Dimension(125, 32));

        actionButton.addActionListener(e -> {

            java.awt.Window window =
                    SwingUtilities.getWindowAncestor(this);

            if (window instanceof mainFrame) {

                if (gamesIcon) {
                    ((mainFrame) window).showGamesPanel();
                } else {
                    ((mainFrame) window).showMenuPanel();
                    System.out.println("فتح صفحة الطلبات");
                }
            }
        });

        card.add(contentRow, "growx");
        card.add(actionButton, "w 125!, h 32!, right");

        return card;
    }

    private JLabel createQuickAccessIcon(boolean gamesIcon) {

        return new JLabel() {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.translate(getWidth() / 2.0, getHeight() / 2.0);
                g2.scale(0.65, 0.65);
                g2.translate(-24, -24);

                g2.setColor(new Color(215, 195, 245));

                g2.setStroke(new java.awt.BasicStroke(
                        2.4f,
                        java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND
                ));

                if (gamesIcon) {

                    g2.drawRoundRect(5, 12, 38, 24, 9, 9);
                    g2.drawLine(14, 20, 14, 28);
                    g2.drawLine(10, 24, 18, 24);
                    g2.fillOval(32, 19, 4, 4);
                    g2.fillOval(37, 25, 4, 4);

                } else {

                    g2.drawRoundRect(8, 15, 32, 28, 5, 5);
                    g2.drawArc(16, 7, 16, 18, 180, 180);
                    g2.drawLine(16, 16, 18, 16);
                    g2.drawLine(30, 16, 32, 16);
                }

                g2.dispose();
            }
        };
    }

    // =========================================================
    // POPULAR GAMES
    // =========================================================

    private JPanel createPopularGamesPanel(ArrayList<Game> games) {

        JPanel panel = new JPanel(new MigLayout(
                "insets 5, fillx, wrap 1, gapy 10",
                "[grow, fill]",
                "[][]"
        ));

        panel.setBackground(background);
        panel.setOpaque(true);

        JLabel title = new JLabel("Popular Games");
        title.setFont(new Font("Poppins", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Discover the highest-rated games"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 12));
        subtitle.setForeground(muted);

        panel.add(title, "left");
        panel.add(subtitle, "left, gapbottom 5");

        if (games == null || games.isEmpty()) {

            JLabel emptyLabel = new JLabel("No games to show");
            emptyLabel.setFont(new Font("Poppins", Font.PLAIN, 13));
            emptyLabel.setForeground(muted);

            panel.add(emptyLabel, "left");

            return panel;
        }

        ArrayList<Game> sortedGames = new ArrayList<>(games);

        sortedGames.sort(
                Comparator.comparingDouble(
                        this::getGameRating
                ).reversed()
        );

        int numberToShow = Math.min(4, sortedGames.size());

        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 12",
                "[grow, fill][grow, fill][grow, fill]",
                "[grow, fill]"
        ));

        cardsPanel.setOpaque(false);

        for (int i = 0; i < numberToShow; i++) {

            cardsPanel.add(
                    createPopularGameCard(sortedGames.get(i)),
                    "growx"
            );
        }

        panel.add(cardsPanel, "growx");

        return panel;
    }

    private JPanel createPopularGameCard(Game game) {

        JPanel card = new JPanel(new MigLayout(
                "insets 7, fillx, wrap 1, gapy 3",
                "[grow, fill]",
                "[][grow][]"
        )) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(54, 38, 73));

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        18, 18
                );

                g2.dispose();
                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(245, 215));

        if (game.imagePath != null && !game.imagePath.isBlank()) {

            ImageIcon originalIcon = null;

            java.net.URL imageUrl =
                    getClass().getResource(game.imagePath);

            if (imageUrl != null) {

                originalIcon = new ImageIcon(imageUrl);

            } else {

                File imageFile = new File(game.imagePath);

                if (imageFile.exists()) {
                    originalIcon = new ImageIcon(game.imagePath);
                }
            }

            if (originalIcon != null) {

                Image scaledImage =
                        originalIcon.getImage().getScaledInstance(
                                200, 150, Image.SCALE_SMOOTH
                        );

                imageLabel.setIcon(new ImageIcon(scaledImage));

            } else {

                System.out.println(
                        "Image not found: " + game.imagePath
                );
            }
        }

        JLabel nameLabel = new JLabel(game.name);
        nameLabel.setFont(new Font("Poppins", Font.BOLD, 15));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel detailsLabel = new JPanel(
        new FlowLayout(FlowLayout.CENTER, 5, 0)
);

detailsLabel.setOpaque(false);

JLabel genreLabel = new JLabel(
        game.genre + "  •"
);

genreLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
genreLabel.setForeground(lightPurple);

JLabel starLabel = new JLabel(GameCafeIcons.starIcon());

JLabel ratingLabel = new JLabel(
        String.valueOf(game.rating)
);

ratingLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
ratingLabel.setForeground(lightPurple);

detailsLabel.add(genreLabel);
detailsLabel.add(starLabel);
detailsLabel.add(ratingLabel);

        GameSideButton viewButton =
                new GameSideButton("View Game", " ");

        viewButton.setButtonColors(
                new Color(105, 66, 151),
                new Color(85, 52, 120)
        );

        viewButton.setBorderColors(
                new Color(105, 75, 140),
                new Color(190, 155, 230)
        );

        viewButton.setForeground(Color.WHITE);
        viewButton.setFont(new Font("Poppins", Font.BOLD, 12));
        viewButton.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(imageLabel, "center, w 200!, h 130!");
        card.add(nameLabel, "growx");
        card.add(detailsLabel, "growx");
        card.add(viewButton, "center, w 150!, h 36!");

        viewButton.addActionListener(e -> {

            java.awt.Window window =
                    SwingUtilities.getWindowAncestor(this);

            if (window instanceof mainFrame) {
                ((mainFrame) window).showGameInfo(game);
            }
        });

        return card;
    }

    private double getGameRating(Game game) {

        try {
            return Double.parseDouble(game.rating);
        } catch (NumberFormatException | NullPointerException ex) {
            return 0.0;
        }
    }

    // =========================================================
    // GENERATED CODE
    // =========================================================

    @SuppressWarnings("unchecked")
    private void initComponents() {

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(this);

        this.setLayout(layout);

        layout.setHorizontalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGap(0, 400, Short.MAX_VALUE)
        );

        layout.setVerticalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGap(0, 300, Short.MAX_VALUE)
        );
    }

    // Variables declaration - do not modify
    // End of variables declaration
}
