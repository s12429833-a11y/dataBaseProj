
package com.mycompany.databaseproj;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import net.miginfocom.swing.MigLayout;

public class PlayersWalletsPanel extends JPanel {

    private final Color BACKGROUND = new Color(23, 21, 34);
    private final Color CARD = new Color(40, 35, 55);
    private final Color PURPLE = new Color(104, 68, 154);
    private final Color TEXT = new Color(245, 242, 250);
    private final Color MUTED = new Color(174, 165, 190);
    private final Color GREEN = new Color(104, 201, 154);
    private final Color ORANGE = new Color(240, 182, 94);
    private final Color RED = new Color(228, 124, 131);
    private final Color CHIP_COLOR = new Color(38, 32, 65);
    private final Color LIGHT_PURPLE = new Color(190, 165, 225);

    private ArrayList<Player> players;
    private WalletManager walletManager;

    // Database
    private final PlayerDAO playerDAO = new PlayerDAO();

    private JPanel playersContainer;
    private CustomTextField searchField;

    private JLabel totalPlayersValue;
    private JLabel totalBalanceValue;
    private JLabel lowBalanceValue;

    private String selectedCategory = "All Players";

    private final Map<String, GameSideButton> categoryButtons
            = new LinkedHashMap<>();

    // Demo constructor
    public PlayersWalletsPanel() {
        this(createDemoPlayers(), null);
    }

    public PlayersWalletsPanel(
            ArrayList<Player> players,
            WalletManager walletManager) {

        this.players = players;
        this.walletManager = walletManager;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        buildInterface();
        refreshPlayers();
    }

    private static ArrayList<Player> createDemoPlayers() {

        ArrayList<Player> demo = new ArrayList<>();

        demo.add(new Player(
                105, "Shadow", "hash1",
                "0599999999", 45.0,
                "", true, ""
        ));

        demo.add(new Player(
                108, "Ghost", "hash2",
                "0598888888", 2.5,
                "", true
        ));

        demo.add(new Player(
                112, "Raven", "hash3",
                "0597777777", 0.0,
                "", true, ""
        ));

        demo.add(new Player(
                115, "Wolf", "hash4",
                "0596666666", 30.0,
                "", true, ""
        ));

        return demo;
    }

    // ================= DATABASE =================

