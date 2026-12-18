

package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.JOptionPane;
import net.miginfocom.swing.MigLayout;

public class OrdersPanel extends javax.swing.JPanel {

    private boolean isPlayerPanel;
    private int currentPlayerId;

    private String currentStatus = "PREPARING";

    private ArrayList<MenuItem> menuItems = new ArrayList<>();
    private ArrayList<Order> orders;

    private final OrderDAO orderDAO = new OrderDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    private final Color background = new Color(15, 18, 43);
    private final Color cardColor = new Color(39, 44, 76);
    private final Color muted = new Color(170, 170, 195);

    private int preparingCount;
    private int preparedCount;
    private int preparedCountPlayer;

    private JLabel preparingCountLabel;
    private JLabel preparedCountLabel;
    private JLabel preparedCountPlayerLabel;

    private JPanel ordersHorder =
            new JPanel(new java.awt.BorderLayout());

    public OrdersPanel(
            boolean isPlayer,
            ArrayList<Order> orders,
            int playerId
    ) {

        this.orders = orders != null
                ? orders
                : new ArrayList<>();

        this.isPlayerPanel = isPlayer;
        this.currentPlayerId = playerId;

        setLayout(new MigLayout(
                "fill, insets 2 20 5 20, wrap 1",
                "[grow, fill]",
                "[][][][grow, fill]"
        ));

        setBackground(background);

        JScrollPane ordersScroll = new JScrollPane(ordersHorder);

        ordersScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        ordersScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        ordersScroll.setBorder(null);
        ordersScroll.setViewportBorder(null);
        ordersScroll.setBackground(background);
        ordersScroll.setOpaque(false);

        ordersHorder.setOpaque(false);
        ordersScroll.getViewport().setOpaque(false);
        ordersScroll.getViewport().setBackground(background);

        JScrollBar verticalBar = ordersScroll.getVerticalScrollBar();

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

                button.setBorder(null);
                button.setContentAreaFilled(false);
                button.setFocusPainted(false);
                button.setOpaque(false);

                return button;
            }

            @Override
            protected void paintTrack(
                    java.awt.Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds
            ) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setColor(background);

                g2.fillRect(
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height
                );

