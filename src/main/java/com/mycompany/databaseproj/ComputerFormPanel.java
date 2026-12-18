
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import net.miginfocom.swing.MigLayout;

public class ComputerFormPanel extends javax.swing.JPanel {

    private final ArrayList<Computer> computers;
    private final boolean editMode;

    private final ComputerDAO computerDAO;

    private final Color background = new Color(15, 18, 43);
    private final Color cardColor = new Color(39, 44, 76);
    private final Color lightPurple = new Color(215, 195, 245);
    private final Color darkPurple = new Color(65, 39, 98);
    private final Color focusPurple = new Color(155, 115, 205);

    private final CustomTextField computerIdField = new CustomTextField();
    private final CustomTextField nameField = new CustomTextField();
    private final CustomTextField hourlyRateField = new CustomTextField();

    private final GameSideButton availableButton =
            new GameSideButton("Available", "");

    private final GameSideButton inUseButton =
            new GameSideButton("In Use", "");

    private final GameSideButton maintenanceButton =
            new GameSideButton("Maintenance", "");

    private final GameSideButton actionButton;

    private final GameSideButton cancelButton =
            new GameSideButton("Cancel", "");

    public ComputerFormPanel(ArrayList<Computer> computers,
                             boolean editMode) {

        initComponents();

        this.computers = computers;
        this.editMode = editMode;
        this.computerDAO = new ComputerDAO();

        setLayout(new MigLayout(
                "insets 24, fillx, wrap 1, gap 8",
                "[grow, fill]",
                "[]"
        ));

        setBackground(background);

        actionButton = new GameSideButton(
                editMode ? "Edit Computer" : "Add Computer",
                ""
        );

        if (editMode) {
            styleTextField(computerIdField, "Computer ID");

            add(createLabel("Computer ID"));
            add(computerIdField, "growx, h 44!");
        }

        styleTextField(nameField, "Computer name");
        styleTextField(hourlyRateField, "Hourly rate");

        add(createLabel("Computer name"));
        add(nameField, "growx, h 44!");

        add(createLabel("Hourly rate"));
        add(hourlyRateField, "growx, h 44!");

        add(createLabel("Computer status"));

        ButtonGroup statusGroup = new ButtonGroup();

        JPanel statusButtons = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow, fill][grow, fill][grow, fill]",
                "[]"
        ));

        statusButtons.setOpaque(false);

        configureStatusButton(
                availableButton,
                new Color(20, 73, 58),
                new Color(40, 205, 135)
        );

        configureStatusButton(
                inUseButton,
                new Color(78, 46, 48),
                new Color(245, 130, 75)
        );

        configureStatusButton(
                maintenanceButton,
                new Color(75, 48, 59),
                new Color(220, 115, 135)
        );

        statusGroup.add(availableButton);
        statusGroup.add(inUseButton);
        statusGroup.add(maintenanceButton);

        statusButtons.add(availableButton, "growx, h 42!");
        // statusButtons.add(inUseButton, "growx, h 42!");
        statusButtons.add(maintenanceButton, "growx, h 42!");

        add(statusButtons, "growx");

        styleActionButton(actionButton);
        styleCancelButton(cancelButton);

        cancelButton.addActionListener(e -> closeForm());

        actionButton.addActionListener(e -> {
            if (editMode) {
                editComputer();
            } else {
                addComputer();
            }
        });

        JPanel actionButtons = new JPanel(new MigLayout(
                "insets 0, alignx center, gap 10",
                "[][]",
                "[]"
        ));

        actionButtons.setOpaque(false);

        actionButtons.add(actionButton, "w 160!, h 42!");
        actionButtons.add(cancelButton, "w 120!, h 42!");

        add(actionButtons, "growx, center");
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Poppins", Font.BOLD, 12));
        label.setForeground(lightPurple);

        return label;
    }

    private void styleTextField(CustomTextField field,
                                String placeholder) {

        field.setPlaceholder(placeholder);
        field.setBackgroundColor(cardColor);
        field.setBorderColor(darkPurple);
        field.setFocusColor(focusPurple);
        field.setForeground(Color.WHITE);
        field.setFont(new Font("Poppins", Font.PLAIN, 13));
        field.setPreferredSize(new java.awt.Dimension(300, 44));

        field.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        );
    }

    private void configureStatusButton(GameSideButton button,
                                       Color selectedColor,
                                       Color selectedBorder) {

        button.setButtonColors(
                new Color(55, 61, 80),
                selectedColor
        );

        button.setBorderColors(
                new Color(45, 47, 65),
                selectedBorder
        );

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Poppins", Font.PLAIN, 11));
        button.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void styleActionButton(GameSideButton button) {

        button.setButtonColors(
                darkPurple,
                new Color(85, 52, 120)
        );

        button.setBorderColors(
                new Color(105, 75, 140),
                new Color(190, 155, 230)
        );

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Poppins", Font.BOLD, 12));
        button.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void styleCancelButton(GameSideButton button) {

        button.setButtonColors(
                cardColor,
                darkPurple
        );

        button.setBorderColors(
                lightPurple,
                new Color(190, 155, 230)
        );

        button.setForeground(lightPurple);
        button.setFont(new Font("Poppins", Font.BOLD, 12));
        button.setHorizontalAlignment(SwingConstants.CENTER);
    }

    // Add computer to PostgreSQL
    private void addComputer() {

        String name = nameField.getText().trim();
        String rateText = hourlyRateField.getText().trim();

        ComputerStatus status = getSelectedStatus();

        if (name.isEmpty() || rateText.isEmpty() || status == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            BigDecimal rate = new BigDecimal(rateText);

            if (rate.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Hourly rate must be greater than zero."
                );

                return;
            }

            Computer newComputer = computerDAO.addComputer(
                    name,
                    status,
                    rate
            );

            if (newComputer == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not add computer.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // Update local list after successful database insertion
            computers.add(newComputer);

            JOptionPane.showMessageDialog(
                    this,
                    "Computer added successfully."
            );

            closeForm();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid hourly rate.",
                    "Invalid Rate",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // Update computer in PostgreSQL
    private void editComputer() {

        String idText = computerIdField.getText().trim();
        String name = nameField.getText().trim();
        String rateText = hourlyRateField.getText().trim();

        ComputerStatus status = getSelectedStatus();

        if (idText.isEmpty()
                || name.isEmpty()
                || rateText.isEmpty()
                || status == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            int computerId = Integer.parseInt(idText);
            BigDecimal rate = new BigDecimal(rateText);

            if (computerId <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid computer ID."
                );

                return;
            }

            if (rate.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Hourly rate must be greater than zero."
                );

                return;
            }

            Computer existingComputer = null;

            for (Computer computer : computers) {

                if (computer.getComputerId() == computerId) {
                    existingComputer = computer;
                    break;
                }
            }

            if (existingComputer == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Computer ID was not found.",
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            Computer updatedComputer = new Computer(
                    computerId,
                    name,
                    status,
                    rate
            );

            boolean updated = computerDAO.updateComputer(
                    updatedComputer
            );

            if (!updated) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update computer.",
                        "Update Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // Update local list only after successful database update
            existingComputer.setComputerName(name);
            existingComputer.setHourlyRate(rate);
            existingComputer.setStatus(status);

            JOptionPane.showMessageDialog(
                    this,
                    "Computer updated successfully."
            );

            closeForm();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid computer ID and hourly rate.",
                    "Invalid Information",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void closeForm() {

        java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window != null) {
            window.dispose();
        }
    }

    private ComputerStatus getSelectedStatus() {

        if (availableButton.isSelected()) {
            return ComputerStatus.AVAILABLE;
        }

        if (inUseButton.isSelected()) {
            return ComputerStatus.IN_USE;
        }

        if (maintenanceButton.isSelected()) {
            return ComputerStatus.MAINTENANCE;
        }

        return null;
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
