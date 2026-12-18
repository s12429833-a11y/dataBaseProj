
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.miginfocom.swing.MigLayout;

public class MenuPanel extends javax.swing.JPanel {

    private final ArrayList<Order> orders;

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    private final Color background = new Color(15, 18, 43);
    private final Color cardColor = new Color(39, 44, 76);
    private final Color purple = new Color(105, 66, 151);
    private final Color muted = new Color(170, 170, 195);
    private final Color cyan = new Color(114, 229, 255);

    private int food;
    private int drink;
    private int available;

    private final ArrayList<MenuItem> menuItems = new ArrayList<>();

    private final JPanel cardsHolder =
            new JPanel(new java.awt.BorderLayout());

    private final JPanel statsHolder =
            new JPanel(new MigLayout(
                    "insets 0, fillx, gap 8",
                    "[grow,fill][grow,fill][grow,fill]",
                    "[grow]"
            ));

    private final ArrayList<MenuItem> selectedItems =
            new ArrayList<>();

    private final ArrayList<GameSideButton> selectedCartButtons =
            new ArrayList<>();

    private final WalletManager walletManager;
    private final int playerID;

    private boolean adminView;

    // ================= DRAWN ICONS =================

    private enum IconType {
        CART, FOOD, DRINK, AVAILABLE, EDIT, DELETE, PLUS
    }

    private static class MenuIcon implements Icon {

        private final IconType type;
        private final int size;
        private final Color color;

        public MenuIcon(IconType type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        private void drawLine(
                Graphics2D g2,
                double x1,
                double y1,
                double x2,
                double y2
        ) {
            g2.draw(new Line2D.Double(x1, y1, x2, y2));
        }

        @Override
        public void paintIcon(
                java.awt.Component component,
                Graphics g,
                int x,
                int y
        ) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.translate(x, y);
            g2.scale(size / 24.0, size / 24.0);

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE
            );

            g2.setColor(color);

            g2.setStroke(
                    new BasicStroke(
                            1.8f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    )
            );

            Path2D path;

            switch (type) {

                case CART:

                    path = new Path2D.Double();
                    path.moveTo(2.5, 4);
                    path.lineTo(5, 4);
                    path.lineTo(7.2, 15.5);
                    path.quadTo(7.5, 17, 9, 17);
                    path.lineTo(18.5, 17);
                    path.quadTo(20, 17, 20.5, 15.5);
                    path.lineTo(22, 8);
                    path.lineTo(6, 8);
                    g2.draw(path);

                    drawLine(g2, 9, 11, 10, 14.5);
                    drawLine(g2, 14, 11, 14, 14.5);
                    drawLine(g2, 18, 11, 17, 14.5);

                    g2.fill(new Ellipse2D.Double(9, 19, 2.5, 2.5));
                    g2.fill(new Ellipse2D.Double(17, 19, 2.5, 2.5));

                    break;

                case FOOD:

                    g2.draw(new Ellipse2D.Double(6.5, 5, 13, 14));
                    g2.draw(new Ellipse2D.Double(9.5, 8, 7, 8));

                    drawLine(g2, 3, 5, 3, 11);
                    drawLine(g2, 1.5, 5, 1.5, 8);
                    drawLine(g2, 4.5, 5, 4.5, 8);
                    drawLine(g2, 3, 11, 3, 20);

                    path = new Path2D.Double();
                    path.moveTo(21, 5);
                    path.curveTo(23, 7, 23, 11, 21, 12);
                    path.lineTo(21, 20);
                    g2.draw(path);

                    break;

                case DRINK:

                    path = new Path2D.Double();
                    path.moveTo(5, 8);
                    path.lineTo(19, 8);
                    path.lineTo(17.5, 21);
                    path.lineTo(6.5, 21);
                    path.closePath();
                    g2.draw(path);

                    drawLine(g2, 4, 7, 20, 7);
                    drawLine(g2, 6, 5, 18, 5);

                    path = new Path2D.Double();
                    path.moveTo(13, 5);
                    path.lineTo(16, 1.8);
                    path.lineTo(19, 1.8);
                    g2.draw(path);

                    drawLine(g2, 8, 12, 9, 18);
                    drawLine(g2, 16, 12, 15.5, 18);

                    break;

                case AVAILABLE:

                    g2.draw(new Ellipse2D.Double(2.5, 2.5, 19, 19));

                    path = new Path2D.Double();
                    path.moveTo(7, 12);
                    path.lineTo(10.5, 15.5);
                    path.lineTo(17.5, 8);
                    g2.draw(path);

                    break;

                case EDIT:

                    path = new Path2D.Double();
                    path.moveTo(4, 17.5);
                    path.lineTo(16.5, 5);
                    path.lineTo(20, 8.5);
                    path.lineTo(7.5, 21);
                    path.lineTo(3, 22);
                    path.closePath();

                    g2.draw(path);

                    path = new Path2D.Double();
                    path.moveTo(3, 22);
                    path.lineTo(4, 17.5);
                    g2.draw(path);

                    drawLine(g2, 14.5, 7, 18, 10.5);

                    break;

                case DELETE:

                    drawLine(g2, 4, 6, 20, 6);
                    drawLine(g2, 9, 3.5, 15, 3.5);
                    drawLine(g2, 9, 3.5, 9, 5.5);
                    drawLine(g2, 15, 3.5, 15, 5.5);

                    path = new Path2D.Double();
                    path.moveTo(6, 7);
                    path.lineTo(7.2, 21);
                    path.quadTo(7.3, 22, 8.5, 22);
                    path.lineTo(15.5, 22);
                    path.quadTo(16.7, 22, 16.8, 21);
                    path.lineTo(18, 7);
                    g2.draw(path);

                    drawLine(g2, 10, 10, 10, 18);
                    drawLine(g2, 14, 10, 14, 18);

                    break;

                case PLUS:

                    g2.setStroke(
                            new BasicStroke(
                                    2.2f,
                                    BasicStroke.CAP_ROUND,
                                    BasicStroke.JOIN_ROUND
                            )
                    );

                    drawLine(g2, 12, 4, 12, 20);
                    drawLine(g2, 4, 12, 20, 12);

                    break;
            }

