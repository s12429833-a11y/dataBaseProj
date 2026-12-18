
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;

public class AddTocartPanel extends javax.swing.JPanel {

    private final ArrayList<CustomTextField> quantityFields =
            new ArrayList<>();

    private final ArrayList<CustomTextField> nameFields =
            new ArrayList<>();

    private final ArrayList<CustomTextField> priceFields =
            new ArrayList<>();

    private GameSideButton addOrderButton;
    private GameSideButton cancelButton;

    private JLabel totalLabel;

    private final WalletManager walletManager;

    // DAO for saving orders and processing payment
    private final OrderDAO orderDAO = new OrderDAO();

    public AddTocartPanel(
            ArrayList<MenuItem> selectedItems,
            ArrayList<Order> orders,
            int orderId,
            int playerId,
            WalletManager walletManager
    ) {

        this.walletManager = walletManager;

        Color background = new Color(15, 18, 43);
        Color cardColor = new Color(39, 44, 76);
        Color purple = new Color(105, 66, 151);
        Color lightPurple = new Color(215, 195, 245);
        Color selectedPurple = new Color(78, 48, 115);
        Color darkerBorder = new Color(29, 33, 61);
        Color selectedBorder = new Color(190, 155, 230);
        Color muted = new Color(170, 170, 195);

        setLayout(new MigLayout(
                "insets 20, fillx, wrap 1, gap 10",
                "[grow, fill]",
                ""
        ));

        setBackground(background);

        JLabel title = new JLabel("Add to Your Cart");
        title.setFont(new Font("Poppins", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Review your items and choose a quantity for each one"
        );

        subtitle.setFont(new Font("Poppins", Font.PLAIN, 13));
        subtitle.setForeground(muted);

        add(title, "left");
        add(subtitle, "left, wrap");

        if (selectedItems == null || selectedItems.isEmpty()) {

            JLabel emptyMessage = new JLabel(
                    "Please select an item from the menu first."
            );

            emptyMessage.setFont(new Font("Poppins", Font.BOLD, 15));
            emptyMessage.setForeground(lightPurple);

            add(emptyMessage, "center");

        } else {

            for (MenuItem item : selectedItems) {

                JPanel itemPanel = new JPanel(new MigLayout(
                        "insets 12, fillx, gap 8, wrap 3",
                        "[grow, fill][150!][110!]",
                        "[]4[]"
                ));

                itemPanel.setOpaque(false);

                JLabel nameLabel = new JLabel("Item");
                JLabel priceLabel = new JLabel("Unit Price");
                JLabel quantityLabel = new JLabel("Quantity");

                JLabel[] labels = {
                    nameLabel, priceLabel, quantityLabel
                };

                for (JLabel label : labels) {
                    label.setFont(new Font("Poppins", Font.BOLD, 12));
                    label.setForeground(lightPurple);
                }

                CustomTextField nameField = new CustomTextField();

                nameField.setText(item.getName());
                nameField.setEditable(false);
                nameField.setFocusable(false);
                nameField.setForeground(Color.WHITE);
                nameField.setBackgroundColor(cardColor);
                nameField.setBorderColor(lightPurple);
                nameField.setFocusColor(darkerBorder);
                nameField.setPreferredSize(
                        new java.awt.Dimension(250, 44)
                );

                nameField.setBorder(
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                );

                String itemPrice = "NIS " + item.getPrice()
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString();

                CustomTextField priceField = new CustomTextField();

                priceField.setText(itemPrice);
                priceField.setEditable(false);
                priceField.setFocusable(false);
                priceField.setForeground(lightPurple);
                priceField.setBackgroundColor(cardColor);
                priceField.setBorderColor(lightPurple);
                priceField.setFocusColor(darkerBorder);
                priceField.setPreferredSize(
                        new java.awt.Dimension(150, 44)
                );

                priceField.setBorder(
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                );

                CustomTextField quantityField = new CustomTextField();

                quantityField.setText("1");
                quantityField.setForeground(Color.WHITE);
                quantityField.setBackgroundColor(cardColor);
                quantityField.setBorderColor(lightPurple);
                quantityField.setFocusColor(lightPurple);
                quantityField.setPreferredSize(
                        new java.awt.Dimension(110, 44)
                );

                quantityField.setBorder(
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                );

                nameFields.add(nameField);
                priceFields.add(priceField);
                quantityFields.add(quantityField);

                itemPanel.add(nameLabel);
                itemPanel.add(priceLabel);
                itemPanel.add(quantityLabel);

                itemPanel.add(nameField, "growx");
                itemPanel.add(priceField, "growx");
                itemPanel.add(quantityField, "growx");

                add(itemPanel, "growx");
            }
        }

        // Total label

        totalLabel = new JLabel("Total: NIS 0.00");
        totalLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        totalLabel.setForeground(Color.WHITE);

        add(totalLabel, "right, gapy 8");

        // Buttons

        addOrderButton = new GameSideButton("Add Order", "");
        cancelButton = new GameSideButton("Cancel", "");

        GameSideButton[] buttons = {
            addOrderButton, cancelButton
        };

        for (GameSideButton button : buttons) {

            button.setButtonColors(cardColor, selectedPurple);
            button.setBorderColors(purple, selectedBorder);
            button.setForeground(lightPurple);
            button.setFont(new Font("Poppins", Font.BOLD, 13));

            button.setPreferredSize(
                    new java.awt.Dimension(145, 44)
            );

            button.addChangeListener(e ->
                    button.setForeground(
                            button.isSelected()
                                    ? Color.WHITE
                                    : lightPurple
                    )
            );
        }

        addOrderButton.setSelected(true);

        addOrderButton.setEnabled(
                selectedItems != null && !selectedItems.isEmpty()
        );

        JPanel buttonsPanel = new JPanel(new MigLayout(
                "insets 0, gap 8, alignx right",
                "[][]",
                "[]"
        ));

        buttonsPanel.setOpaque(false);

        buttonsPanel.add(addOrderButton);
        buttonsPanel.add(cancelButton);

        add(buttonsPanel, "right");

        // Cancel button

        cancelButton.addActionListener(e -> {

            java.awt.Window window =
                    SwingUtilities.getWindowAncestor(
                            AddTocartPanel.this
                    );

            if (window != null) {
                window.dispose();
            }
        });

        // Add Order button

        addOrderButton.addActionListener(e -> {

            if (walletManager == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Wallet manager is not available.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            if (selectedItems == null || selectedItems.isEmpty()) {
                return;
            }

            if (orders == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Orders list is not available.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // 1. Find player

            Player player = walletManager.findPlayer(playerId);

            if (player == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Player was not found.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            BigDecimal total = BigDecimal.ZERO;

            ArrayList<Order> pendingOrders = new ArrayList<>();

            // 2. Validate quantities and calculate total

            try {

                for (int i = 0; i < selectedItems.size(); i++) {

                    MenuItem sourceItem = selectedItems.get(i);

                    String quantityText =
                            quantityFields.get(i).getText().trim();

                    if (quantityText.isEmpty()) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Please enter a quantity for "
                                        + sourceItem.getName(),
                                "Invalid Quantity",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }

                    int quantity = Integer.parseInt(quantityText);

                    if (quantity <= 0) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Quantity must be greater than zero.",
                                "Invalid Quantity",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }

                    BigDecimal itemPrice = sourceItem.getPrice();

                    if (itemPrice == null
                            || itemPrice.compareTo(BigDecimal.ZERO) < 0) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Invalid price for " + sourceItem.getName(),
                                "Invalid Item",
                                JOptionPane.WARNING_MESSAGE
                        );

                        return;
                    }

                    BigDecimal lineTotal = itemPrice.multiply(
                            BigDecimal.valueOf(quantity)
                    );

                    total = total.add(lineTotal);

                    // Create a copy of the menu item

                    MenuItem orderItem = new MenuItem(
                            sourceItem.getId(),
                            sourceItem.getName(),
                            sourceItem.getPrice(),
                            sourceItem.isFood(),
                            sourceItem.isAvailable(),
                            sourceItem.getImagePath()
                    );

                    // Create order line

                    Order order = new Order(
                            orderItem,
                            quantity,
                            playerId
                    );

                    // The DAO will generate the order ID
                    // and assign the same ID to every item.

                    pendingOrders.add(order);
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid whole numbers for quantities.",
                        "Invalid Quantity",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // 3. Round total

            total = total.setScale(2, RoundingMode.HALF_UP);

            totalLabel.setText(
                    "Total: NIS " + total.toPlainString()
            );

            // 4. Check balance before processing payment

            BigDecimal currentBalance = BigDecimal.valueOf(
                    player.getBalance()
            ).setScale(2, RoundingMode.HALF_UP);

            if (currentBalance.compareTo(total) < 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Insufficient balance!\n\n"
                        + "Order Total: NIS " + total.toPlainString()
                        + "\nYour Balance: NIS "
                        + currentBalance.toPlainString(),
                        "Insufficient Balance",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // 5. Save order and deduct balance in ONE transaction

            boolean saved = orderDAO.placeOrder(
                    pendingOrders,
                    playerId,
                    total
            );

            if (!saved) {

                JOptionPane.showMessageDialog(
                        this,
                        "The order could not be completed.\n"
                        + "Please check your balance or try again.",
                        "Order Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // 6. Add saved order lines to the local list

            orders.addAll(pendingOrders);

            // 7. Refresh orders page

            java.awt.Window window =
                    SwingUtilities.getWindowAncestor(
                            AddTocartPanel.this
                    );

            if (window instanceof mainFrame) {
                ((mainFrame) window).refreshOrdersPanel();
            }

            // 8. Get updated player balance from database

            Player updatedPlayer = walletManager.findPlayer(playerId);

            BigDecimal remainingBalance = BigDecimal.ZERO;

            if (updatedPlayer != null) {

                remainingBalance = BigDecimal.valueOf(
                        updatedPlayer.getBalance()
                ).setScale(2, RoundingMode.HALF_UP);
            }

            // 9. Show success message

            JOptionPane.showMessageDialog(
                    this,
                    "Order placed successfully!\n\n"
                    + "Total Paid: NIS " + total.toPlainString()
                    + "\nRemaining Balance: NIS "
                    + remainingBalance.toPlainString(),
                    "Order Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // 10. Close cart window

            if (window != null) {
                window.dispose();
            }
        });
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