                g2.dispose();
            }

            @Override
            protected void paintThumb(
                    java.awt.Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds
            ) {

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

        verticalBar.setBorder(null);
        verticalBar.setOpaque(false);
        verticalBar.setBackground(background);
        verticalBar.setFocusable(false);

        ordersScroll.setBorder(null);
        ordersScroll.setViewportBorder(null);
        ordersScroll.setOpaque(false);

        ordersScroll.getViewport().setBorder(null);
        ordersScroll.getViewport().setOpaque(false);
        ordersScroll.getViewport().setBackground(background);

        // ================= LOAD MENU ITEMS FROM DATABASE =================

        loadMenuItemsFromDatabase();

        // ================= LOAD ORDERS FROM DATABASE =================

        reloadOrdersFromDatabase();
        calculateOrderCounts();

        // ================= PLAYER / EMPLOYEE HEADER =================

        if (isPlayer) {

            add(createPlayerOrdersHeader(), "growx");

            JPanel cardsPanel = new JPanel(new MigLayout(
                    "insets 0, gap 10, alignx right",
                    "[][]",
                    "[]"
            ));

            cardsPanel.setOpaque(false);

            cardsPanel.add(createStatCard(
                    preparedCountPlayer,
                    "Ready",
                    "/icons/prepared-v2.png"
            ));

            add(cardsPanel, "growx");

            updateOrderHolder(
                    this.orders,
                    true,
                    currentPlayerId,
                    ordersHorder
            );

        } else {

            add(createStaffOrdersHeader(), "growx");

            JPanel cards = createOrderCardsPanel(
                    createStatCard(
                            preparingCount,
                            "Preparing",
                            "/icons/preparing-v2.png"
                    ),
                    createStatCard(
                            preparedCount,
                            "Ready",
                            "/icons/prepared-v2.png"
                    )
            );

            add(cards, "growx");

            updateOrderHolder(
                    this.orders,
                    false,
                    currentPlayerId,
                    ordersHorder
            );
        }

        add(
                createOrderStatusFiltersPanel(
                        this.orders,
                        isPlayer,
                        currentPlayerId,
                        ordersHorder
                ),
                "growx"
        );

        add(ordersScroll, "grow");
    }

    // ================= LOAD MENU ITEMS =================

    private void loadMenuItemsFromDatabase() {

        ArrayList<MenuItem> databaseItems =
                menuItemDAO.getAllMenuItems();

        if (databaseItems == null) {
            databaseItems = new ArrayList<>();
        }

        menuItems.clear();
        menuItems.addAll(databaseItems);

        System.out.println(
                "Menu items loaded from database: "
                + menuItems.size()
        );

        for (MenuItem item : menuItems) {

            System.out.println(
                    "Item ID: " + item.getId()
                    + " | Name: " + item.getName()
            );
        }
    }

    // ================= DATABASE RELOAD =================

    private void reloadOrdersFromDatabase() {

        ArrayList<Order> databaseOrders =
                orderDAO.getAllOrders(menuItems);

        if (databaseOrders == null) {
            databaseOrders = new ArrayList<>();
        }

        orders.clear();
        orders.addAll(databaseOrders);

        System.out.println(
                "Orders loaded from database: "
                + orders.size()
        );
    }

    // ================= CALCULATE COUNTS =================

    private void calculateOrderCounts() {

        HashSet<Integer> preparingOrders = new HashSet<>();
        HashSet<Integer> readyOrders = new HashSet<>();
        HashSet<Integer> playerReadyOrders = new HashSet<>();

        for (Order order : orders) {

            if (order == null || order.getOrderId() == null) {
                continue;
            }

            int orderId = order.getOrderId();

            if ("PREPARING".equalsIgnoreCase(order.getStatus())
                    || "Preparing".equalsIgnoreCase(order.getStatus())) {

                preparingOrders.add(orderId);
            }

            if ("READY".equalsIgnoreCase(order.getStatus())
                    || "Ready".equalsIgnoreCase(order.getStatus())) {

                readyOrders.add(orderId);

                if (order.getPlayerId() == currentPlayerId) {
                    playerReadyOrders.add(orderId);
                }
            }
        }

        preparingCount = preparingOrders.size();
        preparedCount = readyOrders.size();
        preparedCountPlayer = playerReadyOrders.size();

        if (preparingCountLabel != null) {
            preparingCountLabel.setText(
                    String.valueOf(preparingCount)
            );
        }

        if (preparedCountLabel != null) {
            preparedCountLabel.setText(
                    String.valueOf(preparedCount)
            );
        }

        if (preparedCountPlayerLabel != null) {
            preparedCountPlayerLabel.setText(
                    String.valueOf(preparedCountPlayer)
            );
        }
    }

    // ================= REFRESH ORDERS =================

    public void refreshOrders() {

        loadMenuItemsFromDatabase();

        reloadOrdersFromDatabase();

        calculateOrderCounts();

        updateOrdersByStatus(
                orders,
                currentStatus,
                isPlayerPanel,
                currentPlayerId,
                ordersHorder
        );

        revalidate();
        repaint();
    }

    // ================= UPDATE ORDER HOLDER =================

    public void updateOrderHolder(
            ArrayList<Order> orders,
            boolean isPlayer,
            int playerId,
            JPanel ordersHolder
    ) {

        ordersHolder.removeAll();

        JPanel orderPanels = isPlayer
                ? createPlayerOrdersPanel(orders, playerId)
                : createEmployeeOrdersPanel(orders);

        ordersHolder.add(
                orderPanels,
                java.awt.BorderLayout.CENTER
        );

        ordersHolder.revalidate();
        ordersHolder.repaint();
    }

    // ================= HEADERS =================

    private JPanel createPlayerOrdersHeader() {

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1",
                "[grow, fill]",
                "[]3[]"
        ));

        header.setOpaque(false);

        JLabel title = new JLabel("My Orders");
        title.setFont(new Font("Poppins", Font.BOLD, 33));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Track your orders and check their status :)"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 15));
        subtitle.setForeground(muted);

        header.add(title, "left");
        header.add(subtitle, "left");

        return header;
    }

    private JPanel createStaffOrdersHeader() {

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1",
                "[grow, fill]",
                "[]3[]"
        ));

        header.setOpaque(false);

        JLabel title = new JLabel("Orders Management");
        title.setFont(new Font("Poppins", Font.BOLD, 33));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Review and manage customer orders"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 15));
        subtitle.setForeground(muted);

        header.add(title, "left");
        header.add(subtitle, "left");

        return header;
    }

    // ================= STAT CARDS =================

    private JPanel createStatCard(
            int number,
            String caption,
            String iconPath
    ) {

        JPanel card = new JPanel(new MigLayout(
                "insets 10, fillx, wrap 1",
                "[grow, right]",
                "[32!]3[]2[]"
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
                new java.awt.Dimension(320, 125)
        );

        JLabel icon = new JLabel();

        java.net.URL iconURL = getClass().getResource(iconPath);

        if (iconURL != null) {

            Image image = new ImageIcon(iconURL).getImage()
                    .getScaledInstance(
                            24,
                            24,
                            Image.SCALE_SMOOTH
                    );

            icon.setIcon(new ImageIcon(image));
        }

        JLabel numberLabel = new JLabel(String.valueOf(number));

        numberLabel.setFont(
                new Font("Poppins", Font.BOLD, 25)
        );

        numberLabel.setForeground(Color.WHITE);

        if ("Preparing".equals(caption)) {
            preparingCountLabel = numberLabel;
        }

        if ("Ready".equals(caption)) {

            if (isPlayerPanel) {
                preparedCountPlayerLabel = numberLabel;
            } else {
                preparedCountLabel = numberLabel;
            }
        }

        JLabel captionLabel = new JLabel(caption);

        captionLabel.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        captionLabel.setForeground(muted);

        card.add(icon, "right");
        card.add(numberLabel, "right");
        card.add(captionLabel, "right");

        return card;
    }

    private JPanel createOrderCardsPanel(
            JPanel preparingCard,
            JPanel preparedCard
    ) {

        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 0, gap 10, alignx left",
                "[][]",
                "[]"
        ));

        cardsPanel.setOpaque(false);

        cardsPanel.add(preparingCard, "left");
        cardsPanel.add(preparedCard, "left");

        return cardsPanel;
    }

    // ================= STATUS FILTERS =================

    private JPanel createOrderStatusFiltersPanel(
            ArrayList<Order> orders,
            boolean isPlayer,
            int playerId,
            JPanel ordersHolder
    ) {

        JPanel filters = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow, fill][grow, fill][grow, fill]",
                "[]"
        ));

        filters.setOpaque(false);

        GameSideButton preparing =
                new GameSideButton("Preparing", "");

        GameSideButton ready =
                new GameSideButton("Ready", "");

        GameSideButton cancelled =
                new GameSideButton("Cancelled", "");

        GameSideButton[] buttons = {
            preparing,
            ready,
            cancelled
        };

        ButtonGroup group = new ButtonGroup();

        for (GameSideButton button : buttons) {

            button.setButtonColors(
                    cardColor,
                    new Color(78, 48, 115)
            );

            button.setBorderColors(
                    new Color(29, 33, 61),
                    new Color(190, 155, 230)
            );

            button.setForeground(Color.WHITE);
            button.setFont(new Font("Poppins", Font.PLAIN, 13));

            group.add(button);
            filters.add(button, "growx, h 42!");
        }

        preparing.addActionListener(e -> {

            currentStatus = "PREPARING";

            updateOrdersByStatus(
                    this.orders,
                    currentStatus,
                    isPlayer,
                    playerId,
                    ordersHolder
            );
        });

        ready.addActionListener(e -> {

            currentStatus = "READY";

            updateOrdersByStatus(
                    this.orders,
                    currentStatus,
                    isPlayer,
                    playerId,
                    ordersHolder
            );
        });

        cancelled.addActionListener(e -> {

            currentStatus = "CANCELLED";

            updateOrdersByStatus(
                    this.orders,
                    currentStatus,
                    isPlayer,
                    playerId,
                    ordersHolder
            );
        });

        preparing.setSelected(true);

        currentStatus = "PREPARING";

        updateOrdersByStatus(
                this.orders,
                currentStatus,
                isPlayer,
                playerId,
                ordersHolder
        );

        return filters;
    }

    // ================= FILTER ORDERS =================

    private void updateOrdersByStatus(
            ArrayList<Order> orders,
            String wantedStatus,
            boolean isPlayer,
            int playerId,
            JPanel ordersHolder
    ) {

        ArrayList<Order> filteredOrders = new ArrayList<>();

        for (Order order : orders) {

            if (order == null) {
                continue;
            }

            boolean sameStatus =
                    wantedStatus.equalsIgnoreCase(order.getStatus());

            boolean samePlayer =
                    !isPlayer || order.getPlayerId() == playerId;

            if (sameStatus && samePlayer) {
                filteredOrders.add(order);
            }
        }

        updateOrderHolder(
                filteredOrders,
                isPlayer,
                playerId,
                ordersHolder
        );
    }

    // ================= ORDER ITEM CARD =================

    private JPanel createOrderItemCard(
            MenuItem item,
            ArrayList<Order> orders,
            int orderId
    ) {

        Order matchingOrder = null;

        for (Order order : orders) {

            if (order.getOrderId() != null
                    && order.getOrderId() == orderId
                    && order.getItem() != null
                    && order.getItem().getId() == item.getId()) {

                matchingOrder = order;
                break;
            }
        }

        if (matchingOrder == null) {
            return null;
        }

        JPanel card = new JPanel(new MigLayout(
                "insets 0 5 5 5, fillx, wrap 1",
                "[grow, fill]",
                "[135!][]6[]"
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
                new java.awt.Dimension(135, 145)
        );

        JLabel imageLabel = new JLabel("", SwingConstants.CENTER) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                if (!(getIcon() instanceof ImageIcon)) {
                    super.paintComponent(g);
                    return;
                }

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setClip(new java.awt.geom.RoundRectangle2D.Float(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        16,
                        16
                ));

                Image image = ((ImageIcon) getIcon()).getImage();

                g2.drawImage(
                        image,
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        this
                );

                g2.dispose();
            }
        };

        imageLabel.setOpaque(false);

        imageLabel.setPreferredSize(
                new java.awt.Dimension(125, 80)
        );

        ImageIcon itemImage = ImageLoader.loadImage(
        item.getImagePath(),
        125,
        80
);

     if (itemImage != null) {
    imageLabel.setIcon(itemImage);
}
        JLabel nameLabel = new JLabel(item.getName());

        nameLabel.setFont(
                new Font("Poppins", Font.BOLD, 15)
        );

        nameLabel.setForeground(Color.WHITE);

        JPanel details = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 2",
                "[grow][right]",
                "[]3[]"
        ));

        details.setOpaque(false);

        JLabel quantityCaption = new JLabel("Quantity");

        quantityCaption.setFont(
                new Font("Poppins", Font.PLAIN, 10)
        );

        quantityCaption.setForeground(muted);

        JLabel priceCaption = new JLabel("Price");

        priceCaption.setFont(
                new Font("Poppins", Font.PLAIN, 10)
        );

        priceCaption.setForeground(muted);

        JLabel quantityValue = new JLabel(
                String.valueOf(matchingOrder.getQuantity())
        );

        quantityValue.setFont(
                new Font("Poppins", Font.BOLD, 14)
        );

        quantityValue.setForeground(Color.WHITE);

        String priceText = "NIS " + item.getPrice()
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();

        JLabel priceValue = new JLabel(priceText);

        priceValue.setFont(
                new Font("Poppins", Font.BOLD, 14)
        );

        priceValue.setForeground(new Color(178, 151, 222));

        details.add(quantityCaption, "left");
        details.add(priceCaption, "right");
        details.add(quantityValue, "left");
        details.add(priceValue, "right");

        card.add(imageLabel, "growx, h 80!");
        card.add(nameLabel, "left");
        card.add(details, "growx");

        return card;
    }

    // ================= ORDER ITEMS PANEL =================

    private JPanel createOrderItemsPanel(
            ArrayList<Order> orders,
            int orderId
    ) {

        ArrayList<Order> matchingOrders = new ArrayList<>();

        for (Order order : orders) {

            if (order.getOrderId() != null
                    && order.getOrderId() == orderId) {

                matchingOrders.add(order);
            }
        }

        int columns = Math.max(1, matchingOrders.size());

        StringBuilder columnConstraints = new StringBuilder();

        for (int i = 0; i < columns; i++) {
            columnConstraints.append("[135!]");
        }

        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 8, wrap " + columns + ", gap 9, alignx left",
                columnConstraints.toString(),
                "[]"
        ));

        cardsPanel.setOpaque(false);

        if (matchingOrders.isEmpty()) {

            JLabel emptyLabel =
                    new JLabel("No items in this order");

            emptyLabel.setForeground(muted);

            emptyLabel.setFont(
                    new Font("Poppins", Font.PLAIN, 13)
            );

            cardsPanel.add(emptyLabel);

        } else {

            for (Order order : matchingOrders) {

                JPanel card = createOrderItemCard(
                        order.getItem(),
                        orders,
                        orderId
                );

                if (card != null) {
                    cardsPanel.add(card, "alignx left");
                }
            }
        }

        JScrollPane scrollPane = new JScrollPane(
                cardsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);

        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(background);

        JScrollBar horizontalBar =
                scrollPane.getHorizontalScrollBar();

        horizontalBar.setPreferredSize(
                new java.awt.Dimension(0, 8)
        );

        horizontalBar.setOpaque(false);
        horizontalBar.setBorder(BorderFactory.createEmptyBorder());

        horizontalBar.setUI(
                new javax.swing.plaf.basic.BasicScrollBarUI() {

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
                    java.awt.Rectangle bounds
            ) {
                // مسار السكرول شفاف
            }

            @Override
            protected void paintThumb(
                    java.awt.Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds
            ) {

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
                        bounds.y + 1,
                        bounds.width - 4,
                        bounds.height - 2,
                        8,
                        8
                );

                g2.dispose();
            }
        });

        int playerId = matchingOrders.isEmpty()
                ? -1
                : matchingOrders.get(0).getPlayerId();

        JLabel idsLabel = new JLabel(
                "Order ID: " + orderId
                + "     Player ID: " + playerId
        );

        idsLabel.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        idsLabel.setForeground(new Color(215, 195, 245));

        JPanel header = new JPanel(
                new java.awt.FlowLayout(
                        java.awt.FlowLayout.LEFT,
                        0,
                        0
                )
        );

        header.setOpaque(false);
        header.add(idsLabel);

        JPanel panel = new JPanel(
                new java.awt.BorderLayout(0, 6)
        );

        panel.setBackground(background);
        panel.setOpaque(true);

        panel.add(header, java.awt.BorderLayout.NORTH);
        panel.add(scrollPane, java.awt.BorderLayout.CENTER);

        return panel;
    }

    // ================= PLAYER ORDER PANEL =================

    private JPanel createPlayerOrderPanel(
            JPanel orderItemsPanel,
            ArrayList<Order> orders,
            int orderId
    ) {

        JPanel panel = new JPanel(new MigLayout(
                "insets 3, fill",
                "[grow, fill][130!]",
                "[grow, fill]"
        ));

        panel.setBackground(background);

        JPanel orderInfo = new JPanel(new MigLayout(
                "insets 0, wrap 1, fillx",
                "[grow, fill]",
                "[]12[]"
        ));

        orderInfo.setOpaque(false);

        BigDecimal totalPrice = BigDecimal.ZERO;
        String statusText = "";

        for (Order order : orders) {

            if (order.getOrderId() != null
                    && order.getOrderId() == orderId) {

                totalPrice = totalPrice.add(
                        order.getItem().getPrice().multiply(
                                BigDecimal.valueOf(
                                        order.getQuantity()
                                )
                        )
                );

                statusText = order.getStatus();
            }
        }

        totalPrice = totalPrice.setScale(
                2,
                RoundingMode.HALF_UP
        );

        JLabel totalLabel = new JLabel(
                "Total: NIS " + totalPrice.toPlainString()
        );

        totalLabel.setFont(
                new Font("Poppins", Font.BOLD, 16)
        );

        totalLabel.setForeground(new Color(215, 195, 245));

        boolean alreadyReady =
                "READY".equalsIgnoreCase(statusText)
                || "Ready".equalsIgnoreCase(statusText);

        boolean alreadyCancelled =
                "CANCELLED".equalsIgnoreCase(statusText);

        JToggleButton cancelledButton =
                new JToggleButton("Cancel my order") {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                boolean selected = isSelected();

                g2.setColor(selected
                        ? new Color(105, 42, 55)
                        : new Color(55, 61, 80));

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        18,
                        18
                );

                g2.setFont(getFont());

                g2.setColor(selected
                        ? new Color(245, 145, 155)
                        : new Color(185, 190, 210));

                java.awt.FontMetrics metrics = g2.getFontMetrics();

                int x = (getWidth()
                        - metrics.stringWidth(getText())) / 2;

                int y = (getHeight() - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };

        cancelledButton.setFont(
                new Font("Poppins", Font.BOLD, 10)
        );

        cancelledButton.setPreferredSize(
                new java.awt.Dimension(105, 24)
        );

        cancelledButton.setContentAreaFilled(false);
        cancelledButton.setBorderPainted(false);
        cancelledButton.setFocusPainted(false);
        cancelledButton.setOpaque(false);

        cancelledButton.setSelected(alreadyCancelled);
        cancelledButton.setEnabled(
                !alreadyCancelled && !alreadyReady
        );

        JLabel statusLabel = new JLabel("", SwingConstants.CENTER) {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                boolean ready = false;

                for (Order order : orders) {

                    if (order.getOrderId() != null
                            && order.getOrderId() == orderId
                            && "READY".equalsIgnoreCase(
                                    order.getStatus()
                            )) {

                        ready = true;
                        break;
                    }
                }

                String text = ready ? "READY" : "PREPARING";

                Color badgeColor = ready
                        ? new Color(20, 73, 58)
                        : new Color(85, 70, 35);

                Color textColor = ready
                        ? new Color(40, 205, 135)
                        : new Color(240, 205, 105);

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(badgeColor);

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        18,
                        18
                );

                g2.setFont(getFont());
                g2.setColor(textColor);

                java.awt.FontMetrics metrics = g2.getFontMetrics();

                int x = (getWidth()
                        - metrics.stringWidth(text)) / 2;

                int y = (getHeight() - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g2.drawString(text, x, y);
                g2.dispose();
            }
        };

        statusLabel.setFont(
                new Font("Poppins", Font.BOLD, 10)
        );

        statusLabel.setPreferredSize(
                new java.awt.Dimension(105, 24)
        );

        statusLabel.setOpaque(false);

        orderInfo.add(totalLabel, "left");

        if (alreadyReady) {

            orderInfo.add(statusLabel, "left");

        } else {

            orderInfo.add(cancelledButton, "left");

            if (!alreadyCancelled) {

                cancelledButton.addActionListener(e -> {

                    if (!cancelledButton.isSelected()) {
                        return;
                    }

                    int answer = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to cancel this order?",
                            "Cancel Order",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (answer != JOptionPane.YES_OPTION) {
                        cancelledButton.setSelected(false);
                        return;
                    }

                    boolean updated = orderDAO.updateOrderStatus(
                            orderId,
                            "CANCELLED"
                    );

                    if (updated) {

                        refreshOrders();

                    } else {

                        cancelledButton.setSelected(false);

                        JOptionPane.showMessageDialog(
                                this,
                                "Could not cancel the order. Please try again.",
                                "Update Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                });
            }
        }

        panel.add(orderItemsPanel, "grow");
        panel.add(orderInfo, "bottom, center");

        return panel;
    }

    // ================= EMPLOYEE ORDER PANEL =================

    private JPanel createEmployeeOrderPanel(
            JPanel orderItemsPanel,
            ArrayList<Order> orders,
            int orderId
    ) {

        JPanel panel = new JPanel(new MigLayout(
                "insets 10, fill",
                "[grow, fill][220!]",
                "[grow, fill]"
        ));

        panel.setBackground(background);

        JPanel orderInfo = new JPanel(new MigLayout(
                "insets 0, wrap 1, fillx",
                "[grow, fill]",
                "[]12[]"
        ));

        orderInfo.setOpaque(false);

        boolean orderCancelled = false;
        boolean orderReady = false;
        boolean hasEmployee = false;

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (Order order : orders) {

            if (order.getOrderId() != null
                    && order.getOrderId() == orderId) {

                totalPrice = totalPrice.add(
                        order.getItem().getPrice().multiply(
                                BigDecimal.valueOf(
                                        order.getQuantity()
                                )
                        )
                );

                if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
                    orderCancelled = true;
                }

                if ("READY".equalsIgnoreCase(order.getStatus())
                        || "Ready".equalsIgnoreCase(order.getStatus())) {
                    orderReady = true;
                }

                if (order.getEmployeeId() != null) {
                    hasEmployee = true;
                }
            }
        }

        JLabel totalLabel = new JLabel(
                "Total Price: NIS " + totalPrice
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString()
        );

        totalLabel.setFont(
                new Font("Poppins", Font.BOLD, 16)
        );

        totalLabel.setForeground(new Color(215, 195, 245));

        JLabel cancelledLabel = new JLabel(
                "CANCELLED",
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

                g2.setColor(new Color(75, 48, 59));

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        18,
                        18
                );

                g2.setFont(getFont());
                g2.setColor(new Color(205, 145, 155));

                java.awt.FontMetrics metrics = g2.getFontMetrics();

                int x = (getWidth()
                        - metrics.stringWidth(getText())) / 2;

                int y = (getHeight() - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };

        cancelledLabel.setFont(
                new Font("Poppins", Font.BOLD, 10)
        );

        cancelledLabel.setPreferredSize(
                new java.awt.Dimension(105, 28)
        );

        cancelledLabel.setOpaque(false);

        CustomTextField employeeNumberField =
                new CustomTextField();

        employeeNumberField.setPlaceholder("Employee number");
        employeeNumberField.setBackgroundColor(background);

        employeeNumberField.setBorderColor(
                new Color(170, 130, 215)
        );

        employeeNumberField.setFocusColor(
                new Color(198, 158, 245)
        );

        employeeNumberField.setPreferredSize(
                new java.awt.Dimension(150, 40)
        );

        employeeNumberField.setFont(
                new Font("Poppins", Font.PLAIN, 11)
        );

        JToggleButton statusButton = new JToggleButton() {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                boolean ready = isSelected();

                Color badgeColor = ready
                        ? new Color(20, 73, 58)
                        : new Color(85, 70, 35);

                Color textColor = ready
                        ? new Color(40, 205, 135)
                        : new Color(240, 205, 105);

                String status = ready ? "READY" : "PREPARING";

                g2.setColor(badgeColor);

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        18,
                        18
                );

                g2.setFont(getFont());
                g2.setColor(textColor);

                java.awt.FontMetrics metrics = g2.getFontMetrics();

                int x = (getWidth()
                        - metrics.stringWidth(status)) / 2;

                int y = (getHeight() - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g2.drawString(status, x, y);
                g2.dispose();
            }
        };

        statusButton.setFont(
                new Font("Poppins", Font.BOLD, 10)
        );

        statusButton.setPreferredSize(
                new java.awt.Dimension(105, 28)
        );

        statusButton.setContentAreaFilled(false);
        statusButton.setBorderPainted(false);
        statusButton.setFocusPainted(false);
        statusButton.setOpaque(false);

        statusButton.setSelected(orderReady);
        statusButton.setVisible(orderReady || hasEmployee);

        // ================= ASSIGN EMPLOYEE =================

        employeeNumberField.addActionListener(e -> {

            String employeeNumber =
                    employeeNumberField.getText().trim();

            if (employeeNumber.isEmpty()) {
                return;
            }

            int employeeId;

            try {

                employeeId = Integer.parseInt(employeeNumber);

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid employee number.",
                        "Invalid Employee ID",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            boolean updated = orderDAO.assignEmployeeToOrder(
                    orderId,
                    employeeId
            );

            if (updated) {

                refreshOrders();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not assign this employee to the order.",
                        "Update Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // ================= UPDATE STATUS =================

        statusButton.addActionListener(e -> {

            String status = statusButton.isSelected()
                    ? "READY"
                    : "PREPARING";

            boolean updated = orderDAO.updateOrderStatus(
                    orderId,
                    status
            );

            if (updated) {

                refreshOrders();

            } else {

                statusButton.setSelected(
                        !statusButton.isSelected()
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update the order status.",
                        "Update Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        orderInfo.add(totalLabel, "left");

        if (orderCancelled) {

            orderInfo.add(cancelledLabel, "left");

        } else if (orderReady || hasEmployee) {

            orderInfo.add(statusButton, "left");

        } else {

            orderInfo.add(employeeNumberField, "left");
            orderInfo.add(statusButton, "left");
        }

        panel.add(orderItemsPanel, "grow");
        panel.add(orderInfo, "bottom, center");

        return panel;
    }

    // ================= EMPLOYEE ORDERS =================

    private JPanel createEmployeeOrdersPanel(
            ArrayList<Order> orders
    ) {

        JPanel ordersPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gap 1",
                "[grow, fill]",
                "[]"
        ));

        ordersPanel.setBackground(background);
        ordersPanel.setOpaque(true);

        LinkedHashSet<Integer> orderIds =
                new LinkedHashSet<>();

        for (Order order : orders) {

            if (order.getOrderId() != null) {
                orderIds.add(order.getOrderId());
            }
        }

        int index = 0;
        int totalOrders = orderIds.size();

        for (Integer orderId : orderIds) {

            JPanel itemsPanel =
                    createOrderItemsPanel(orders, orderId);

            JPanel orderPanel =
                    createEmployeeOrderPanel(
                            itemsPanel,
                            orders,
                            orderId
                    );

            ordersPanel.add(orderPanel, "growx");

            index++;

            if (index < totalOrders) {

                ordersPanel.add(
                        createOrderDivider(),
                        "growx, gapy 10 10"
                );
            }
        }

        if (totalOrders == 0) {

            JLabel emptyLabel = new JLabel("No orders found.");

            emptyLabel.setFont(
                    new Font("Poppins", Font.PLAIN, 15)
            );

            emptyLabel.setForeground(muted);

            ordersPanel.add(emptyLabel, "center, gap 20");
        }

        return ordersPanel;
    }

    // ================= PLAYER ORDERS =================

    private JPanel createPlayerOrdersPanel(
            ArrayList<Order> orders,
            int playerId
    ) {

        JPanel ordersPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gap 1",
                "[grow, fill]",
                "[]"
        ));

        ordersPanel.setBackground(background);
        ordersPanel.setOpaque(true);

        LinkedHashSet<Integer> orderIds =
                new LinkedHashSet<>();

        for (Order order : orders) {

            if (order.getPlayerId() == playerId
                    && order.getOrderId() != null) {

                orderIds.add(order.getOrderId());
            }
        }

        int index = 0;
        int totalOrders = orderIds.size();

        for (Integer orderId : orderIds) {

            JPanel itemsPanel =
                    createOrderItemsPanel(orders, orderId);

            JPanel orderPanel =
                    createPlayerOrderPanel(
                            itemsPanel,
                            orders,
                            orderId
                    );

            ordersPanel.add(orderPanel, "growx");

            index++;

            if (index < totalOrders) {

                ordersPanel.add(
                        createOrderDivider(),
                        "growx, gapy 10 10"
                );
            }
        }

        if (totalOrders == 0) {

            JLabel emptyLabel = new JLabel("You don't have any orders yet.");

            emptyLabel.setFont(
                    new Font("Poppins", Font.PLAIN, 15)
            );

            emptyLabel.setForeground(muted);

            ordersPanel.add(emptyLabel, "center, gap 20");
        }

        return ordersPanel;
    }

    // ================= ORDER DIVIDER =================

    private JPanel createOrderDivider() {

        JPanel divider = new JPanel() {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                super.paintComponent(g);

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                g2.setColor(new Color(85, 70, 120));

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        1,
                        1,
                        1
                );

                g2.dispose();
            }
        };

        divider.setOpaque(false);

        divider.setPreferredSize(
                new java.awt.Dimension(0, 1)
        );

        return divider;
    }
    // ================= GENERATED CODE =================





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
