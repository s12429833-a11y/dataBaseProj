package com.mycompany.databaseproj;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.io.File;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.miginfocom.swing.MigLayout;

public class playerPanel2 extends JPanel {

    private ArrayList<Player> players = new ArrayList<>();
    private final PlayerDAO playerDAO = new PlayerDAO();

    private boolean isAdmin;

    private JPanel playersGrid;
    private CustomTextField searchField;

    private JLabel totalPlayersValue;
    private JLabel activePlayersValue;
    private JLabel totalBalanceValue;

    private final Color BG = new Color(15, 19, 43);
    private final Color CARD = new Color(35, 42, 78);
    private final Color PURPLE = new Color(78, 58, 115);
    private final Color LIGHT_PURPLE = new Color(190, 165, 225);
    private final Color MUTED = new Color(174, 170, 200);

    public playerPanel2(boolean isAdmin, ArrayList<Player> players) {

        this.isAdmin = isAdmin;

        // Always load the current data from PostgreSQL.
        // The parameter is kept to preserve compatibility with existing callers.
        this.players = new ArrayList<>();

        setLayout(new MigLayout(
                "insets 25, fillx, top",
                "[grow]",
                "[]"
        ));

        setBackground(BG);

        loadPlayersFromDatabase();
        init();
    }

    // Load players from PostgreSQL through PlayerDAO
    private void loadPlayersFromDatabase() {

        try {
            players = playerDAO.getAllPlayers();

        } catch (SQLException e) {
            e.printStackTrace();
            players = new ArrayList<>();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load players from the database.\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Main UI
    private void init() {

        // Header
        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[]"
        ));

        header.setOpaque(false);

        JLabel title = new JLabel(
                isAdmin
                ? "<html>Players<br>Management</html>"
                : "<html>Welcome Back!</html>"
        );

        title.setFont(new Font("Poppins", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subTitle = new JLabel(
                isAdmin
                ? "Manage your gaming community"
                : "Explore players and your gaming community"
        );

        subTitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        subTitle.setForeground(new Color(170, 170, 195));

        JPanel textPanel = new JPanel(new MigLayout(
                "insets 0, wrap 1",
                "[left]",
                "[]2[]"
        ));

        textPanel.setOpaque(false);

        textPanel.add(title);
        textPanel.add(subTitle);

        header.add(textPanel, "growx");

        if (isAdmin) {

            JButton addPlayer = new JButton("+ Add Player");

            addPlayer.setFont(new Font("Poppins", Font.BOLD, 20));
            addPlayer.setForeground(new Color(170, 140, 225));

            addPlayer.setOpaque(false);
            addPlayer.setContentAreaFilled(false);
            addPlayer.setBorderPainted(false);
            addPlayer.setFocusPainted(false);

            addPlayer.setCursor(new Cursor(Cursor.HAND_CURSOR));
            addPlayer.setPreferredSize(new Dimension(150, 45));

            addPlayer.addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {
                    addPlayer.setForeground(new Color(205, 180, 250));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    addPlayer.setForeground(new Color(170, 140, 225));
                }
            });

            addPlayer.addActionListener(
                    e -> openAddPlayerFrame(null)
            );

            header.add(addPlayer, "right, top");
        }

        add(header, "growx, wrap");

        // Statistics Cards
        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 14",
                "[grow,fill][grow,fill][grow,fill]",
                "[]"
        ));

        cardsPanel.setOpaque(false);

        JPanel totalPlayers = createCard(
                "0", "Total Players", "/images/users.png"
        );

        JPanel activePlayers = createCard(
                "0", "Active Now", "/images/gamepad.png"
        );

        JPanel totalBalance = createCard(
                "NIS 0.00", "Total Balance", "/images/wallet.png"
        );

        totalPlayersValue = findValueLabel(totalPlayers);
        activePlayersValue = findValueLabel(activePlayers);
        totalBalanceValue = findValueLabel(totalBalance);

        cardsPanel.add(totalPlayers, "growx, h 155!");
        cardsPanel.add(activePlayers, "growx, h 155!");

        if (isAdmin) {
            cardsPanel.add(totalBalance, "growx, h 155!");
        }

        add(cardsPanel, "growx, wrap");

        // Search
        JPanel searchPanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow]",
                "[]"
        ));

        searchPanel.setOpaque(false);

        searchField = new CustomTextField();
        searchField.setPlaceholder("Search players...");
        searchField.setIcon("/images/searchIcon.png");

        searchPanel.add(searchField, "growx, h 55!");

        add(searchPanel, "growx, gaptop 20, wrap");

        // Players Grid - Four Cards Per Row
        playersGrid = new JPanel(new MigLayout(
                "insets 0, fillx, gap 14",
                "[grow,fill][grow,fill][grow,fill][grow,fill]",
                "[]"
        ));

        playersGrid.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(playersGrid);

        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        // Purple Scrollbar
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();

        verticalScrollBar.setPreferredSize(new Dimension(8, 0));
        verticalScrollBar.setOpaque(false);

        verticalScrollBar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(155, 115, 205);
                trackColor = new Color(15, 19, 43);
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

                button.setOpaque(false);
                button.setContentAreaFilled(false);
                button.setBorderPainted(false);
                button.setFocusable(false);

                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g,
                    JComponent c,
                    Rectangle trackBounds) {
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

                g2.setColor(new Color(155, 115, 205));

                g2.fillRoundRect(
                        thumbBounds.x + 1,
                        thumbBounds.y + 2,
                        thumbBounds.width - 2,
                        thumbBounds.height - 4,
                        10,
                        10
                );

                g2.dispose();
            }
        });

        add(scrollPane, "grow, push, gaptop 20");

        // Search Listener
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

        refreshPlayers();
    }

    // Find Statistics Value Label
    private JLabel findValueLabel(JPanel card) {

        for (Component component : card.getComponents()) {

            if (component instanceof JLabel) {

                JLabel label = (JLabel) component;

                if (label.getFont().getSize() == 30) {
                    return label;
                }
            }
        }

        return new JLabel("0");
    }

    // Statistics Card
    private JPanel createCard(
            String value,
            String description,
            String imagePath) {

        JPanel card = new JPanel(new MigLayout(
                "insets 16, fill, wrap 1",
                "[grow]",
                "[]push[]2[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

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

        JLabel icon = new JLabel();

        URL imageURL = getClass().getResource(imagePath);

        if (imageURL != null) {

            ImageIcon original = new ImageIcon(imageURL);

            Image scaled = original.getImage().getScaledInstance(
                    25, 25,
                    Image.SCALE_SMOOTH
            );

            icon.setIcon(new ImageIcon(scaled));
        }

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(new Font("Poppins", Font.BOLD, 30));
        valueLabel.setForeground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(new Font("Poppins", Font.PLAIN, 13));
        descriptionLabel.setForeground(new Color(174, 183, 220));

        card.add(icon, "right");
        card.add(valueLabel, "right");
        card.add(descriptionLabel, "right");

        return card;
    }

    // Player Card
    private JPanel createPlayerCard(Player player) {

        JPanel card = new JPanel(new MigLayout(
                "insets 15, fillx, wrap 1",
                "[grow]",
                "[]10[]10[]push[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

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

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(155, 125, 220));

                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.setClip(new Ellipse2D.Float(
                        0, 0, getWidth(), getHeight()
                ));

                super.paintComponent(g2);

                g2.dispose();
            }
        };

        avatar.setPreferredSize(new Dimension(52, 52));
        avatar.setHorizontalAlignment(JLabel.CENTER);
        avatar.setVerticalAlignment(JLabel.CENTER);
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("Poppins", Font.BOLD, 16));

        URL imageURL = null;

        if (player.getImagePath() != null
                && !player.getImagePath().isBlank()) {

            imageURL = getClass().getResource(player.getImagePath());

            if (imageURL == null) {
                File imageFile = new File(player.getImagePath());

                if (imageFile.exists()) {
                    ImageIcon original = new ImageIcon(
                            imageFile.getAbsolutePath()
                    );

                    Image scaled = original.getImage().getScaledInstance(
                            52, 52, Image.SCALE_SMOOTH
                    );

                    avatar.setIcon(new ImageIcon(scaled));
                }
            }
        }

        if (imageURL != null) {

            ImageIcon original = new ImageIcon(imageURL);

            Image scaled = original.getImage().getScaledInstance(
                    52, 52, Image.SCALE_SMOOTH
            );

            avatar.setIcon(new ImageIcon(scaled));

        } else if (avatar.getIcon() == null) {

            avatar.setText(
                    player.getNickname().isEmpty()
                    ? "?"
                    : player.getNickname().substring(0, 1).toUpperCase()
            );
        }

        // Player Information
        JPanel playerInfo = new JPanel(new MigLayout(
                "insets 0, wrap 1",
                "[left]",
                "[]2[]"
        ));

        playerInfo.setOpaque(false);

        JLabel playerName = new JLabel(player.getNickname());

        playerName.setFont(new Font("Poppins", Font.BOLD, 17));
        playerName.setForeground(Color.WHITE);

        // Status
        JPanel statusPanel = new JPanel(new MigLayout(
                "insets 0, gap 5",
                "[]5[]",
                "[]"
        ));

        statusPanel.setOpaque(false);

        JLabel statusDot = new JLabel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                        player.isActive()
                        ? new Color(75, 215, 165)
                        : new Color(135, 143, 165)
                );

                g2.fillOval(0, 0, 9, 9);

                g2.dispose();
            }
        };

        statusDot.setPreferredSize(new Dimension(9, 9));

        JLabel statusText = new JLabel(
                player.isActive() ? "Active" : "Offline"
        );

        statusText.setFont(new Font("Poppins", Font.PLAIN, 12));

        statusText.setForeground(
                player.isActive()
                ? new Color(89, 214, 184)
                : new Color(174, 183, 220)
        );

        statusPanel.add(statusDot, "w 9!, h 9!");
        statusPanel.add(statusText);

        playerInfo.add(playerName);
        playerInfo.add(statusPanel);

        JLabel more = new JLabel("•••");

        more.setFont(new Font("Poppins", Font.BOLD, 16));
        more.setForeground(new Color(174, 183, 220));

        header.add(avatar, "w 52!, h 52!");
        header.add(playerInfo, "growx");
        header.add(more, "right, top");

        card.add(header, "growx, wrap");

        // Separator
        JSeparator separator = new JSeparator();

        separator.setForeground(new Color(75, 88, 125));

        card.add(separator, "growx, h 1!, wrap");

        // Player ID
        JLabel idLabel = new JLabel(
                "PLAYER ID: " + String.format("%03d", player.getId())
        );

        idLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
        idLabel.setForeground(new Color(174, 183, 220));

        card.add(idLabel, "right, wrap");

        // Admin Information Only
        if (isAdmin) {

            JPanel balancePanel = new JPanel(new MigLayout(
                    "insets 0, fillx",
                    "[grow][]",
                    "[]"
            ));

            balancePanel.setOpaque(false);

            JLabel balanceValue = new JLabel(
                    String.format("NIS %.2f", player.getBalance())
            );

            balanceValue.setFont(new Font("Poppins", Font.BOLD, 22));
            balanceValue.setForeground(new Color(88, 197, 232));

            JLabel balanceText = new JLabel("Balance");

            balanceText.setFont(new Font("Poppins", Font.PLAIN, 12));
            balanceText.setForeground(new Color(174, 183, 220));

            balancePanel.add(balanceValue);
            balancePanel.add(balanceText, "right");

            card.add(balancePanel, "growx, wrap");

            JLabel phoneLabel = new JLabel(
                    "Phone: " + player.getPhoneNum()
            );

            phoneLabel.setFont(new Font("Poppins", Font.PLAIN, 12));
            phoneLabel.setForeground(new Color(174, 183, 220));

            card.add(phoneLabel, "wrap");
        }

        // Buttons
        JPanel buttonsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 7",
                "[grow]",
                "[] []"
        ));

        buttonsPanel.setOpaque(false);

        // Details Button
        GameSideButton detailsButton = new GameSideButton("Details", "");

        detailsButton.setButtonColors(
                new Color(48, 35, 79),
                new Color(76, 55, 120)
        );

        detailsButton.setBorderColors(
                new Color(145, 105, 220),
                new Color(185, 155, 245)
        );

        detailsButton.setFont(new Font("Poppins", Font.BOLD, 14));
        detailsButton.setForeground(Color.WHITE);
        detailsButton.setPreferredSize(new Dimension(200, 46));

        detailsButton.addActionListener(e -> {
            // Details action will be added later
        });

        buttonsPanel.add(
                detailsButton,
                "w 220!, h 46!, center"
        );

        // Edit and Delete
        if (isAdmin) {

            JPanel actionsPanel = new JPanel(new MigLayout(
                    "insets 0, gap 25",
                    "[][]",
                    "[]"
            ));

            actionsPanel.setOpaque(false);

            JButton editButton = new JButton("Edit");
            JButton deleteButton = new JButton("Delete");

            editButton.setIcon(new ActionIcon(true, new Color(190, 165, 225)));
            deleteButton.setIcon(new ActionIcon(false, new Color(235, 125, 145)));

            editButton.setIconTextGap(7);
            deleteButton.setIconTextGap(7);

            styleTextActionButton(
                    editButton,
                    new Color(190, 165, 225),
                    new Color(225, 205, 250)
            );

            styleTextActionButton(
                    deleteButton,
                    new Color(235, 125, 145),
                    new Color(255, 165, 180)
            );

            editButton.addActionListener(
                    e -> openAddPlayerFrame(player)
            );

            deleteButton.addActionListener(
                    e -> deletePlayer(player)
            );

            actionsPanel.add(editButton);
            actionsPanel.add(deleteButton);

            buttonsPanel.add(actionsPanel, "center");
        }

        card.add(buttonsPanel, "growx");

        return card;
    }

    // Custom Edit / Delete Icons
    private class ActionIcon implements Icon {

        private final boolean edit;
        private final Color iconColor;

        public ActionIcon(boolean edit, Color iconColor) {
            this.edit = edit;
            this.iconColor = iconColor;
        }

        @Override
        public int getIconWidth() {
            return 15;
        }

        @Override
        public int getIconHeight() {
            return 15;
        }

        @Override
        public void paintIcon(
                Component c,
                Graphics g,
                int x,
                int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(iconColor);
            g2.setStroke(new BasicStroke(
                    1.6f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            if (edit) {

                // Pencil
                g2.drawLine(x + 3, y + 12, x + 11, y + 4);
                g2.drawLine(x + 2, y + 13, x + 5, y + 12);
                g2.drawLine(x + 11, y + 4, x + 12, y + 5);
                g2.drawLine(x + 9, y + 3, x + 12, y + 6);

            } else {

                // Trash Can
                g2.drawLine(x + 3, y + 4, x + 12, y + 4);
                g2.drawLine(x + 5, y + 2, x + 10, y + 2);
                g2.drawLine(x + 4, y + 5, x + 5, y + 13);
                g2.drawLine(x + 11, y + 5, x + 10, y + 13);
                g2.drawLine(x + 5, y + 13, x + 10, y + 13);
                g2.drawLine(x + 7, y + 6, x + 7, y + 11);
                g2.drawLine(x + 9, y + 6, x + 9, y + 11);
            }

            g2.dispose();
        }
    }

    // Edit / Delete Button Style
    private void styleTextActionButton(
            JButton button,
            Color normalColor,
            Color hoverColor) {

        button.setFont(new Font("Poppins", Font.BOLD, 12));
        button.setForeground(normalColor);

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(normalColor);
            }
        });
    }

    // Delete Player from PostgreSQL
    private void deletePlayer(Player player) {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                + player.getNickname() + "?",
                "Delete Player",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean deleted = playerDAO.deletePlayer(player.getId());

            if (deleted) {
                loadPlayersFromDatabase();
                refreshPlayers();
                refreshWalletIfAvailable();

                JOptionPane.showMessageDialog(
                        this,
                        "Player deleted successfully!",
                        "Delete Player",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Player was not found in the database!",
                        "Delete Player",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to delete player.\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Refresh the wallet panel when this panel is inside mainFrame
    private void refreshWalletIfAvailable() {
        java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof mainFrame) {
            ((mainFrame) window).refreshWalletPanel();
        }
    }

    // Refresh Players
  
public void refreshPlayers() {

    // تحميل أحدث بيانات اللاعبين من PostgreSQL
    loadPlayersFromDatabase();

    playersGrid.removeAll();

    String searchText = searchField.getText()
            .trim()
            .toLowerCase();

    int count = 0;

    for (Player player : players) {

        String nickname = player.getNickname() == null
                ? ""
                : player.getNickname().toLowerCase();

        boolean matchesSearch = nickname.contains(searchText)
                || String.valueOf(player.getId()).contains(searchText);

        if (matchesSearch) {

            count++;

            playersGrid.add(
                    createPlayerCard(player),
                    "growx, h " + (isAdmin ? "285!" : "220!")
                    + (count % 4 == 0 ? ", wrap" : "")
            );
        }
    }

    updateStatistics();

    playersGrid.revalidate();
    playersGrid.repaint();
}
    // Update Statistics
    private void updateStatistics() {

        int activeCount = 0;
        double totalBalance = 0;

        for (Player player : players) {

            if (player.isActive()) {
                activeCount++;
            }

            totalBalance += player.getBalance();
        }

        totalPlayersValue.setText(String.valueOf(players.size()));
        activePlayersValue.setText(String.valueOf(activeCount));

        if (isAdmin) {
            totalBalanceValue.setText(
                    String.format("NIS %.2f", totalBalance)
            );
        }
    }

    // Generate New ID
    private int generateNewID() {

        int newID = 1;

        for (Player player : players) {

            if (player.getId() >= newID) {
                newID = player.getId() + 1;
            }
        }

        return newID;
    }

    // Hash Password
    private String hashPassword(String password) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    password.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }

    // Add / Edit Player Frame
    private void openAddPlayerFrame(Player editingPlayer) {

        boolean isEditing = editingPlayer != null;

        JFrame playerFrame = new JFrame(
                isEditing ? "Edit Player" : "Add New Player"
        );

        playerFrame.setSize(460, 760);
        playerFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        playerFrame.setLocationRelativeTo(null);
        playerFrame.setResizable(false);

        JPanel panel = new JPanel(new MigLayout(
                "fillx, wrap 1, insets 22 30 22 30, gapy 6",
                "[grow,fill]"
        ));

        panel.setBackground(BG);

        // Title
        JLabel title = new JLabel(
                isEditing ? "Edit Player" : "Add New Player"
        );

        title.setFont(new Font("Poppins", Font.BOLD, 23));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                isEditing
                ? "Update player information"
                : "Enter the player information"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        panel.add(title);
        panel.add(subtitle, "gapbottom 8");

        // Player ID
        int playerID = isEditing
                ? editingPlayer.getId()
                : 0;

        JLabel idLabel = createFormLabel("Player ID");

        CustomTextField2 idField = new CustomTextField2();

        idField.setText(isEditing
                ? String.valueOf(playerID)
                : "Auto-generated");
        idField.setEditable(false);
        idField.setFocusable(false);
        idField.setBackgroundColor(CARD);
        idField.setBorderColor(CARD);
        idField.setPreferredSize(new Dimension(150, 35));

        panel.add(idLabel);
        panel.add(idField, "h 38!, gapbottom 4");

        // Nickname
        JLabel nameLabel = createFormLabel("Nickname");

        CustomTextField2 nameField = new CustomTextField2();

        nameField.setPlaceholder("Enter player nickname");
        nameField.setBackgroundColor(CARD);
        nameField.setBorderColor(new Color(100, 85, 135));
        nameField.setFocusColor(LIGHT_PURPLE);
        nameField.setPreferredSize(new Dimension(150, 35));

        if (isEditing) {
            nameField.setText(editingPlayer.getNickname());
        }

        panel.add(nameLabel);
        panel.add(nameField, "h 38!, gapbottom 4");

        // Phone
        JLabel phoneLabel = createFormLabel("Phone Number");

        CustomTextField2 phoneField = new CustomTextField2();

        phoneField.setPlaceholder("Enter phone number");
        phoneField.setBackgroundColor(CARD);
        phoneField.setBorderColor(new Color(100, 85, 135));
        phoneField.setFocusColor(LIGHT_PURPLE);
        phoneField.setPreferredSize(new Dimension(150, 35));

        if (isEditing) {
            phoneField.setText(editingPlayer.getPhoneNum());
        }

        panel.add(phoneLabel);
        panel.add(phoneField, "h 38!, gapbottom 4");

        // Password - Add Only
        final CustomPasswordField passwordField;

        if (!isEditing) {

            JLabel passwordLabel = createFormLabel("Password");

            passwordField = new CustomPasswordField();

            passwordField.setPlaceholder("Enter password");
            passwordField.setBackgroundColor(CARD);
            passwordField.setBorderColor(new Color(100, 85, 135));
            passwordField.setFocusColor(LIGHT_PURPLE);

            passwordField.setBackground(CARD);
            passwordField.setForeground(Color.WHITE);
            passwordField.setCaretColor(Color.WHITE);
            passwordField.setOpaque(true);

            passwordField.setPreferredSize(new Dimension(150, 38));

            panel.add(passwordLabel);
            panel.add(passwordField, "h 38!, gapbottom 4");

        } else {

            passwordField = null;
        }

        // Balance
        JLabel balanceLabel = createFormLabel("Balance");

        CustomTextField2 balanceField = new CustomTextField2();

        balanceField.setPlaceholder("Enter balance");
        balanceField.setBackgroundColor(CARD);
        balanceField.setBorderColor(new Color(100, 85, 135));
        balanceField.setFocusColor(LIGHT_PURPLE);
        balanceField.setPreferredSize(new Dimension(150, 35));

        if (isEditing) {
            balanceField.setText(
                    String.valueOf(editingPlayer.getBalance())
            );
        } else {
            balanceField.setText("0.0");
        }

        panel.add(balanceLabel);
        panel.add(balanceField, "h 38!, gapbottom 4");

        // Image Selection
        JLabel imageLabel = createFormLabel("Player Image");

        JPanel imagePanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[]"
        ));

        imagePanel.setOpaque(false);

        JLabel imagePreview = new JLabel("No image selected");

        imagePreview.setFont(new Font("Poppins", Font.PLAIN, 11));
        imagePreview.setForeground(MUTED);

        GameSideButton chooseImage = new GameSideButton("Choose Image", "");

        chooseImage.setButtonColors(
                new Color(48, 35, 79),
                new Color(76, 55, 120)
        );

        chooseImage.setBorderColors(
                new Color(145, 105, 220),
                new Color(185, 155, 245)
        );

        chooseImage.setFont(new Font("Poppins", Font.BOLD, 10));
        chooseImage.setForeground(Color.WHITE);
        chooseImage.setPreferredSize(new Dimension(125, 35));

        final String[] selectedImagePath = {
            isEditing ? editingPlayer.getImagePath() : ""
        };

        if (isEditing
                && selectedImagePath[0] != null
                && !selectedImagePath[0].isBlank()) {

            File imageFile = new File(selectedImagePath[0]);

            if (imageFile.exists()) {
                showImagePreview(imagePreview, imageFile);
            } else {
                imagePreview.setText("Current image saved in resources");
            }
        }

        chooseImage.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setDialogTitle("Choose Player Image");

            chooser.setFileFilter(
                    new FileNameExtensionFilter(
                            "Images", "png", "jpg", "jpeg"
                    )
            );

            int result = chooser.showOpenDialog(playerFrame);

            if (result == JFileChooser.APPROVE_OPTION) {

                File file = chooser.getSelectedFile();

                selectedImagePath[0] = file.getAbsolutePath();

                showImagePreview(imagePreview, file);
            }
        });

        imagePanel.add(imagePreview, "growx");
        imagePanel.add(chooseImage);

        panel.add(imageLabel);
        panel.add(imagePanel, "h 45!, gapbottom 6");

        // Active Status
        JLabel statusLabel = createFormLabel("Player Status");

        JPanel statusPanel = new JPanel(new MigLayout(
                "insets 0, gap 10",
                "[grow][grow]",
                "[]"
        ));

        statusPanel.setOpaque(false);

        GameSideButton activeButton = new GameSideButton("Active", "");
        GameSideButton inactiveButton = new GameSideButton("Inactive", "");

        ButtonGroup statusGroup = new ButtonGroup();

        statusGroup.add(activeButton);
        statusGroup.add(inactiveButton);

        styleChoiceButton(activeButton);
        styleChoiceButton(inactiveButton);

        activeButton.setForeground(new Color(110, 225, 175));
        inactiveButton.setForeground(new Color(245, 145, 155));

        if (isEditing) {

            if (editingPlayer.isActive()) {
                activeButton.setSelected(true);
            } else {
                inactiveButton.setSelected(true);
            }

        } else {

            activeButton.setSelected(true);
        }

        statusPanel.add(activeButton, "growx, h 35!");
        statusPanel.add(inactiveButton, "growx, h 35!");

        panel.add(statusLabel);
        panel.add(statusPanel, "growx, gapbottom 12");

        // Save / Cancel Buttons
        JPanel buttonsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 10",
                "[grow][grow]",
                "[]"
        ));

        buttonsPanel.setOpaque(false);

        JButton saveButton = new JButton(
                isEditing ? "Save Changes" : "Save Player"
        );

        styleMainButton(saveButton);

        JButton cancelButton = new JButton("Cancel");

        styleCancelButton(cancelButton);

        saveButton.addActionListener(e -> {

            String nickname = nameField.getText().trim();
            String phone = phoneField.getText().trim();

            String password = isEditing
                    ? ""
                    : new String(passwordField.getPassword()).trim();

            String balanceText = balanceField.getText().trim();

            boolean active = activeButton.isSelected();

            if (nickname.isEmpty()
                    || phone.isEmpty()
                    || balanceText.isEmpty()
                    || (!isEditing && password.isEmpty())
                    || (!activeButton.isSelected()
                    && !inactiveButton.isSelected())) {

                JOptionPane.showMessageDialog(
                        playerFrame,
                        "Please fill all required fields!",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            double balance;

            try {

                balance = Double.parseDouble(balanceText);

                if (balance < 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        playerFrame,
                        "Please enter a valid balance!",
                        "Invalid Balance",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            try {

                if (isEditing) {

                    // Update existing player in PostgreSQL
                    editingPlayer.setNickname(nickname);
                    editingPlayer.setPhoneNum(phone);
                    editingPlayer.setBalance(balance);
                    editingPlayer.setActive(active);

                    // Password is not changed during editing.
                    if (selectedImagePath[0] != null) {
                        editingPlayer.setImagePath(selectedImagePath[0]);
                    }

                    boolean updated = playerDAO.updatePlayer(editingPlayer);

                    if (!updated) {
                        JOptionPane.showMessageDialog(
                                playerFrame,
                                "Player was not found in the database!",
                                "Update Player",
                                JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }

                } else {

                    // Insert new player. PostgreSQL generates player_id.
                    Player newPlayer = new Player(
                            0,
                            nickname,
                            hashPassword(password),
                            phone,
                            balance,
                            selectedImagePath[0] == null
                                    ? ""
                                    : selectedImagePath[0],
                            active
                    );

                    int generatedId = playerDAO.addPlayer(newPlayer);

                    if (generatedId == -1) {
                        JOptionPane.showMessageDialog(
                                playerFrame,
                                "Failed to add player!",
                                "Add Player",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }
                }

                // Reload database data so the UI shows the saved values.
                loadPlayersFromDatabase();
                refreshPlayers();
                refreshWalletIfAvailable();

                JOptionPane.showMessageDialog(
                        playerFrame,
                        isEditing
                                ? "Player updated successfully!"
                                : "Player added successfully!",
                        "Players",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                        playerFrame,
                        "Database operation failed!\n" + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            playerFrame.dispose();
        });

        cancelButton.addActionListener(
                e -> playerFrame.dispose()
        );

        buttonsPanel.add(saveButton, "growx, h 40!");
        buttonsPanel.add(cancelButton, "growx, h 40!");

        panel.add(buttonsPanel, "growx, gaptop 10");

        playerFrame.setContentPane(panel);
        playerFrame.setVisible(true);
    }

    // Form Label
    private JLabel createFormLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Poppins", Font.BOLD, 12));
        label.setForeground(LIGHT_PURPLE);

        return label;
    }

    // Save Button Style
    private void styleMainButton(JButton button) {

        button.setFont(new Font("Poppins", Font.BOLD, 12));

        button.setForeground(new Color(190, 165, 225));

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(225, 205, 250));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(new Color(190, 165, 225));
            }
        });
    }

    // Cancel Button Style
    private void styleCancelButton(JButton button) {

        button.setFont(new Font("Poppins", Font.BOLD, 12));

        button.setForeground(new Color(235, 125, 145));

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(255, 165, 180));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(new Color(235, 125, 145));
            }
        });
    }

    // Choice Button Style
    private void styleChoiceButton(GameSideButton button) {

        button.setFont(new Font("Poppins", Font.BOLD, 11));

        button.setButtonColors(
                new Color(38, 32, 65),
                new Color(65, 50, 95)
        );

        button.setBorderColors(
                new Color(100, 85, 135),
                LIGHT_PURPLE
        );

        button.setForeground(Color.WHITE);
    }

    // Image Preview
    private void showImagePreview(JLabel label, File file) {

        ImageIcon original = new ImageIcon(file.getAbsolutePath());

        Image scaled = original.getImage().getScaledInstance(
                40, 40,
                Image.SCALE_SMOOTH
        );

        label.setIcon(new ImageIcon(scaled));
        label.setText("");
    }
}