            g2.dispose();
        }
    }

    // ================= CONSTRUCTOR =================

    public MenuPanel(
            boolean isAdmin,
            WalletManager walletManager,
            int playerID,
            ArrayList<Order> orders
    ) {

        this.walletManager = walletManager;
        this.playerID = playerID;
        this.orders = orders;
        this.adminView = isAdmin;

        initComponents();

        cardsHolder.setOpaque(false);
        cardsHolder.setBorder(null);

        statsHolder.setOpaque(false);

        setLayout(new MigLayout(
                "fill, insets 7 20 5 20, wrap 1",
                "[grow, fill]",
                isAdmin
                        ? "[][][][grow, fill]"
                        : "[][][grow, fill]"
        ));

        JScrollPane cardsScroll = new JScrollPane(cardsHolder);

        cardsScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        cardsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        cardsScroll.setBorder(null);
        cardsScroll.setViewportBorder(null);
        cardsScroll.setOpaque(false);
        cardsScroll.setBackground(background);

        cardsScroll.getViewport().setOpaque(false);
        cardsScroll.getViewport().setBackground(background);
        cardsScroll.getViewport().setBorder(null);

        JScrollBar verticalBar = cardsScroll.getVerticalScrollBar();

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

                button.setPreferredSize(new java.awt.Dimension(0, 0));
                button.setMinimumSize(new java.awt.Dimension(0, 0));
                button.setMaximumSize(new java.awt.Dimension(0, 0));

                button.setVisible(false);
                button.setOpaque(false);
                button.setContentAreaFilled(false);
                button.setBorderPainted(false);
                button.setBorder(BorderFactory.createEmptyBorder());

                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds
            ) {
                // Transparent track
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds
            ) {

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
                        8,
                        8
                );

                g2.dispose();
            }
        });

        setBackground(background);

        // تحميل المنتجات من قاعدة البيانات
        reloadMenuItems();

        if (isAdmin) {

            add(createAdminHeader(), "growx");

            add(statsHolder, "growx");

            updateStatistics();

        } else {

            add(createPlayerHeader(), "growx");
        }

        updateMenuCards(menuItems, isAdmin, cardsHolder);

        add(
                createSearchAndFiltersPanel(
                        menuItems,
                        isAdmin,
                        cardsHolder
                ),
                "growx"
        );

        add(cardsScroll, "grow, push");
    }

    // ================= DATABASE METHODS =================

    private void reloadMenuItems() {

        ArrayList<MenuItem> databaseItems =
                menuItemDAO.getAllMenuItems();

        menuItems.clear();

        if (databaseItems != null) {
            menuItems.addAll(databaseItems);
        }
    }

    private void refreshMenuPanel() {

        reloadMenuItems();

        updateMenuCards(menuItems, adminView, cardsHolder);

        if (adminView) {
            updateStatistics();
        }
    }

    private void updateStatistics() {

        food = 0;
        drink = 0;
        available = 0;

        for (MenuItem item : menuItems) {

            if (item.isFood()) {
                food++;
            } else {
                drink++;
            }

            if (item.isAvailable()) {
                available++;
            }
        }

        statsHolder.removeAll();

        JPanel foodCard =
                createStatCard(food, "Food Items", IconType.FOOD);

        JPanel drinkCard =
                createStatCard(drink, "Drinks", IconType.DRINK);

        JPanel availableCard =
                createStatCard(
                        available,
                        "Available",
                        IconType.AVAILABLE
                );

        statsHolder.add(availableCard, "growx");
        statsHolder.add(drinkCard, "growx");
        statsHolder.add(foodCard, "growx");

        statsHolder.revalidate();
        statsHolder.repaint();
    }

    // ================= ORDER ID =================

    // مؤقتًا لحين ربط OrderDAO وتوليد رقم الطلب من قاعدة البيانات
    private int getNextOrderId() {

        int maxId = 0;

        for (Order order : orders) {

            if (order.getOrderId() != null) {
                maxId = Math.max(maxId, order.getOrderId());
            }
        }

        return maxId + 1;
    }

    // ================= PLAYER HEADER =================

    public JPanel createPlayerHeader() {

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[][]"
        ));

        header.setOpaque(false);

        GameSideButton cartButton = new GameSideButton(
                "Confirm Order",
                ""
        );

        cartButton.setIcon(
                new MenuIcon(
                        IconType.CART,
                        25,
                        new Color(215, 195, 245)
                )
        );

        cartButton.setIconTextGap(10);

        cartButton.setButtonColors(
                new Color(15, 18, 43),
                new Color(15, 18, 43)
        );

        cartButton.setBorderColors(
                new Color(15, 18, 43),
                new Color(15, 18, 43)
        );

        cartButton.setPreferredSize(
                new java.awt.Dimension(180, 89)
        );

        cartButton.setHorizontalAlignment(SwingConstants.CENTER);

        cartButton.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        );

        cartButton.setFont(
                new Font("Poppins", Font.BOLD, 19)
        );

        cartButton.setForeground(
                new Color(215, 195, 245)
        );

        Color normalText = new Color(215, 195, 245);
        Color hoverText = new Color(180, 145, 220);

        cartButton.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                cartButton.setForeground(hoverText);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                cartButton.setForeground(normalText);
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                cartButton.setForeground(hoverText);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {

                cartButton.setForeground(
                        cartButton.contains(e.getPoint())
                                ? hoverText
                                : normalText
                );
            }
        });

        cartButton.addActionListener(e -> {

            if (selectedItems.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please add items to your cart first.",
                        "Empty Cart",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            int newOrderId = getNextOrderId();

            AddTocartFrame frame = new AddTocartFrame(
                    selectedItems,
                    orders,
                    newOrderId,
                    playerID,
                    walletManager
            );

            frame.setTitle("Add to Your Cart");

            frame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE
            );

            frame.pack();
            frame.setResizable(false);

            frame.setLocationRelativeTo(
                    SwingUtilities.getWindowAncestor(this)
            );

            frame.addWindowListener(
                    new java.awt.event.WindowAdapter() {

                @Override
                public void windowClosed(
                        java.awt.event.WindowEvent e
                ) {
                    resetCartSelection();
                }
            });

            frame.setVisible(true);
        });

        JLabel title = new JLabel("Our Menu");

        title.setFont(
                new Font("Poppins", Font.BOLD, 33)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Grab a bite. Enjoy your game!"
        );

        subtitle.setFont(
                new Font("Poppins", Font.PLAIN, 15)
        );

        subtitle.setForeground(muted);

        header.add(title, "cell 0 0, left");
        header.add(subtitle, "cell 0 1, left");

        header.add(
                cartButton,
                "cell 1 0 1 2, right, center,, h 80!"
        );

        return header;
    }

    // ================= ADMIN HEADER =================

    public JPanel createAdminHeader() {

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[][]"
        ));

        header.setOpaque(false);

        GameSideButton addItem = new GameSideButton("Add Item", "");

        addItem.setIcon(
                new MenuIcon(
                        IconType.PLUS,
                        20,
                        new Color(215, 195, 245)
                )
        );

        addItem.setIconTextGap(7);

        addItem.setButtonColors(
                new Color(15, 18, 43),
                new Color(15, 18, 43)
        );

        addItem.setBorderColors(
                new Color(15, 18, 43),
                new Color(15, 18, 43)
        );

        addItem.setFont(new Font("Poppins", Font.BOLD, 20));

        addItem.setPreferredSize(new java.awt.Dimension(100, 50));

        addItem.setForeground(new Color(215, 195, 245));

        Color normalText = new Color(215, 195, 245);
        Color hoverText = new Color(180, 145, 220);

        addItem.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                addItem.setForeground(hoverText);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                addItem.setForeground(normalText);
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                addItem.setForeground(hoverText);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {

                addItem.setForeground(
                        addItem.contains(e.getPoint())
                                ? hoverText
                                : normalText
                );
            }
        });

        addItem.addActionListener(e -> {

            AddItemFrame addFrame = new AddItemFrame(menuItems);

            addFrame.setTitle("Add Menu Item");

            addFrame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE
            );

            addFrame.setSize(720, 420);
            addFrame.setResizable(false);

            addFrame.setLocationRelativeTo(
                    SwingUtilities.getWindowAncestor(this)
            );

            addFrame.addWindowListener(
                    new java.awt.event.WindowAdapter() {

                @Override
                public void windowClosed(
                        java.awt.event.WindowEvent e
                ) {
                    refreshMenuPanel();
                }
            });

            addFrame.setVisible(true);
        });

        JLabel title = new JLabel("Food & Drinks");

        title.setFont(new Font("Poppins", Font.BOLD, 33));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage your café menu");

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 15));
        subtitle.setForeground(Color.WHITE);

        header.add(title, "cell 0 0, left");
        header.add(subtitle, "cell 0 1, left");

        header.add(addItem, "cell 1 0 1 2, right, center");

        return header;
    }

    // ================= STATISTICS CARDS =================

    private JPanel createStatCard(
            int number,
            String caption,
            IconType iconType
    ) {

        JPanel card = new JPanel(new MigLayout(
                "insets 10, fillx, wrap 1",
                "[grow, right]",
                "[32!]3[]2[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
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

        JLabel icon = new JLabel(
                new MenuIcon(iconType, 27, new Color(190, 165, 225))
        );

        JLabel numberLabel = new JLabel(String.valueOf(number));

        numberLabel.setFont(new Font("Poppins", Font.BOLD, 25));
        numberLabel.setForeground(Color.WHITE);

        JLabel captionLabel = new JLabel(caption);

        captionLabel.setFont(new Font("Poppins", Font.PLAIN, 11));
        captionLabel.setForeground(muted);

        card.add(icon, "right, h 35!");
        card.add(numberLabel, "right");
        card.add(captionLabel, "right");

        return card;
    }

    // ================= SEARCH AND FILTERS =================

    private JPanel createSearchAndFiltersPanel(
            ArrayList<MenuItem> menuItems,
            boolean isAdmin,
            JPanel cardsHolder
    ) {

        JPanel content = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1",
                "[grow, fill]",
                "[]10[]"
        ));

        content.setOpaque(false);

        CustomTextField search = new CustomTextField();

        search.setPlaceholder("Search menu items...");
        search.setIcon("/images/searchicon.png");
        search.setBackgroundColor(cardColor);
        search.setBorderColor(new Color(105, 66, 151));
        search.setFocusColor(new Color(198, 158, 245));

        search.setPreferredSize(new java.awt.Dimension(300, 44));

        JPanel filters = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow,fill][grow,fill][grow,fill]",
                "[]"
        ));

        filters.setOpaque(false);

        Color normalColor = cardColor;
        Color selectedColor = new Color(78, 48, 115);
        Color normalBorder = new Color(55, 61, 96);
        Color selectedBorder = new Color(190, 155, 230);

        GameSideButton drinks = new GameSideButton("Drinks", "");
        GameSideButton foods = new GameSideButton("Food", "");
        GameSideButton allItems = new GameSideButton("All Items", "");

        GameSideButton[] buttons = {allItems, foods, drinks};

        ButtonGroup group = new ButtonGroup();

        for (GameSideButton button : buttons) {

            button.setButtonColors(normalColor, selectedColor);
            button.setBorderColors(normalBorder, selectedBorder);
            button.setFont(new Font("Poppins", Font.PLAIN, 13));

            group.add(button);
            filters.add(button, "growx, h 42!");
        }

        allItems.setSelected(true);

        Runnable applyFilters = () -> {

            String searchText = search.getText()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            ArrayList<MenuItem> filteredItems = new ArrayList<>();

            for (MenuItem item : menuItems) {

                boolean matchesCategory =
                        allItems.isSelected()
                        || (foods.isSelected() && item.isFood())
                        || (drinks.isSelected() && !item.isFood());

                boolean matchesSearch = item.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(searchText);

                if (matchesCategory && matchesSearch) {
                    filteredItems.add(item);
                }
            }

            updateMenuCards(filteredItems, isAdmin, cardsHolder);
        };

        allItems.addActionListener(e -> applyFilters.run());
        foods.addActionListener(e -> applyFilters.run());
        drinks.addActionListener(e -> applyFilters.run());

        search.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilters.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilters.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilters.run();
            }
        });

        content.add(search, "growx, h 44!");
        content.add(filters, "growx");

        return content;
    }

    // ================= REFRESH CARDS =================

    private void updateMenuCards(
            ArrayList<MenuItem> items,
            boolean isAdmin,
            JPanel cardsHolder
    ) {

        cardsHolder.removeAll();

        JPanel cards = isAdmin
                ? createAdminMenuCardsPanel(items)
                : createPlayerMenuCardsPanel(items);

        cards.setOpaque(false);
        cards.setBorder(null);

        cardsHolder.add(cards, java.awt.BorderLayout.CENTER);

        cardsHolder.revalidate();
        cardsHolder.repaint();
    }

    // ================= IMAGE LOADING =================

    private ImageIcon loadMenuImage(String imagePath) {

        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }

        try {

            Image image = null;

            // إذا كان المسار صورة داخل resources
            URL imageURL = getClass().getResource(imagePath);

            if (imageURL != null) {

                image = new ImageIcon(imageURL).getImage();

            } else {

                // إذا كان المسار صورة من الجهاز
                File imageFile = new File(imagePath);

                if (imageFile.exists()) {
                    image = new ImageIcon(imagePath).getImage();
                }
            }

            if (image == null) {
                System.out.println("Image not found: " + imagePath);
                return null;
            }

            Image scaledImage = image.getScaledInstance(
                    230,
                    220,
                    Image.SCALE_SMOOTH
            );

            return new ImageIcon(scaledImage);

        } catch (Exception ex) {

            System.out.println(
                    "Error loading image: " + imagePath
            );

            ex.printStackTrace();

            return null;
        }
    }

    // ================= PLAYER MENU CARD =================

    private JPanel createPlayerMenuCard(MenuItem item) {

        JPanel card = new JPanel(new MigLayout(
                "insets 0 6 5 6, fillx, wrap 1",
                "[grow, fill]",
                "[220!][]3[]3[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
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

        card.setPreferredSize(new java.awt.Dimension(220, 310));
        card.setOpaque(false);

        JLabel imageLabel = new JLabel("", SwingConstants.CENTER) {

            @Override
            protected void paintComponent(Graphics g) {

                if (!(getIcon() instanceof ImageIcon)) {
                    super.paintComponent(g);
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setClip(
                        new RoundRectangle2D.Float(
                                0, 0, getWidth(), getHeight(), 20, 20
                        )
                );

                Image image = ((ImageIcon) getIcon()).getImage();

                g2.drawImage(
                        image, 0, 0, getWidth(), getHeight(), this
                );

                g2.dispose();
            }
        };

        imageLabel.setOpaque(false);
        imageLabel.setMinimumSize(new java.awt.Dimension(0, 200));

        imageLabel.setIcon(loadMenuImage(item.getImagePath()));

        JLabel nameLabel = new JLabel(item.getName());

        nameLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);

        String priceText = "NIS " + item.getPrice()
                .setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();

        JLabel priceLabel = new JLabel(priceText);

        priceLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        priceLabel.setForeground(new Color(178, 151, 222));

        GameSideButton addToCart = new GameSideButton("Add to Cart  +", "");

        boolean available = item.isAvailable();

        if (available) {

            Color normalColor = new Color(78, 48, 115);
            Color pressedColor = new Color(126, 83, 165);

            addToCart.setButtonColors(normalColor, pressedColor);

            addToCart.setBorderColors(
                    new Color(190, 155, 230),
                    new Color(185, 155, 225)
            );

            addToCart.setForeground(Color.WHITE);
            addToCart.setEnabled(true);
            addToCart.setToolTipText("Add this item to your cart");

        } else {

            Color disabledColor = new Color(65, 68, 88);
            Color disabledBorder = new Color(45, 47, 65);

            addToCart.setButtonColors(disabledColor, disabledColor);
            addToCart.setBorderColors(disabledBorder, disabledBorder);

            addToCart.setForeground(new Color(165, 165, 180));
            addToCart.setEnabled(false);

            addToCart.setToolTipText(
                    "This item is currently unavailable"
            );
        }

        addToCart.setFont(new Font("Poppins", Font.BOLD, 12));

        addToCart.setHorizontalAlignment(SwingConstants.CENTER);

        addToCart.setPreferredSize(
                new java.awt.Dimension(202, 38)
        );

        addToCart.addActionListener(e -> {

            if (addToCart.isSelected()) {

                selectedItems.add(item);
                selectedCartButtons.add(addToCart);

            } else {

                selectedItems.removeIf(
                        selectedItem ->
                                selectedItem.getId() == item.getId()
                );

                selectedCartButtons.remove(addToCart);
            }
        });

        card.add(imageLabel, "growx, h 200!");
        card.add(nameLabel, "left");
        card.add(priceLabel, "left");
        card.add(addToCart, "growx, h 38!");

        return card;
    }

    // ================= RESET CART =================

    private void resetCartSelection() {

        for (GameSideButton button : selectedCartButtons) {
            button.setSelected(false);
        }

        selectedCartButtons.clear();
        selectedItems.clear();
    }

    // ================= PLAYER CARDS PANEL =================

    private JPanel createPlayerMenuCardsPanel(
            ArrayList<MenuItem> menuItems
    ) {

        int minimumCardWidth = 220;
        int gap = 7;

        int[] currentColumns = {1};

        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gap " + gap,
                "[grow, fill]",
                "[]"
        ));

        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(null);

        if (menuItems != null) {

            for (MenuItem item : menuItems) {

                cardsPanel.add(
                        createPlayerMenuCard(item),
                        "align center"
                );
            }
        }

        cardsPanel.addComponentListener(
                new java.awt.event.ComponentAdapter() {

            @Override
            public void componentResized(
                    java.awt.event.ComponentEvent e
            ) {

                int width = cardsPanel.getWidth();

                int columns = Math.max(
                        1,
                        (width + gap) / (minimumCardWidth + gap)
                );

                if (columns == currentColumns[0]) {
                    return;
                }

                currentColumns[0] = columns;

                java.awt.Component[] cards = cardsPanel.getComponents();

                cardsPanel.removeAll();

                StringBuilder columnConstraints = new StringBuilder();

                for (int i = 0; i < columns; i++) {
                    columnConstraints.append("[grow, fill]");
                }

                cardsPanel.setLayout(new MigLayout(
                        "insets 0, fillx, wrap " + columns + ", gap " + gap,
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

    // ================= ADMIN MENU CARD =================

    private JPanel createAdminMenuCard(MenuItem item) {

        JPanel card = new JPanel(new MigLayout(
                "insets 0 6 5 6, fillx, wrap 1",
                "[grow, fill]",
                "[220!][]3[]3[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(cardColor);

                g2.fillRoundRect(
                        0, 0, getWidth() - 1, getHeight() - 1, 18, 18
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        card.setPreferredSize(new java.awt.Dimension(220, 310));
        card.setOpaque(false);

        JLabel imageLabel = new JLabel("", SwingConstants.CENTER) {

            @Override
            protected void paintComponent(Graphics g) {

                if (!(getIcon() instanceof ImageIcon)) {
                    super.paintComponent(g);
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setClip(
                        new RoundRectangle2D.Float(
                                0, 0, getWidth(), getHeight(), 16, 16
                        )
                );

                Image image = ((ImageIcon) getIcon()).getImage();

                g2.drawImage(
                        image, 0, 0, getWidth(), getHeight(), this
                );

                g2.dispose();
            }
        };

        imageLabel.setOpaque(false);
        imageLabel.setMinimumSize(new java.awt.Dimension(0, 200));

        imageLabel.setIcon(loadMenuImage(item.getImagePath()));

        CustomTextField nameField = new CustomTextField();

        nameField.setText(item.getName());
        nameField.setEditable(false);
        nameField.setFocusable(false);

        nameField.setHorizontalAlignment(SwingConstants.RIGHT);
        nameField.setFont(new Font("Poppins", Font.BOLD, 18));

        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(cardColor);
        nameField.setBackgroundColor(cardColor);
        nameField.setBorderColor(cardColor);
        nameField.setFocusColor(cardColor);

        nameField.setPreferredSize(new java.awt.Dimension(204, 15));

        JToggleButton availableButton = new JToggleButton() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                boolean available = isSelected();

                Color badgeColor = available
                        ? new Color(20, 73, 58)
                        : new Color(75, 48, 59);

                Color textColor = available
                        ? new Color(40, 205, 135)
                        : new Color(205, 145, 155);

                String status = available
                        ? "Available"
                        : "Unavailable";

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(badgeColor);

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 18, 18
                );

                g2.setFont(getFont());
                g2.setColor(textColor);

                java.awt.FontMetrics metrics = g2.getFontMetrics();

                int x = (getWidth() - metrics.stringWidth(status)) / 2;

                int y = (getHeight() - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g2.drawString(status, x, y);
                g2.dispose();
            }
        };

        availableButton.setSelected(item.isAvailable());

        availableButton.setFont(new Font("Poppins", Font.BOLD, 10));

        availableButton.setPreferredSize(
                new java.awt.Dimension(105, 24)
        );

        availableButton.setEnabled(false);
        availableButton.setContentAreaFilled(false);
        availableButton.setBorderPainted(false);
        availableButton.setFocusPainted(false);
        availableButton.setOpaque(false);

        String priceText = "NIS " + item.getPrice()
                .setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();

        CustomTextField priceField = new CustomTextField();

        priceField.setText(priceText);
        priceField.setEditable(false);
        priceField.setFocusable(false);

        priceField.setHorizontalAlignment(SwingConstants.RIGHT);
        priceField.setFont(new Font("Poppins", Font.BOLD, 18));

        priceField.setForeground(new Color(178, 151, 222));

        priceField.setCaretColor(cardColor);
        priceField.setBackgroundColor(cardColor);
        priceField.setBorderColor(cardColor);
        priceField.setFocusColor(cardColor);

        priceField.setPreferredSize(new java.awt.Dimension(204, 15));

        JPanel details = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[]"
        ));

        details.setOpaque(false);

        details.add(availableButton, "right");
        details.add(priceField, "right");

        JButton doneButton = new JButton("Done");

        doneButton.setFont(new Font("Poppins", Font.BOLD, 12));
        doneButton.setForeground(new Color(198, 158, 245));

        doneButton.setContentAreaFilled(false);
        doneButton.setBorderPainted(false);
        doneButton.setFocusPainted(false);
        doneButton.setOpaque(false);

        doneButton.setBorder(BorderFactory.createEmptyBorder());

        doneButton.setCursor(
                new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
        );

        JButton deleteButton = new JButton(
                new MenuIcon(
                        IconType.DELETE,
                        21,
                        new Color(225, 125, 155)
                )
        );

        JButton editButton = new JButton(
                new MenuIcon(
                        IconType.EDIT,
                        21,
                        new Color(190, 165, 225)
                )
        );

        JButton[] iconButtons = {deleteButton, editButton};

        for (JButton button : iconButtons) {

            button.setPreferredSize(new java.awt.Dimension(24, 24));

            button.setContentAreaFilled(false);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setOpaque(false);

            button.setCursor(
                    new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
            );
        }

        JPanel actions = new JPanel(
                new java.awt.FlowLayout(
                        java.awt.FlowLayout.LEFT,
                        5,
                        0
                )
        );

        actions.setOpaque(false);

        actions.add(deleteButton);
        actions.add(editButton);

        editButton.addActionListener(e ->
                enableMenuItemEditing(
                        item,
                        nameField,
                        priceField,
                        availableButton,
                        editButton,
                        deleteButton,
                        doneButton,
                        actions
                )
        );

        // حفظ التعديلات في قاعدة البيانات
        doneButton.addActionListener(e -> {

            String newName = nameField.getText().trim();

            if (newName.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Item name cannot be empty."
                );

                return;
            }

            BigDecimal newPrice;

            try {

                newPrice = new BigDecimal(
                        priceField.getText()
                                .replace("NIS ", "")
                                .trim()
                );

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid price."
                );

                return;
            }

            if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Price must be greater than zero."
                );

                return;
            }

            // الاحتفاظ بالقيم القديمة في حال فشل الحفظ
            String oldName = item.getName();
            BigDecimal oldPrice = item.getPrice();
            boolean oldAvailability = item.isAvailable();

            item.setName(newName);
            item.setPrice(newPrice);
            item.setAvailable(availableButton.isSelected());

            boolean updated = menuItemDAO.updateMenuItem(item);

            if (!updated) {

                // إرجاع القيم القديمة
                item.setName(oldName);
                item.setPrice(oldPrice);
                item.setAvailable(oldAvailability);

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to update item in database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            nameField.setEditable(false);
            nameField.setFocusable(false);
            nameField.setBorderColor(cardColor);
            nameField.setFocusColor(cardColor);

            priceField.setText(
                    "NIS " + newPrice.setScale(
                            2,
                            java.math.RoundingMode.HALF_UP
                    ).toPlainString()
            );

            priceField.setEditable(false);
            priceField.setFocusable(false);
            priceField.setBorderColor(cardColor);
            priceField.setFocusColor(cardColor);

            availableButton.setEnabled(false);

            actions.remove(doneButton);
            actions.add(deleteButton);
            actions.add(editButton);

            actions.revalidate();
            actions.repaint();

            updateStatistics();

            JOptionPane.showMessageDialog(
                    this,
                    "Item updated successfully!"
            );
        });

        // حذف المنتج من قاعدة البيانات
        deleteButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this item?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            boolean deleted = menuItemDAO.deleteMenuItem(item.getId());

            if (!deleted) {

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to delete item from database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            this.menuItems.remove(item);

            selectedItems.removeIf(
                    selectedItem -> selectedItem.getId() == item.getId()
            );

            java.awt.Container cardsPanel = card.getParent();

            if (cardsPanel != null) {

                cardsPanel.remove(card);
                cardsPanel.revalidate();
                cardsPanel.repaint();
            }

            updateStatistics();

            JOptionPane.showMessageDialog(
                    this,
                    "Item deleted successfully!"
            );
        });

        card.add(imageLabel, "growx, h 200!");
        card.add(nameField, "growx");
        card.add(details, "growx");
        card.add(actions, "left");

        return card;
    }

    // ================= ENABLE EDITING =================

    private void enableMenuItemEditing(
            MenuItem item,
            CustomTextField nameField,
            CustomTextField priceField,
            JToggleButton availableButton,
            JButton editButton,
            JButton deleteButton,
            JButton doneButton,
            JPanel actions
    ) {

        Color editBorderColor = new Color(185, 155, 225);

        nameField.setEditable(true);
        nameField.setFocusable(true);
        nameField.setBorderColor(editBorderColor);
        nameField.setFocusColor(editBorderColor);

        priceField.setEditable(true);
        priceField.setFocusable(true);
        priceField.setBorderColor(editBorderColor);
        priceField.setFocusColor(editBorderColor);

        availableButton.setSelected(item.isAvailable());
        availableButton.setEnabled(true);

        actions.remove(editButton);
        actions.remove(deleteButton);
        actions.add(doneButton);

        actions.revalidate();
        actions.repaint();
    }

    // ================= ADMIN CARDS PANEL =================

    private JPanel createAdminMenuCardsPanel(
            ArrayList<MenuItem> menuItems
    ) {

        int minimumCardWidth = 220;
        int gap = 7;

        int[] currentColumns = {1};

        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gap " + gap,
                "[grow, fill]",
                "[]"
        ));

        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(null);

        if (menuItems != null) {

            for (MenuItem item : menuItems) {

                cardsPanel.add(
                        createAdminMenuCard(item),
                        "align center"
                );
            }
        }

        cardsPanel.addComponentListener(
                new java.awt.event.ComponentAdapter() {

            @Override
            public void componentResized(
                    java.awt.event.ComponentEvent e
            ) {

                int width = cardsPanel.getWidth();

                int columns = Math.max(
                        1,
                        (width + gap) / (minimumCardWidth + gap)
                );

                if (columns == currentColumns[0]) {
                    return;
                }

                currentColumns[0] = columns;

                java.awt.Component[] cards = cardsPanel.getComponents();

                cardsPanel.removeAll();

                StringBuilder columnConstraints = new StringBuilder();

                for (int i = 0; i < columns; i++) {
                    columnConstraints.append("[grow, fill]");
                }

                cardsPanel.setLayout(new MigLayout(
                        "insets 0, fillx, wrap " + columns + ", gap " + gap,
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

    // ================= INIT COMPONENTS =================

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
