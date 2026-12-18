
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Font;
import java.math.RoundingMode;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import net.miginfocom.swing.MigLayout;

public class ComputersPanel extends javax.swing.JPanel {

    private final Color background = new Color(15, 18, 43);
    private final Color cardColor = new Color(39, 44, 76);
    private final Color purple = new Color(105, 66, 151);
    private final Color muted = new Color(170, 170, 195);
    private final Color cyan = new Color(114, 229, 255);

    private int totalPCs;
    private int availablePCs;
    private int inUsePCs;

    private final ArrayList<Computer> computers = new ArrayList<>();

    private final ComputerDAO computerDAO = new ComputerDAO();

    private final JPanel computersHolder =
            new JPanel(new java.awt.BorderLayout());

    private final JPanel statsHolder =
            new JPanel(new java.awt.BorderLayout());

    private JScrollPane computersScroll;

    private final WalletManager walletManager;
    private final SessionManager sessionManager;

    public ComputersPanel(
            WalletManager walletManager,
            SessionManager sessionManager) {

        initComponents();

        this.walletManager = walletManager;
        this.sessionManager = sessionManager;

        setLayout(new MigLayout(
                "fill, insets 0 5 5 5, wrap 1",
                "[grow, fill]",
                "[]"
        ));

        setBackground(background);

        computersHolder.setOpaque(false);
        statsHolder.setOpaque(false);

        computersScroll = new JScrollPane(computersHolder);

        computersScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        computersScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        computersScroll.setBorder(BorderFactory.createEmptyBorder());
        computersScroll.setOpaque(false);
        computersScroll.setBackground(background);

        computersScroll.getViewport().setOpaque(false);
        computersScroll.getViewport().setBackground(background);

        JScrollBar verticalBar =
                computersScroll.getVerticalScrollBar();

        verticalBar.setPreferredSize(
                new java.awt.Dimension(8, 0)
        );

        verticalBar.setUnitIncrement(18);
        verticalBar.setOpaque(false);
        verticalBar.setBorder(BorderFactory.createEmptyBorder());

        verticalBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(155, 115, 205);
                trackColor = background;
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

                button.setPreferredSize(
                        new java.awt.Dimension(0, 0)
                );

                button.setMinimumSize(
                        new java.awt.Dimension(0, 0)
                );

                button.setMaximumSize(
                        new java.awt.Dimension(0, 0)
                );

                return button;
            }

            @Override
            protected void paintTrack(
                    java.awt.Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds) {
                // Transparent track
            }

            @Override
            protected void paintThumb(
                    java.awt.Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds) {

                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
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
                        8,
                        8
                );