    private void loadPlayersFromDatabase() {

        try {

            ArrayList<Player> updatedPlayers =
                    playerDAO.getAllPlayers();

            if (updatedPlayers != null) {
                players = updatedPlayers;
            }

        } catch (java.sql.SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load players from database."
            );
        }
    }

    // ================= INTERFACE =================

    private void buildInterface() {

        JPanel main = new JPanel(new MigLayout(
                "fill, insets 25 30 25 30",
                "[grow,fill]",
                "[]20[grow,fill]"
        ));

        main.setBackground(BACKGROUND);

        // Header
        JPanel header = new JPanel(new MigLayout(
                "fillx, insets 0",
                "[grow][]",
                "[]"
        ));

        header.setOpaque(false);

        JPanel titlePanel = new JPanel(new MigLayout(
                "insets 0, wrap 1",
                "[grow]",
                "[]5[]"
        ));

        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Players Wallets");
        title.setFont(new Font("Poppins", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Manage player balances and transactions"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        Image walletIcon = loadImage("/images/wallet.png");

        JLabel walletLabel = new JLabel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                if (walletIcon == null) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC
                );

                g2.drawImage(
                        walletIcon,
                        0, 0,
                        getWidth(), getHeight(),
                        this
                );

                g2.dispose();
            }
        };

        walletLabel.setPreferredSize(new Dimension(55, 55));
        walletLabel.setOpaque(false);

        header.add(titlePanel, "growx");
        header.add(walletLabel, "right");

        // Content
        JPanel content = new JPanel(new MigLayout(
                "fillx, wrap 1, insets 0",
                "[grow,fill]",
                "[]22[]18[]12[]"
        ));

        content.setBackground(BACKGROUND);

        content.add(createSummaryCards(), "growx");

        content.add(createSearchAndFilters(), "growx");

        JLabel sectionTitle = new JLabel("Player Wallets");
        sectionTitle.setForeground(TEXT);
        sectionTitle.setFont(new Font("Poppins", Font.BOLD, 17));

        content.add(sectionTitle);

        playersContainer = new JPanel(new MigLayout(
                "fillx, wrap 3, insets 0",
                "[grow,fill][grow,fill][grow,fill]",
                "[]15[]"
        ));

        playersContainer.setOpaque(false);

        content.add(playersContainer, "growx");

        updateCategoryButtons();

        // Scroll pane
        JScrollPane cardsScroll = new JScrollPane(content);

        cardsScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        cardsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        cardsScroll.setBorder(BorderFactory.createEmptyBorder());
        cardsScroll.setOpaque(false);
        cardsScroll.setBackground(BACKGROUND);

        cardsScroll.getViewport().setOpaque(false);
        cardsScroll.getViewport().setBackground(BACKGROUND);

        JScrollBar verticalBar = cardsScroll.getVerticalScrollBar();

        verticalBar.setPreferredSize(new Dimension(8, 0));
        verticalBar.setUnitIncrement(18);
        verticalBar.setOpaque(false);
        verticalBar.setBorder(BorderFactory.createEmptyBorder());

        verticalBar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(155, 115, 205);
                trackColor = BACKGROUND;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createEmptyButton();
            }

            private JButton createEmptyButton() {

                JButton button = new JButton();

                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));

                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g,
                    JComponent component,
                    Rectangle bounds) {
                // Transparent track
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent component,
                    Rectangle bounds) {

                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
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

        main.add(header, "growx, wrap");
        main.add(cardsScroll, "grow");

        add(main, BorderLayout.CENTER);
    }

    // ================= IMAGE LOADING =================

    private Image loadImage(String path) {

        URL resource = getClass().getResource(path);

        if (resource == null) {
            System.err.println("Image not found: " + path);
            return null;
        }

        return new ImageIcon(resource).getImage();
    }

    // ================= SUMMARY CARDS =================

    private JPanel createSummaryCards() {

        JPanel panel = new JPanel(new MigLayout(
                "fillx, insets 0",
                "[grow,fill][grow,fill][grow,fill]",
                "[110!]"
        ));

        panel.setOpaque(false);

        totalPlayersValue = new JLabel("0");
        totalBalanceValue = new JLabel("0.00");
        lowBalanceValue = new JLabel("0");

        Font valueFont = new Font("Poppins", Font.BOLD, 25);

        totalPlayersValue.setFont(valueFont);
        totalBalanceValue.setFont(valueFont);
        lowBalanceValue.setFont(valueFont);

        totalPlayersValue.setForeground(
                new Color(235, 220, 255)
        );

        totalBalanceValue.setForeground(
                new Color(170, 220, 195)
        );

        lowBalanceValue.setForeground(
                new Color(255, 195, 155)
        );

        panel.add(
                createSummaryCard(
                        "Total Players",
                        totalPlayersValue,
                        "/images/total_players.png",
                        new Color(112, 78, 158)
                ),
                "grow"
        );

        panel.add(
                createSummaryCard(
                        "Total Balance",
                        totalBalanceValue,
                        "/images/total_balance.png",
                        new Color(65, 125, 105)
                ),
                "grow"
        );

        panel.add(
                createSummaryCard(
                        "Low Balance",
                        lowBalanceValue,
                        "/images/low_balance.png",
                        new Color(155, 105, 75)
                ),
                "grow"
        );

        return panel;
    }

    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel,
            String imagePath,
            Color iconColor) {

        JPanel card = new JPanel(new MigLayout(
                "fill, insets 16",
                "[55!][grow,fill]",
                "[grow,fill]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(43, 37, 60));

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        22, 22
                );

                g2.setColor(new Color(75, 62, 98));
                g2.setStroke(new BasicStroke(1f));

                g2.drawRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        22, 22
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);

        // Icon without background
        JPanel iconPanel = new JPanel(new BorderLayout());

        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(55, 55));

        Image image = loadImage(imagePath);

        if (image != null) {

            Image scaledImage = image.getScaledInstance(
                    38, 38,
                    Image.SCALE_SMOOTH
            );

            JLabel iconLabel = new JLabel(
                    new ImageIcon(scaledImage)
            );

            iconLabel.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            iconLabel.setVerticalAlignment(
                    SwingConstants.CENTER
            );

            iconPanel.add(iconLabel, BorderLayout.CENTER);
        }

        // Text
        JPanel textPanel = new JPanel(new MigLayout(
                "insets 0, wrap 1",
                "[grow,fill]",
                "[]5[]"
        ));

        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Poppins", Font.PLAIN, 13)
        );

        titleLabel.setForeground(
                new Color(190, 177, 210)
        );

        valueLabel.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        textPanel.add(titleLabel, "growx");
        textPanel.add(valueLabel, "growx");

        card.add(iconPanel, "center");
        card.add(textPanel, "growx, pushx");

        return card;
    }

    // ================= REFRESH PLAYERS =================

    public void refreshPlayers() {

        if (playersContainer == null
                || totalPlayersValue == null
                || totalBalanceValue == null
                || lowBalanceValue == null
                || searchField == null) {
            return;
        }

        // Load latest players from PostgreSQL
        loadPlayersFromDatabase();

        playersContainer.removeAll();

        int lowCount = 0;
        double totalBalance = 0;

        // Update statistics
        for (Player player : players) {

            totalBalance += player.getBalance();

            if (player.getBalance() > 0
                    && player.getBalance() <= 2.5) {

                lowCount++;
            }
        }

        totalPlayersValue.setText(
                String.valueOf(players.size())
        );

        totalBalanceValue.setText(
                String.format(
                        java.util.Locale.US,
                        "%.2f",
                        totalBalance
                )
        );

        lowBalanceValue.setText(
                String.valueOf(lowCount)
        );

        String search = searchField.getText()
                .trim()
                .toLowerCase();

        // Rebuild player cards using updated database data
        for (Player player : players) {

            String nickname = player.getNickname() == null
                    ? ""
                    : player.getNickname().toLowerCase();

            boolean matchesSearch =
                    nickname.contains(search)
                    || String.valueOf(player.getId()).contains(search);

            boolean matchesFilter = true;

            switch (selectedCategory) {

                case "All Players":
                    matchesFilter = true;
                    break;

                case "Low Balance":
                    matchesFilter =
                            player.getBalance() > 0
                            && player.getBalance() <= 2.5;
                    break;

                case "Zero Balance":
                    matchesFilter = player.getBalance() <= 0;
                    break;

                case "Active":
                    matchesFilter = player.isActive();
                    break;
            }

            if (matchesSearch && matchesFilter) {

                playersContainer.add(
                        createPlayerCard(player),
                        "growx, pushx"
                );
            }
        }

        if (playersContainer.getComponentCount() == 0) {

            JLabel empty = new JLabel("No players found");
            empty.setForeground(MUTED);

            playersContainer.add(
                    empty,
                    "span 3, center, gapy 20"
            );
        }

        playersContainer.revalidate();
        playersContainer.repaint();
    }

    // ================= SEARCH AND FILTERS =================

    private JPanel createSearchAndFilters() {

        JPanel panel = new JPanel(new MigLayout(
                "fillx, wrap 1, insets 0",
                "[grow,fill]",
                "[43!][]"
        ));

        panel.setOpaque(false);

        searchField = new CustomTextField();

        searchField.setPlaceholder("Search Players...");
        searchField.setIcon("/images/searchIcon.png");
        searchField.setFocusColor(new Color(170, 140, 220));

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshPlayers();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshPlayers();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshPlayers();
            }
        });

        panel.add(searchField, "growx, wrap");

        JPanel categoriesPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 4, gap 8",
                "[grow,fill][grow,fill][grow,fill][grow,fill]"
        ));

        categoriesPanel.setOpaque(false);

        String[] categories = {
            "All Players",
            "Low Balance",
            "Active",
            "Zero Balance"
        };

        for (String category : categories) {

            GameSideButton button
                    = new GameSideButton(category, "");

            categoryButtons.put(category, button);

            button.addActionListener(e -> {

                selectedCategory = category;

                updateCategoryButtons();
                refreshPlayers();
            });

            categoriesPanel.add(
                    button,
                    "growx, h 38!"
            );
        }

        panel.add(categoriesPanel);

        return panel;
    }

    private void updateCategoryButtons() {

        for (Map.Entry<String, GameSideButton> entry
                : categoryButtons.entrySet()) {

            GameSideButton tmp = entry.getValue();

            tmp.setButtonColors(
                    CHIP_COLOR,
                    PURPLE
            );

            tmp.setBorderColors(
                    new Color(65, 57, 88),
                    LIGHT_PURPLE
            );

            if (entry.getKey().equals(selectedCategory)) {

                tmp.setSelected(true);
                tmp.setForeground(Color.WHITE);

            } else {

                tmp.setSelected(false);
                tmp.setForeground(new Color(205, 195, 220));
            }
        }
    }

    // ================= PLAYER CARD =================

    private JPanel createPlayerCard(Player player) {

        JPanel card = new JPanel(new MigLayout(
                "fill, insets 16",
                "[grow, fill]",
                "[]12[1!]12[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(CARD);

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        22, 22
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setMinimumSize(new Dimension(250, 170));

        // TOP SECTION

        JPanel topPanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[]push[][]",
                "[]"
        ));

        topPanel.setOpaque(false);

        // Rounded status label
        JLabel statusLabel = new JLabel(
                player.isActive() ? "Active" : "Inactive",
                SwingConstants.CENTER
        ) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                if (player.isActive()) {
                    g2.setColor(new Color(35, 91, 72));
                } else {
                    g2.setColor(new Color(70, 63, 83));
                }

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        18, 18
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        statusLabel.setFont(
                new Font("Poppins", Font.BOLD, 11)
        );

        statusLabel.setForeground(
                player.isActive()
                        ? new Color(155, 235, 190)
                        : new Color(190, 180, 205)
        );

        statusLabel.setOpaque(false);

        statusLabel.setBorder(
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        );

        statusLabel.setPreferredSize(
                new Dimension(75, 29)
        );

        // Player information
        JPanel infoPanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[right]",
                "[]3[]"
        ));

        infoPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(player.getNickname());

        nameLabel.setFont(
                new Font("Poppins", Font.BOLD, 18)
        );

        nameLabel.setForeground(TEXT);

        JLabel idLabel = new JLabel("#P" + player.getId());

        idLabel.setFont(
                new Font("Poppins", Font.PLAIN, 13)
        );

        idLabel.setForeground(MUTED);

        infoPanel.add(nameLabel, "right, wrap");
        infoPanel.add(idLabel, "right");

        JLabel avatar = createPlayerAvatar(player);

        topPanel.add(statusLabel);
        topPanel.add(infoPanel, "right");
        topPanel.add(avatar);

        // DIVIDER
        JPanel divider = new JPanel();

        divider.setBackground(new Color(78, 67, 91));
        divider.setPreferredSize(new Dimension(1, 1));

        // BOTTOM SECTION
        JPanel bottomPanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[][]push[right]",
                "[]"
        ));

        bottomPanel.setOpaque(false);

        GameSideButton historyButton
                = createWalletActionButton("/icons/history.png");

        historyButton.setToolTipText("Transaction History");

        GameSideButton addButton
                = createWalletActionButton("/icons/plus.png");

        addButton.setToolTipText("Add Balance");

        historyButton.addActionListener(
                e -> showHistory(player)
        );

        addButton.addActionListener(
                e -> showAddBalanceDialog(player)
        );

        // Balance
        JPanel balancePanel = new JPanel(new MigLayout(
                "insets 0",
                "[right]",
                "[]4[]"
        ));

        balancePanel.setOpaque(false);

        JLabel balanceTitle = new JLabel("Current Balance");

        balanceTitle.setFont(
                new Font("Poppins", Font.PLAIN, 13)
        );

        balanceTitle.setForeground(MUTED);

        JLabel balanceValue = new JLabel(
                String.format(
                        java.util.Locale.US,
                        "NIS %.2f",
                        player.getBalance()
                )
        );

        balanceValue.setFont(
                new Font("Poppins", Font.BOLD, 23)
        );

        balanceValue.setForeground(TEXT);

        balancePanel.add(balanceTitle, "right, wrap");
        balancePanel.add(balanceValue, "right");

        bottomPanel.add(historyButton);
        bottomPanel.add(addButton);
        bottomPanel.add(balancePanel, "right");

        card.add(topPanel, "growx, wrap");
        card.add(divider, "growx, h 1!, wrap");
        card.add(bottomPanel, "growx");

        return card;
    }

    // ================= WALLET ACTION BUTTONS =================

    private GameSideButton createWalletActionButton(String imagePath) {

        GameSideButton button = new GameSideButton("", imagePath);

        button.setButtonColors(
                new Color(76, 48, 112),
                new Color(105, 70, 148)
        );

        button.setBorderColors(
                new Color(91, 68, 117),
                new Color(174, 135, 218)
        );

        button.setPreferredSize(new Dimension(44, 44));
        button.setMinimumSize(new Dimension(44, 44));
        button.setMaximumSize(new Dimension(44, 44));

        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setIconTextGap(0);

        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ================= PLAYER AVATAR =================

    private String getInitials(String name) {

        if (name == null || name.isBlank()) {
            return "PL";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {

            return parts[0].substring(
                    0,
                    Math.min(2, parts[0].length())
            ).toUpperCase();
        }

        return (
                parts[0].substring(0, 1)
                + parts[1].substring(0, 1)
        ).toUpperCase();
    }

    private JLabel createPlayerAvatar(Player player) {

        JLabel avatar = new JLabel(
                getInitials(player.getNickname()),
                SwingConstants.CENTER
        ) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int w = getWidth();
                int h = getHeight();

                g2.setColor(PURPLE);

                g2.fillRoundRect(
                        0, 0, w, h, 16, 16
                );

                g2.clip(new RoundRectangle2D.Float(
                        0, 0, w, h, 16, 16
                ));

                super.paintComponent(g2);
                g2.dispose();

                Graphics2D borderGraphics
                        = (Graphics2D) g.create();

                borderGraphics.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                borderGraphics.setColor(
                        new Color(126, 91, 165)
                );

                borderGraphics.setStroke(
                        new BasicStroke(1.5f)
                );

                borderGraphics.drawRoundRect(
                        0, 0, w - 1, h - 1, 16, 16
                );

                borderGraphics.dispose();
            }
        };

        avatar.setPreferredSize(new Dimension(52, 52));
        avatar.setMinimumSize(new Dimension(52, 52));

        avatar.setFont(
                new Font("Poppins", Font.BOLD, 17)
        );

        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(false);

        String path = player.getImagePath();

        if (path != null && !path.isBlank()) {

            ImageIcon imageIcon = null;

            File file = new File(path);

            if (file.exists()) {

                imageIcon = new ImageIcon(path);

            } else {

                URL resource = getClass().getResource(path);

                if (resource != null) {
                    imageIcon = new ImageIcon(resource);
                }
            }

            if (imageIcon != null
                    && imageIcon.getIconWidth() > 0) {

                Image image = imageIcon.getImage()
                        .getScaledInstance(
                                52, 52,
                                Image.SCALE_SMOOTH
                        );

                avatar.setText("");
                avatar.setIcon(new ImageIcon(image));
            }
        }

        return avatar;
    }

    // ================= WALLET HISTORY =================

    private void showHistory(Player player) {

        if (walletManager == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Wallet Manager is not connected."
            );

            return;
        }

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Wallet History",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        JPanel content = new JPanel(new MigLayout(
                "fill, insets 22",
                "[grow,fill]",
                "[]8[]5[]15[grow,fill]12[]"
        ));

        content.setBackground(new Color(40, 32, 53));

        JLabel title = new JLabel(
                player.getNickname() + " – Wallet History"
        );

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 20)
        );

        title.setForeground(TEXT);

        JLabel balance = new JLabel(
                String.format(
                        java.util.Locale.US,
                        "NIS %.2f",
                        player.getBalance()
                )
        );

        balance.setFont(
                new Font("Segoe UI", Font.BOLD, 32)
        );

        balance.setForeground(TEXT);

        JLabel balanceTitle = new JLabel("Current Balance");

        balanceTitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        balanceTitle.setForeground(MUTED);

        JPanel transactionsPanel = new JPanel(new MigLayout(
                "fillx, insets 8 0 8 0",
                "[grow,fill]",
                ""
        ));

        transactionsPanel.setBackground(
                new Color(40, 32, 53)
        );

        ArrayList<Transaction> transactions
                = walletManager.getPlayerTransactions(
                        player.getId()
                );

        if (transactions == null || transactions.isEmpty()) {

            JLabel emptyLabel = new JLabel("No transactions yet.");

            emptyLabel.setFont(
                    new Font("Segoe UI", Font.PLAIN, 15)
            );

            emptyLabel.setForeground(MUTED);

            transactionsPanel.add(
                    emptyLabel,
                    "center, gapy 35"
            );

        } else {

            for (int i = transactions.size() - 1; i >= 0; i--) {

                Transaction transaction = transactions.get(i);

                transactionsPanel.add(
                        createTransactionRow(transaction),
                        "growx, wrap"
                );

                if (i > 0) {

                    JPanel separator = new JPanel();

                    separator.setBackground(
                            new Color(83, 70, 99)
                    );

                    transactionsPanel.add(
                            separator,
                            "growx, h 1!, wrap, gaptop 10, gapbottom 10"
                    );
                }
            }
        }

        JScrollPane scrollPane = new JScrollPane(
                transactionsPanel
        );

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(
                new Color(40, 32, 53)
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        styleWalletScrollBar(scrollPane);

        GameSideButton closeButton
                = new GameSideButton("Close", "");

        closeButton.setButtonColors(
                new Color(76, 48, 112),
                new Color(105, 70, 148)
        );

        closeButton.setBorderColors(
                new Color(91, 68, 117),
                new Color(174, 135, 218)
        );

        closeButton.setForeground(Color.WHITE);

        closeButton.setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        closeButton.setPreferredSize(
                new Dimension(100, 40)
        );

        closeButton.addActionListener(
                e -> dialog.dispose()
        );

        content.add(title, "right, wrap");

        content.add(balance, "right, wrap");
        content.add(balanceTitle, "right, wrap");

        JPanel headerDivider = new JPanel();
        headerDivider.setBackground(new Color(83, 70, 99));

        content.add(
                headerDivider,
                "growx, h 1!, wrap, gaptop 12, gapbottom 12"
        );

        content.add(scrollPane, "grow, push, wrap");

        content.add(closeButton, "right, w 100!, h 40!");

        dialog.setContentPane(content);
        dialog.setSize(540, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ================= ADD BALANCE =================

    private void showAddBalanceDialog(Player player) {

        if (walletManager == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Wallet Manager is not connected."
            );

            return;
        }

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Add Balance",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        JPanel content = new JPanel(new MigLayout(
                "fillx, insets 24",
                "[grow,fill]",
                "[]18[]5[]18[]5[]18[]"
        ));

        content.setBackground(new Color(40, 32, 53));

        JLabel title = new JLabel("Add Balance");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 22)
        );

        title.setForeground(TEXT);

        JLabel playerLabel = new JLabel("Player");

        playerLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        playerLabel.setForeground(MUTED);

        CustomTextField playerField = new CustomTextField(
                new Color(54, 44, 68),
                new Color(91, 68, 117),
                new Color(174, 135, 218)
        );

        playerField.setText(
                player.getNickname()
                + " (#P" + player.getId() + ")"
        );

        playerField.setEditable(false);

        playerField.setPreferredSize(
                new Dimension(400, 46)
        );

        JLabel balanceLabel = new JLabel("Current Balance");

        balanceLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        balanceLabel.setForeground(MUTED);

        JLabel balanceValue = new JLabel(
                String.format(
                        java.util.Locale.US,
                        "NIS %.2f",
                        player.getBalance()
                )
        );

        balanceValue.setFont(
                new Font("Segoe UI", Font.BOLD, 25)
        );

        balanceValue.setForeground(TEXT);

        JLabel amountLabel = new JLabel("Amount");

        amountLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        amountLabel.setForeground(MUTED);

        CustomTextField amountField = new CustomTextField(
                new Color(54, 44, 68),
                new Color(91, 68, 117),
                new Color(174, 135, 218)
        );

        amountField.setPlaceholder("Enter amount...");

        amountField.setPreferredSize(
                new Dimension(400, 52)
        );

        GameSideButton confirmButton
                = new GameSideButton("Confirm Top-up", "");

        confirmButton.setButtonColors(
                new Color(76, 48, 112),
                new Color(105, 70, 148)
        );

        confirmButton.setBorderColors(
                new Color(91, 68, 117),
                new Color(174, 135, 218)
        );

        confirmButton.setForeground(Color.WHITE);

        confirmButton.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );

        confirmButton.setPreferredSize(
                new Dimension(400, 50)
        );

        confirmButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        confirmButton.addActionListener(e -> {

            String amountText = amountField.getText().trim();

            if (amountText.isEmpty()) {

                JOptionPane.showMessageDialog(
                        dialog,
                        "Please enter an amount."
                );

                return;
            }

            try {

                double amount = Double.parseDouble(amountText);

                if (!Double.isFinite(amount) || amount <= 0) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "Amount must be greater than zero."
                    );

                    return;
                }

                boolean success = walletManager.addBalance(
                        player.getId(),
                        amount,
                        "Admin Top-up"
                );

                if (success) {

                    // Close the top-up dialog
                    dialog.dispose();

                    // Find the mainFrame window
                    java.awt.Window window =
                            SwingUtilities.getWindowAncestor(this);

                    while (window != null
                            && !(window instanceof mainFrame)) {

                        window = window.getOwner();
                    }

                    // Refresh all balance-related panels
                    if (window instanceof mainFrame) {

                        ((mainFrame) window)
                                .refreshBalanceRelatedPanels();

                    } else {

                        // At least refresh this wallet panel
                        refreshPlayers();
                    }

                    JOptionPane.showMessageDialog(
                            this,
                            "Balance added successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "Could not add balance."
                    );
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        dialog,
                        "Please enter a valid amount."
                );
            }
        });

        content.add(title, "right, wrap");

        content.add(playerLabel, "right, wrap");
        content.add(playerField, "growx, h 46!, wrap");

        content.add(balanceLabel, "right, wrap");
        content.add(balanceValue, "right, wrap");

        content.add(amountLabel, "right, wrap");
        content.add(amountField, "growx, h 52!, wrap");

        content.add(confirmButton, "growx, h 50!, gaptop 8");

        dialog.setContentPane(content);
        dialog.setSize(460, 510);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ================= TRANSACTION ROW =================

    private JPanel createTransactionRow(Transaction transaction) {

        JPanel row = new JPanel(new MigLayout(
                "fillx, insets 10 0 10 0",
                "[grow,fill]push[right]",
                "[]5[]5[]"
        ));

        row.setOpaque(false);

        boolean isAdd = "ADD".equalsIgnoreCase(
                transaction.getType()
        );

        JLabel amount = new JLabel(
                String.format(
                        java.util.Locale.US,
                        "%.2f%s",
                        transaction.getAmount(),
                        isAdd ? "+" : "-"
                )
        );

        amount.setFont(
                new Font("Segoe UI", Font.BOLD, 21)
        );

        amount.setForeground(
                isAdd ? GREEN : RED
        );

        JLabel operationTitle = new JLabel(
                getTransactionTitle(transaction)
        );

        operationTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 17)
        );

        operationTitle.setForeground(TEXT);

        JLabel source = new JLabel(
                getTransactionSource(transaction)
        );

        source.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        source.setForeground(MUTED);

        String dateText = "";

        if (transaction.getDateTime() != null) {

            dateText = transaction.getDateTime().format(
                    DateTimeFormatter.ofPattern(
                            "MMM dd, hh:mm a",
                            java.util.Locale.ENGLISH
                    )
            );
        }

        JLabel date = new JLabel(dateText);

        date.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        date.setForeground(MUTED);

        JPanel info = new JPanel(new MigLayout(
                "insets 0",
                "[right]",
                "[]4[]4[]"
        ));

        info.setOpaque(false);

        info.add(operationTitle, "right, wrap");
        info.add(source, "right, wrap");
        info.add(date, "right");

        row.add(amount, "left");
        row.add(info, "right");

        return row;
    }

    private String getTransactionTitle(Transaction transaction) {

        String source = transaction.getSource();

        if (source == null) {
            return "Wallet Transaction";
        }

        switch (source.toUpperCase()) {

            case "ADMIN":
                return "Balance Top-up";

            case "GAMING":
                return "Gaming Session";

            case "MENU":
                return "Menu Order";

            default:
                return "Wallet Transaction";
        }
    }

    private String getTransactionSource(Transaction transaction) {

        String source = transaction.getSource();

        if (source == null) {
            return "Wallet";
        }

        switch (source.toUpperCase()) {

            case "ADMIN":
                return "Admin";

            case "GAMING":
                return "Hourly Charge";

            case "MENU":
                return "Food & Drinks";

            default:
                return source;
        }
    }

    // ================= SCROLLBAR =================

    private void styleWalletScrollBar(JScrollPane scrollPane) {

        scrollPane.getVerticalScrollBar().setUI(
                new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {

                thumbColor = new Color(105, 70, 148);
                trackColor = new Color(40, 32, 53);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createEmptyButton();
            }

            private JButton createEmptyButton() {

                JButton button = new JButton();

                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));

                return button;
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent c,
                    Rectangle thumbBounds) {

                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(thumbColor);

                g2.fillRoundRect(
                        thumbBounds.x + 3,
                        thumbBounds.y + 2,
                        thumbBounds.width - 6,
                        thumbBounds.height - 4,
                        10, 10
                );

                g2.dispose();
            }
        });
    }
}
