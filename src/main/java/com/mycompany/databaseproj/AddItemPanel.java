
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Font;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.miginfocom.swing.MigLayout;

public class AddItemPanel extends javax.swing.JPanel {

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    public AddItemPanel(ArrayList<MenuItem> menuItems) {

        Color background = new Color(15, 18, 43);
        Color cardColor = new Color(39, 44, 76);
        Color purple = new Color(105, 66, 151);
        Color turquoise = new Color(34, 197, 221);
        Color lightPurple = new Color(215, 195, 245);
        Color hoverPurple = new Color(190, 160, 235);

        setLayout(new MigLayout(
                "insets 20, fillx, wrap 2",
                "[][grow, fill]",
                "[][][][][][][][]"
        ));

        setBackground(background);

        // Title
        JLabel title = new JLabel(" Add New Item :)");
        title.setFont(new Font("Poppins", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage your café menu");
        subtitle.setFont(new Font("Poppins", Font.PLAIN, 15));
        subtitle.setForeground(Color.WHITE);

        add(title, "span 2, left, wrap");
        add(subtitle, "span 2, left, wrap");

        // Name Field
        CustomTextField nameField = new CustomTextField();
        nameField.setPlaceholder("Item name");
        nameField.setBackgroundColor(cardColor);
        nameField.setBorderColor(purple);
        nameField.setFocusColor(turquoise);
        nameField.setPreferredSize(new java.awt.Dimension(300, 44));

        // Price Field
        CustomTextField priceField = new CustomTextField();
        priceField.setPlaceholder("Price");
        priceField.setBackgroundColor(cardColor);
        priceField.setBorderColor(purple);
        priceField.setFocusColor(turquoise);
        priceField.setPreferredSize(new java.awt.Dimension(300, 44));

        // Image Field
        CustomTextField imagePathField = new CustomTextField();
        imagePathField.setPlaceholder("Choose item image");
        imagePathField.setBackgroundColor(cardColor);
        imagePathField.setBorderColor(purple);
        imagePathField.setFocusColor(turquoise);
        imagePathField.setPreferredSize(new java.awt.Dimension(250, 44));
        imagePathField.setEditable(false);
        imagePathField.setFocusable(false);

        // Browse Button
        GameSideButton browseButton = new GameSideButton("Browse", "");

        browseButton.setButtonColors(cardColor, purple);
        browseButton.setBorderColors(
                new Color(55, 61, 96),
                new Color(198, 158, 245)
        );

        // Image Panel
        JPanel imagePanel = new JPanel(new MigLayout("insets 0, fillx"));
        imagePanel.setOpaque(false);

        imagePanel.add(imagePathField, "growx");
        imagePanel.add(browseButton);

        // Category Buttons
        GameSideButton foodButton = new GameSideButton("Food", "");
        GameSideButton drinkButton = new GameSideButton("Drinks", "");

        GameSideButton[] categoryButtons = {
            foodButton, drinkButton
        };

        ButtonGroup categoryGroup = new ButtonGroup();

        for (GameSideButton button : categoryButtons) {

            button.setButtonColors(cardColor, purple);

            button.setBorderColors(
                    new Color(55, 61, 96),
                    new Color(198, 158, 245)
            );

            categoryGroup.add(button);
        }

        foodButton.setSelected(true);

        JPanel categoryPanel = new JPanel(new MigLayout("insets 0"));
        categoryPanel.setOpaque(false);

        categoryPanel.add(foodButton);
        categoryPanel.add(drinkButton);

        // Availability Button
        JToggleButton availableButton = new JToggleButton() {

            @Override
            protected void paintComponent(java.awt.Graphics g) {

                java.awt.Graphics2D g2 =
                        (java.awt.Graphics2D) g.create();

                boolean available = isSelected();

                Color badgeColor = available
                        ? new Color(20, 73, 58)
                        : new Color(75, 48, 59);

                Color textColor = available
                        ? new Color(40, 205, 135)
                        : new Color(205, 145, 155);

                String status = available
                        ? "Available" : "Unavailable";

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(badgeColor);

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 18, 18
                );

                g2.setFont(getFont());
                g2.setColor(textColor);

                java.awt.FontMetrics metrics = g2.getFontMetrics();

                int x = (getWidth()
                        - metrics.stringWidth(status)) / 2;

                int y = (getHeight()
                        - metrics.getHeight()) / 2
                        + metrics.getAscent();

                g2.drawString(status, x, y);
                g2.dispose();
            }
        };

        availableButton.setSelected(true);
        availableButton.setFont(new Font("Poppins", Font.BOLD, 10));

        availableButton.setPreferredSize(
                new java.awt.Dimension(105, 24)
        );

        availableButton.setContentAreaFilled(false);
        availableButton.setBorderPainted(false);
        availableButton.setFocusPainted(false);
        availableButton.setOpaque(false);

        // Add Item Button
        JButton addButton = new JButton("Add Item");

        addButton.setFont(new Font("Poppins", Font.BOLD, 14));
        addButton.setForeground(lightPurple);
        addButton.setContentAreaFilled(false);
        addButton.setBorderPainted(false);
        addButton.setFocusPainted(false);
        addButton.setOpaque(false);

        addButton.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                addButton.setForeground(hoverPurple);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                addButton.setForeground(lightPurple);
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                addButton.setForeground(hoverPurple);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                addButton.setForeground(lightPurple);
            }
        });

        // Labels
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(Color.WHITE);

        JLabel priceLabel = new JLabel("Price:");
        priceLabel.setForeground(Color.WHITE);

        JLabel imageLabel = new JLabel("Image:");
        imageLabel.setForeground(Color.WHITE);

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setForeground(Color.WHITE);

        JLabel availabilityLabel = new JLabel("Availability:");
        availabilityLabel.setForeground(Color.WHITE);

        // Layout
        add(nameLabel);
        add(nameField, "growx");

        add(priceLabel);
        add(priceField, "growx");

        add(imageLabel);
        add(imagePanel, "growx");

        add(categoryLabel);
        add(categoryPanel, "growx");

        add(availabilityLabel);
        add(availableButton);

        add(new JLabel());
        add(addButton, "right");

        // Browse Image Action
        browseButton.addActionListener(e -> {

            JFileChooser fileChooser = new JFileChooser();

            FileNameExtensionFilter filter =
                    new FileNameExtensionFilter(
                            "Image Files (*.jpg, *.jpeg, *.png)",
                            "jpg", "jpeg", "png"
                    );

            fileChooser.setFileFilter(filter);

            int result = fileChooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                File selectedFile = fileChooser.getSelectedFile();

                imagePathField.setText(
                        selectedFile.getAbsolutePath()
                );
            }
        });

        // Add Item Action
        addButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String imagePath = imagePathField.getText().trim();

            // Validate name and price
            if (name.isEmpty() || priceText.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter the item name and price."
                );

                return;
            }

            BigDecimal price;

            try {

                price = new BigDecimal(priceText);

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid price."
                );

                return;
            }

            if (price.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Price must be greater than zero."
                );

                return;
            }

            // Create MenuItem
            // ID = 0 because PostgreSQL generates the ID
           // Create MenuItem
MenuItem newItem = new MenuItem(
        0,
        name,
        price,
        foodButton.isSelected(),
        availableButton.isSelected(),
        imagePath.isEmpty() ? null : imagePath
);

// Save item in PostgreSQL
MenuItem savedItem = menuItemDAO.addMenuItem(newItem);

if (savedItem != null) {

    // Add to ArrayList after successful database insertion
    menuItems.add(savedItem);

    JOptionPane.showMessageDialog(
            this,
            "Item added successfully!"
    );

    java.awt.Window window =
            SwingUtilities.getWindowAncestor(this);

    if (window != null) {
        window.dispose();
    }

} else {

    JOptionPane.showMessageDialog(
            this,
            "Failed to add item to the database.",
            "Database Error",
            JOptionPane.ERROR_MESSAGE
    );
}
        });
    }
}