                g2.dispose();
            }
        });

        // Header
        add(createComputersHeader(computers), "growx");

        // Statistics container
        add(statsHolder, "growx");

        // Filters
        add(createComputerFiltersPanel(computers), "growx");

        // Computer cards
        updateCardsHolder(computers);

        add(computersScroll, "grow");

        // Load computers from PostgreSQL
        refreshComputers();
    }

    // Load computers from database and refresh the screen
    public void refreshComputers() {

        ArrayList<Computer> databaseComputers =
                computerDAO.getAllComputers();

        computers.clear();
        computers.addAll(databaseComputers);

        calculateStatistics();

        statsHolder.removeAll();

        statsHolder.add(
                createComputerStatsPanel(
                        totalPCs,
                        availablePCs,
                        inUsePCs
                ),
                java.awt.BorderLayout.CENTER
        );

        statsHolder.revalidate();
        statsHolder.repaint();

        updateCardsHolder(computers);
    }

    // Calculate statistics from the loaded computers
    private void calculateStatistics() {

        totalPCs = computers.size();
        availablePCs = 0;
        inUsePCs = 0;

        for (Computer computer : computers) {

            if (computer.getStatus() == ComputerStatus.AVAILABLE) {
                availablePCs++;
            }

            if (computer.getStatus() == ComputerStatus.IN_USE) {
                inUsePCs++;
            }
        }
    }

    private void updateCardsHolder(ArrayList<Computer> computers) {

        computersHolder.removeAll();

        computersHolder.add(
                createComputerCardsPanel(computers),
                java.awt.BorderLayout.CENTER
        );

        computersHolder.revalidate();
        computersHolder.repaint();
    }

    private JPanel createComputersHeader(
            ArrayList<Computer> computers) {

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow][][]",
                "[][]"
        ));

        header.setOpaque(false);

        JLabel title = new JLabel("Computers");

        title.setFont(new Font("Poppins", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage your gaming PCs");

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        subtitle.setForeground(muted);

        GameSideButton addComputer =
                new GameSideButton("+ ", " ");

        addComputer.setButtonColors(
                new Color(65, 39, 98),
                new Color(85, 52, 120)
        );

        addComputer.setBorderColors(
                new Color(98, 61, 140),
                new Color(190, 155, 230)
        );

        addComputer.setForeground(Color.WHITE);
        addComputer.setFont(new Font("Poppins", Font.PLAIN, 22));
        addComputer.setHorizontalAlignment(SwingConstants.CENTER);

        addComputer.setPreferredSize(
                new java.awt.Dimension(50, 50)
        );

        GameSideButton editComputer =
                new GameSideButton("", " ");

        editComputer.setButtonColors(
                new Color(65, 39, 98),
                new Color(85, 52, 120)
        );

        editComputer.setBorderColors(
                new Color(105, 75, 140),
                new Color(190, 155, 230)
        );

        editComputer.setPreferredSize(
                new java.awt.Dimension(50, 50)
        );

        editComputer.setHorizontalAlignment(SwingConstants.CENTER);
        editComputer.setVerticalAlignment(SwingConstants.CENTER);
        editComputer.setIconTextGap(0);
        editComputer.setToolTipText("Edit Computer");
        editComputer.setIcon(createPencilIcon());

        header.add(title, "cell 0 0, left");
        header.add(subtitle, "cell 0 1, left");
        header.add(addComputer, "cell 1 0 1 2, right, center");
        header.add(editComputer, "cell 2 0 1 2, right, center");

        addComputer.addActionListener(e -> {
            openComputerForm(false);
            addComputer.setSelected(false);
        });

        editComputer.addActionListener(e -> {
            openComputerForm(true);
            editComputer.setSelected(false);
        });

        return header;
    }

    private void openComputerForm(boolean editMode) {

        ComuterFormFrame frame =
                new ComuterFormFrame(computers, editMode);

        frame.addWindowListener(
                new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosed(
                    java.awt.event.WindowEvent e) {

                // Reload the latest data from PostgreSQL
                refreshComputers();
            }
        });

        frame.pack();

        frame.setLocationRelativeTo(
                javax.swing.SwingUtilities.getWindowAncestor(this)
        );

        frame.setVisible(true);
    }

    private javax.swing.Icon createPencilIcon() {

        return new javax.swing.Icon() {

            @Override
            public int getIconWidth() {
                return 26;
            }

            @Override
            public int getIconHeight() {
                return 26;
            }

            @Override
            public void paintIcon(
                    java.awt.Component component,
                    java.awt.Graphics g,
                    int x,
                    int y) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(215, 195, 245));

                g2.setStroke(new java.awt.BasicStroke(
                        2.3f,
                        java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND
                ));

                g2.rotate(
                        -Math.PI / 4,
                        x + 13,
                        y + 13
                );

                g2.drawRoundRect(x + 10, y + 4, 6, 16, 2, 2);
                g2.drawLine(x + 10, y + 18, x + 13, y + 22);
                g2.drawLine(x + 16, y + 18, x + 13, y + 22);

                g2.dispose();
            }
        };
    }

    private JPanel createComputerStatCard(
            int number,
            String caption,
            Color numberColor) {

        JPanel card = new JPanel(new MigLayout(
                "insets 10, fillx, wrap 1",
                "[grow, right]",
                "[]4[]"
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
                        0,
                        0,
                        getWidth() - 1,
                        getHeight() - 1,
                        18,
                        18
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        JLabel numberLabel =
                new JLabel(String.format("%02d", number));

        numberLabel.setFont(
                new Font("Poppins", Font.BOLD, 24)
        );

        numberLabel.setForeground(numberColor);

        JLabel captionLabel = new JLabel(caption);

        captionLabel.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        captionLabel.setForeground(muted);

        card.add(numberLabel, "right");
        card.add(captionLabel, "right");

        return card;
    }

    private JPanel createComputerStatsPanel(
            int totalPCs,
            int availablePCs,
            int inUsePCs) {

        JPanel statsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow, fill][grow, fill][grow, fill]",
                "[]"
        ));

        statsPanel.setOpaque(false);

        statsPanel.add(
                createComputerStatCard(
                        inUsePCs,
                        "In Use",
                        new Color(240, 185, 100)
                ),
                "growx, h 90!"
        );

        statsPanel.add(
                createComputerStatCard(
                        availablePCs,
                        "Available",
                        new Color(75, 205, 165)
                ),
                "growx, h 90!"
        );

        statsPanel.add(
                createComputerStatCard(
                        totalPCs,
                        "Total PCs",
                        Color.WHITE
                ),
                "growx, h 90!"
        );

        return statsPanel;
    }

    private JPanel createComputerFiltersPanel(
            ArrayList<Computer> computers) {

        JPanel filters = new JPanel(new MigLayout(
                "insets 0, fillx, gap 6",
                "[grow, fill][grow, fill][grow, fill][grow, fill]",
                "[]"
        ));

        filters.setOpaque(false);

        GameSideButton all =
                new GameSideButton("All PCs", " ");

        GameSideButton available =
                new GameSideButton("Available", " ");

        GameSideButton inUse =
                new GameSideButton("In Use", " ");

        GameSideButton maintenance =
                new GameSideButton("Maintenance", " ");

        GameSideButton[] buttons = {
            all, available, inUse, maintenance
        };

        ButtonGroup group = new ButtonGroup();

        for (GameSideButton button : buttons) {

            button.setButtonColors(
                    cardColor,
                    new Color(65, 39, 98)
            );

            button.setBorderColors(
                    new Color(52, 59, 91),
                    new Color(190, 155, 230)
            );

            button.setForeground(Color.WHITE);

            button.setFont(
                    new Font("Poppins", Font.PLAIN, 13)
            );

            group.add(button);

            filters.add(button, "growx, h 46!");
        }

        all.addActionListener(e ->
                updateCardsHolder(computers)
        );

        available.addActionListener(e ->
                updateComputerCardsByStatus(
                        computers,
                        ComputerStatus.AVAILABLE
                )
        );

        inUse.addActionListener(e ->
                updateComputerCardsByStatus(
                        computers,
                        ComputerStatus.IN_USE
                )
        );

        maintenance.addActionListener(e ->
                updateComputerCardsByStatus(
                        computers,
                        ComputerStatus.MAINTENANCE
                )
        );

        all.setSelected(true);

        return filters;
    }

    private void updateComputerCardsByStatus(
            ArrayList<Computer> computers,
            ComputerStatus wantedStatus) {

        ArrayList<Computer> filteredComputers =
                new ArrayList<>();

        for (Computer computer : computers) {

            if (computer.getStatus() == wantedStatus) {
                filteredComputers.add(computer);
            }
        }

        updateCardsHolder(filteredComputers);
    }

    private JPanel createComputerCard(Computer computer) {

        JPanel card = new JPanel(new MigLayout(
                "insets 9, fillx, wrap 1",
                "[grow, fill]",
                "[]9[]3[]8[]"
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
                        0,
                        0,
                        getWidth() - 1,
                        getHeight() - 1,
                        18,
                        18
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        card.setOpaque(false);

        card.setPreferredSize(
                new java.awt.Dimension(250, 200)
        );

        String statusText;
        Color statusBackground;
        Color statusForeground;
        String buttonText;

        if (computer.getStatus() == ComputerStatus.AVAILABLE) {

            statusText = "Available";
            statusBackground = new Color(20, 73, 58);
            statusForeground = new Color(40, 205, 135);
            buttonText = "Start Session";

        } else if (computer.getStatus() == ComputerStatus.IN_USE) {

            statusText = "In Use";
            statusBackground = new Color(78, 46, 48);
            statusForeground = new Color(245, 130, 75);
            buttonText = "View Details";

        } else {

            statusText = "Maintenance";
            statusBackground = new Color(75, 48, 59);
            statusForeground = new Color(220, 115, 135);
            buttonText = "Set Available";
        }

        JLabel statusLabel = new JLabel(
                statusText,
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

                g2.setColor(statusBackground);

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        20,
                        20
                );

                g2.setFont(getFont());
                g2.setColor(statusForeground);

                java.awt.FontMetrics metrics =
                        g2.getFontMetrics();

                int x = (getWidth()
                        - metrics.stringWidth(getText())) / 2;

                int y = (getHeight()
                        - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };

        statusLabel.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        statusLabel.setPreferredSize(
                new java.awt.Dimension(105, 24)
        );

        statusLabel.setOpaque(false);

        JLabel computerIcon = new JLabel() {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                super.paintComponent(g);

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(190, 155, 230));
                g2.setStroke(new java.awt.BasicStroke(2f));

                g2.drawRoundRect(4, 3, 22, 15, 4, 4);
                g2.drawLine(15, 18, 15, 23);
                g2.drawLine(10, 24, 20, 24);

                g2.dispose();
            }
        };

        computerIcon.setPreferredSize(
                new java.awt.Dimension(30, 30)
        );

        JPanel topRow = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[]"
        ));

        topRow.setOpaque(false);

        topRow.add(statusLabel, "left");
        topRow.add(computerIcon, "right");

        JLabel nameLabel =
                new JLabel(computer.getComputerName());

        nameLabel.setFont(
                new Font("Poppins", Font.BOLD, 19)
        );

        nameLabel.setForeground(Color.WHITE);
        nameLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel typeLabel = new JLabel("Gaming PC");

        typeLabel.setFont(
                new Font("Poppins", Font.PLAIN, 13)
        );

        typeLabel.setForeground(muted);
        typeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        String hourlyRateText = "Hour / NIS "
                + computer.getHourlyRate()
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString();

        JLabel hourlyRateLabel =
                new JLabel(hourlyRateText);

        hourlyRateLabel.setFont(
                new Font("Poppins", Font.PLAIN, 14)
        );

        hourlyRateLabel.setForeground(Color.WHITE);
        hourlyRateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        GameSideButton actionButton =
                new GameSideButton(buttonText, " ");

        actionButton.setButtonColors(
                new Color(65, 39, 98),
                new Color(85, 52, 120)
        );

        actionButton.setBorderColors(
                new Color(105, 75, 140),
                new Color(190, 155, 230)
        );

        actionButton.setForeground(Color.WHITE);

        actionButton.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        actionButton.setPreferredSize(
                new java.awt.Dimension(220, 40)
        );

        actionButton.setHorizontalAlignment(SwingConstants.CENTER);
        actionButton.setVerticalAlignment(SwingConstants.CENTER);

        actionButton.addActionListener(e -> {

            if (computer.getStatus() == ComputerStatus.AVAILABLE) {

                SessionFrame frame = new SessionFrame(
                        computer,
                        sessionManager,
                        walletManager,
                        this::refreshComputers
                );

                frame.setLocationRelativeTo(
                        javax.swing.SwingUtilities.getWindowAncestor(this)
                );

                frame.setVisible(true);

            } else if (computer.getStatus() == ComputerStatus.IN_USE) {

                Session activeSession =
                        findActiveSession(computer.getComputerId());

                if (activeSession == null) {

                    javax.swing.JOptionPane.showMessageDialog(
                            this,
                            "No active session was found for this computer."
                    );

                    return;
                }

                SessionFrame frame =
                        new SessionFrame(activeSession);

                frame.setLocationRelativeTo(
                        javax.swing.SwingUtilities.getWindowAncestor(this)
                );

                frame.setVisible(true);

            } else if (computer.getStatus()
                    == ComputerStatus.MAINTENANCE) {

                // Update database first
                Computer updatedComputer = new Computer(
                        computer.getComputerId(),
                        computer.getComputerName(),
                        ComputerStatus.AVAILABLE,
                        computer.getHourlyRate()
                );

                boolean updated =
                        computerDAO.updateComputer(updatedComputer);

                if (!updated) {

                    javax.swing.JOptionPane.showMessageDialog(
                            this,
                            "Could not update computer status.",
                            "Database Error",
                            javax.swing.JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                // Reload data after successful update
                refreshComputers();
            }

            actionButton.setSelected(false);
        });

        card.add(topRow, "growx");
        card.add(nameLabel, "right");
        card.add(typeLabel, "right");
        card.add(hourlyRateLabel, "right");
        card.add(actionButton, "growx, h 40!, pushy, bottom");

        return card;
    }

    private Session findActiveSession(int computerId) {

        for (Session session : sessionManager.getSessions()) {

            if (session.getComputerId() == computerId
                    && session.getStatus() == SessionStatus.ACTIVE) {

                return session;
            }
        }

        return null;
    }

    private JPanel createComputerCardsPanel(
            ArrayList<Computer> computers) {

        int minimumCardWidth = 250;
        int gap = 10;

        int[] currentColumns = {1};

        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gap " + gap,
                "[grow, fill]",
                "[]"
        ));

        cardsPanel.setOpaque(false);

        if (computers != null) {

            for (Computer computer : computers) {
                cardsPanel.add(
                        createComputerCard(computer),
                        "growx"
                );
            }
        }

        cardsPanel.addComponentListener(
                new java.awt.event.ComponentAdapter() {

            @Override
            public void componentResized(
                    java.awt.event.ComponentEvent e) {

                int availableWidth = cardsPanel.getWidth();

                int columns = Math.max(
                        1,
                        (availableWidth + gap)
                        / (minimumCardWidth + gap)
                );

                if (columns == currentColumns[0]) {
                    return;
                }

                currentColumns[0] = columns;

                java.awt.Component[] cards =
                        cardsPanel.getComponents();

                cardsPanel.removeAll();

                StringBuilder columnConstraints =
                        new StringBuilder();

                for (int i = 0; i < columns; i++) {
                    columnConstraints.append("[grow, fill]");
                }

                cardsPanel.setLayout(new MigLayout(
                        "insets 0, fillx, wrap " + columns
                        + ", gap " + gap,
                        columnConstraints.toString(),
                        "[]"
                ));

                for (java.awt.Component card : cards) {
                    cardsPanel.add(card, "growx");
                }

                cardsPanel.revalidate();
                cardsPanel.repaint();
            }
        });

        return cardsPanel;
    }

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
}
