
package com.mycompany.databaseproj;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.miginfocom.swing.MigLayout;

public class employeePanel extends javax.swing.JPanel {

    private ArrayList<employee> employees = new ArrayList<>();

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private boolean isAdmin;

    private JPanel employeesGrid;
    private CustomTextField searchField;
    private JButton addEmployee;

    private String selectedCategory = "ALL";

    private final Map<String, GameSideButton> categoryButtons =
            new LinkedHashMap<>();

    private JLabel totalNumber;

    private final Color BG = new Color(15, 19, 43);
    private final Color CARD = new Color(35, 42, 78);
    private final Color PURPLE = new Color(78, 58, 115);
    private final Color LIGHT_PURPLE = new Color(190, 165, 225);
    private final Color MUTED = new Color(174, 170, 200);
    private final Color CHIP_COLOR = new Color(38, 32, 65);

    public employeePanel(boolean isAdmin) {

        initComponents();

        this.isAdmin = isAdmin;

        setLayout(new BorderLayout());
        setBackground(BG);

        loadEmployeesFromDatabase();

        init();
    }

    // Load employees from PostgreSQL
    private void loadEmployeesFromDatabase() {

        try {

            employees = employeeDAO.getAllEmployees();

        } catch (java.sql.SQLException e) {

            e.printStackTrace();

            employees = new ArrayList<>();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load employees from the database.\n"
                    + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Refresh employees from database
    private void refreshEmployeesFromDatabase() {

        try {

            employees = employeeDAO.getAllEmployees();

            totalNumber.setText(String.valueOf(employees.size()));

            refreshEmployees();

        } catch (java.sql.SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not refresh employees.\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Main UI
    public void init() {

        JPanel mainPanel = new JPanel(new MigLayout(
                "fill, wrap 1, insets 30 35 30 35, gapy 20",
                "[grow, fill]"
        ));

        mainPanel.setBackground(BG);

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][][]"
        ));

        header.setOpaque(false);

        JLabel title = new JLabel("Employees");

        title.setFont(new Font("Poppins", Font.BOLD, 27));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                isAdmin
                ? "Manage your GameCafe team"
                : "Meet Our Team, The Heart of GameCafe"
        );

        subtitle.setFont(new Font("Poppins", Font.BOLD, 13));
        subtitle.setForeground(MUTED);

        JPanel titlePanel = new JPanel(new MigLayout(
                "wrap 1, insets 0, gapy 5"
        ));

        titlePanel.setOpaque(false);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, "growx");

        if (isAdmin) {

            addEmployee = new JButton("+ Add Employee");

            addEmployee.setFont(
                    new Font("Poppins", Font.BOLD, 20)
            );

            addEmployee.setForeground(
                    new Color(170, 140, 225)
            );

            addEmployee.setOpaque(false);
            addEmployee.setContentAreaFilled(false);
            addEmployee.setBorderPainted(false);
            addEmployee.setFocusPainted(false);

            addEmployee.setCursor(
                    new java.awt.Cursor(
                            java.awt.Cursor.HAND_CURSOR
                    )
            );

            addEmployee.setPreferredSize(
                    new Dimension(130, 45)
            );

            addEmployee.addMouseListener(
                    new java.awt.event.MouseAdapter() {

                @Override
                public void mouseEntered(
                        java.awt.event.MouseEvent e
                ) {

                    addEmployee.setForeground(
                            new Color(205, 180, 250)
                    );
                }

                @Override
                public void mouseExited(
                        java.awt.event.MouseEvent e
                ) {

                    addEmployee.setForeground(
                            new Color(170, 140, 225)
                    );
                }
            });

            addEmployee.addActionListener(
                    e -> openAddEmployeeFrame()
            );

            header.add(addEmployee, "h 42!");

        } else {

            URL iconURL = getClass().getResource(
                    "/images/employeeIcon.png"
            );

            if (iconURL != null) {

                Image gamepad = new ImageIcon(iconURL).getImage();

                JLabel padIcon = new JLabel() {

                    @Override
                    protected void paintComponent(Graphics g) {

                        super.paintComponent(g);

                        Graphics2D g2 =
                                (Graphics2D) g.create();

                        g2.setRenderingHint(
                                java.awt.RenderingHints.KEY_INTERPOLATION,
                                java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC
                        );

                        g2.drawImage(
                                gamepad,
                                0,
                                0,
                                getWidth(),
                                getHeight(),
                                this
                        );

                        g2.dispose();
                    }
                };

                padIcon.setPreferredSize(
                        new Dimension(55, 55)
                );

                padIcon.setOpaque(false);

                header.add(padIcon, "right, center");
            }
        }

        mainPanel.add(header, "growx");

        JPanel statsPanel = new JPanel(
                new MigLayout("fillx, insets 18", "[grow]")
        ) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(CARD);

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        22,
                        22
                );

                g2.dispose();
            }
        };

        statsPanel.setBackground(CARD);

        JLabel totalTitle = new JLabel("TOTAL EMPLOYEES");

        totalTitle.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        totalTitle.setForeground(MUTED);

        totalNumber = new JLabel(
                String.valueOf(employees.size())
        );

        totalNumber.setFont(
                new Font("Poppins", Font.BOLD, 28)
        );

        totalNumber.setForeground(Color.WHITE);

        statsPanel.add(totalTitle, "wrap");
        statsPanel.add(totalNumber);

        mainPanel.add(statsPanel, "growx, h 95!");

        searchField = new CustomTextField();

        searchField.setPlaceholder("Search Employee...");
        searchField.setBorderColor(LIGHT_PURPLE);
        searchField.setIcon("/images/searchIcon.png");
        searchField.setFocusColor(
                new Color(170, 140, 220)
        );

        mainPanel.add(searchField, "growx, h 45!");

        JPanel categoriesPanel = new JPanel(
                new MigLayout("insets 0, gapx 10")
        );

        categoriesPanel.setOpaque(false);

        String[] categories = {
            "ALL", "CASHIER", "CHEF"
        };

        for (String category : categories) {

            GameSideButton button =
                    new GameSideButton(category, "");

            categoryButtons.put(category, button);

            button.addActionListener(e -> {

                selectedCategory = category;

                updateCategoryButtons();
                refreshEmployees();
            });

            categoriesPanel.add(button);
        }

        mainPanel.add(categoriesPanel, "growx");

        employeesGrid = new JPanel(new MigLayout(
                "fillx, wrap 4, insets 0, gap 12",
                "[grow, fill][grow, fill][grow, fill][grow, fill]"
        ));

        employeesGrid.setOpaque(false);

        refreshEmployees();
        updateCategoryButtons();

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshEmployees();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshEmployees();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshEmployees();
            }
        });

        JScrollPane cardsScroll =
                new JScrollPane(employeesGrid);

        cardsScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        cardsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        cardsScroll.setBorder(null);
        cardsScroll.setViewportBorder(null);
        cardsScroll.setOpaque(false);
        cardsScroll.setBackground(BG);

        cardsScroll.getViewport().setOpaque(false);
        cardsScroll.getViewport().setBackground(BG);

        JScrollBar verticalBar =
                cardsScroll.getVerticalScrollBar();

        verticalBar.setPreferredSize(
                new Dimension(8, 0)
        );

        verticalBar.setUnitIncrement(18);
        verticalBar.setOpaque(false);
        verticalBar.setBorder(
                BorderFactory.createEmptyBorder()
        );

        verticalBar.setUI(
                new javax.swing.plaf.basic.BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {

                thumbColor = new Color(155, 115, 205);
                trackColor = BG;
            }

            @Override
            protected JButton createDecreaseButton(
                    int orientation
            ) {
                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(
                    int orientation
            ) {
                return createEmptyButton();
            }

            private JButton createEmptyButton() {

                JButton button = new JButton();

                button.setPreferredSize(
                        new Dimension(0, 0)
                );

                button.setMinimumSize(
                        new Dimension(0, 0)
                );

                button.setMaximumSize(
                        new Dimension(0, 0)
                );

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

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                        new Color(155, 115, 205)
                );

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

        mainPanel.add(
                cardsScroll,
                "grow, push"
        );

        add(mainPanel, BorderLayout.CENTER);
    }

    // Create employee card
    private JPanel createEmployeeCard(employee emp) {

        JPanel card = new JPanel(new MigLayout(
                "fillx, wrap 1, insets 15, gapy 10, hidemode 3",
                "[grow, fill]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(CARD);

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        22,
                        22
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);
        card.setBackground(CARD);

        JPanel topPanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[]10[grow][]"
        ));

        topPanel.setOpaque(false);

        JLabel imageLabel = new JLabel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(PURPLE);

                g2.fillOval(
                        0,
                        0,
                        getWidth(),
                        getHeight()
                );

                g2.setClip(
                        new java.awt.geom.Ellipse2D.Float(
                                0,
                                0,
                                getWidth(),
                                getHeight()
                        )
                );

                super.paintComponent(g2);

                g2.dispose();
            }
        };

        imageLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        imageLabel.setVerticalAlignment(
                SwingConstants.CENTER
        );

        imageLabel.setPreferredSize(
                new Dimension(55, 55)
        );

        imageLabel.setMinimumSize(
                new Dimension(55, 55)
        );

        imageLabel.setOpaque(false);

        String imagePath = emp.getImagePath();

        ImageIcon original = null;

        if (imagePath != null && !imagePath.trim().isEmpty()) {

            File imageFile = new File(imagePath);

            if (imageFile.isAbsolute() && imageFile.exists()) {

                original = new ImageIcon(imagePath);

            } else {

                URL imageURL =
                        getClass().getResource(imagePath);

                if (imageURL != null) {
                    original = new ImageIcon(imageURL);
                }
            }
        }

        if (original != null && original.getIconWidth() > 0) {

            Image scaled = original.getImage().getScaledInstance(
                    55,
                    55,
                    Image.SCALE_SMOOTH
            );

            imageLabel.setIcon(
                    new ImageIcon(scaled)
            );

        } else {

            String employeeName = emp.getEmployeeName();

            imageLabel.setText(
                    employeeName == null || employeeName.isEmpty()
                    ? "?"
                    : employeeName.substring(0, 1).toUpperCase()
            );

            imageLabel.setFont(
                    new Font("Poppins", Font.BOLD, 23)
            );

            imageLabel.setForeground(Color.WHITE);
        }

        CustomTextField2 nameField =
                new CustomTextField2();

        nameField.setText(emp.getEmployeeName());
        nameField.setEditable(false);
        nameField.setFocusable(false);
        nameField.setBackgroundColor(CARD);
        nameField.setBorderColor(CARD);
        nameField.setFocusColor(LIGHT_PURPLE);
        nameField.setPreferredSize(
                new Dimension(150, 27)
        );

        nameField.setIcon(
                "/images2/employee_name.png"
        );

        CustomTextField2 idField =
                new CustomTextField2();

        idField.setText(
                "ID: " + emp.getEmployeeID()
        );

        idField.setEditable(false);
        idField.setFocusable(false);
        idField.setBackgroundColor(CARD);
        idField.setBorderColor(CARD);
        idField.setFocusColor(LIGHT_PURPLE);
        idField.setPreferredSize(
                new Dimension(150, 27)
        );

        idField.setIcon(
                "/images2/employee_id.png"
        );

        JPanel namePanel = new JPanel(new MigLayout(
                "wrap 1, insets 0, gapy 4"
        ));

        namePanel.setOpaque(false);

        namePanel.add(nameField);
        namePanel.add(idField);

        topPanel.add(imageLabel, "w 55!, h 55!");
        topPanel.add(namePanel, "growx");

        card.add(topPanel, "growx");

        JSeparator separator = new JSeparator();

        separator.setForeground(
                new Color(65, 65, 105)
        );

        card.add(separator, "growx");

        CustomTextField2 roleField =
                new CustomTextField2();

        roleField.setText(
                emp.getRole().toString()
        );

        roleField.setEditable(false);
        roleField.setFocusable(false);
        roleField.setBackgroundColor(CARD);
        roleField.setBorderColor(CARD);
        roleField.setFocusColor(LIGHT_PURPLE);
        roleField.setPreferredSize(
                new Dimension(150, 27)
        );

        roleField.setIcon(
                "/images2/employee_role.png"
        );

        card.add(roleField);

        JPanel roleButtonsPanel =
                new JPanel(new MigLayout(
                        "insets 0, gap 5, fillx",
                        "[grow][grow][grow]"
                ));

        roleButtonsPanel.setOpaque(false);

        GameSideButton cashierButton =
                new GameSideButton("Cashier", "");

        GameSideButton chefButton =
                new GameSideButton("Chef", "");

        GameSideButton adminButton =
                new GameSideButton("Admin", "");

        javax.swing.ButtonGroup roleGroup =
                new javax.swing.ButtonGroup();

        roleGroup.add(cashierButton);
        roleGroup.add(chefButton);
        roleGroup.add(adminButton);

        GameSideButton[] roleButtons = {
            cashierButton,
            chefButton,
            adminButton
        };

        for (GameSideButton button : roleButtons) {

            button.setFont(
                    new Font("Poppins", Font.BOLD, 11)
            );

            button.setButtonColors(
                    CARD,
                    LIGHT_PURPLE
            );

            button.setBorderColors(
                    new Color(100, 85, 135),
                    LIGHT_PURPLE
            );

            button.setForeground(MUTED);

            button.setPreferredSize(
                    new Dimension(75, 32)
            );

            button.addItemListener(e -> {

                if (button.isSelected()) {
                    button.setForeground(BG);
                } else {
                    button.setForeground(MUTED);
                }
            });

            roleButtonsPanel.add(
                    button,
                    "growx, h 32!"
            );
        }

        switch (emp.getRole()) {

            case CASHIER:
                cashierButton.setSelected(true);
                break;

            case CHEF:
                chefButton.setSelected(true);
                break;

            case ADMIN:
                adminButton.setSelected(true);
                break;

            default:
                break;
        }

        roleButtonsPanel.setVisible(false);

        card.add(roleButtonsPanel, "growx");

        CustomTextField2 phoneField =
                new CustomTextField2();

        phoneField.setText(emp.getPhoneNumber());
        phoneField.setEditable(false);
        phoneField.setFocusable(false);
        phoneField.setBackgroundColor(CARD);
        phoneField.setBorderColor(CARD);
        phoneField.setFocusColor(LIGHT_PURPLE);
        phoneField.setPreferredSize(
                new Dimension(150, 27)
        );

        phoneField.setIcon(
                "/images2/employee_phone.png"
        );

        CustomTextField2 emailField =
                new CustomTextField2();

        emailField.setText(emp.getEmail());
        emailField.setEditable(false);
        emailField.setFocusable(false);
        emailField.setBackgroundColor(CARD);
        emailField.setBorderColor(CARD);
        emailField.setFocusColor(LIGHT_PURPLE);
        emailField.setPreferredSize(
                new Dimension(150, 27)
        );

        emailField.setIcon(
                "/images2/employee_email.png"
        );

        if (isAdmin) {

            card.add(emailField);
            card.add(phoneField);

            JPanel buttonsPanel = new JPanel(new MigLayout(
                    "insets 5 0 0 0, fillx",
                    "[grow][]"
            ));

            buttonsPanel.setOpaque(false);

            JButton editButton = new JButton("Edit");

            editButton.setFont(
                    new Font("Poppins", Font.BOLD, 12)
            );

            editButton.setForeground(LIGHT_PURPLE);
            editButton.setBorderPainted(false);
            editButton.setContentAreaFilled(false);
            editButton.setFocusPainted(false);

            editButton.setCursor(
                    new java.awt.Cursor(
                            java.awt.Cursor.HAND_CURSOR
                    )
            );

            JButton saveButton = new JButton("Save");

            saveButton.setFont(
                    new Font("Poppins", Font.BOLD, 12)
            );

            saveButton.setForeground(
                    new Color(130, 220, 170)
            );

            saveButton.setBorderPainted(false);
            saveButton.setContentAreaFilled(false);
            saveButton.setFocusPainted(false);

            saveButton.setCursor(
                    new java.awt.Cursor(
                            java.awt.Cursor.HAND_CURSOR
                    )
            );

            saveButton.setVisible(false);

            URL deleteURL =
                    getClass().getResource("/images/delete.png");

            JButton deleteButton = new JButton("Delete");

            if (deleteURL != null) {

                ImageIcon deleteIcon =
                        new ImageIcon(deleteURL);

                Image deleteImage =
                        deleteIcon.getImage().getScaledInstance(
                                20,
                                20,
                                Image.SCALE_SMOOTH
                        );

                deleteButton.setIcon(
                        new ImageIcon(deleteImage)
                );
            }

            deleteButton.setFont(
                    new Font("Poppins", Font.BOLD, 12)
            );

            deleteButton.setForeground(PURPLE);
            deleteButton.setBorderPainted(false);
            deleteButton.setContentAreaFilled(false);
            deleteButton.setFocusPainted(false);

            deleteButton.setCursor(
                    new java.awt.Cursor(
                            java.awt.Cursor.HAND_CURSOR
                    )
            );

            deleteButton.addActionListener(e -> {

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete this employee?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    deleteEmployee(emp);
                }
            });

            // Edit employee
            editButton.addActionListener(e -> {

                nameField.setEditable(true);
                phoneField.setEditable(true);
                emailField.setEditable(true);

                nameField.setFocusable(true);
                phoneField.setFocusable(true);
                emailField.setFocusable(true);

                nameField.setBorderColor(LIGHT_PURPLE);
                phoneField.setBorderColor(LIGHT_PURPLE);
                emailField.setBorderColor(LIGHT_PURPLE);

                roleField.setVisible(false);
                roleButtonsPanel.setVisible(true);

                editButton.setVisible(false);
                saveButton.setVisible(true);

                nameField.requestFocusInWindow();

                card.revalidate();
                card.repaint();
            });

            // Save employee changes to database
            saveButton.addActionListener(e -> {

                String newName =
                        nameField.getText().trim();

                String newPhone =
                        phoneField.getText().trim();

                String newEmail =
                        emailField.getText().trim();

                EmployeeRole newRole = null;

                if (cashierButton.isSelected()) {
                    newRole = EmployeeRole.CASHIER;

                } else if (chefButton.isSelected()) {
                    newRole = EmployeeRole.CHEF;

                } else if (adminButton.isSelected()) {
                    newRole = EmployeeRole.ADMIN;
                }

                if (newName.isEmpty()
                        || newPhone.isEmpty()
                        || newEmail.isEmpty()
                        || newRole == null) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Please fill all fields!",
                            "Warning",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                employee updatedEmployee = new employee(
                        emp.getEmployeeID(),
                        newName,
                        newPhone,
                        emp.getPasswordHash(),
                        newEmail,
                        newRole,
                        emp.getImagePath(),
                        emp.isActive()
                );

                try {

                    boolean updated =
                            employeeDAO.updateEmployee(
                                    updatedEmployee
                            );

                    if (!updated) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Employee was not updated.",
                                "Update Failed",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    // Update local object only after database success
                    emp.setEmployeeName(newName);
                    emp.setPhoneNumber(newPhone);
                    emp.setEmail(newEmail);
                    emp.setRole(newRole);

                    roleField.setText(
                            newRole.toString()
                    );

                    nameField.setEditable(false);
                    phoneField.setEditable(false);
                    emailField.setEditable(false);

                    nameField.setFocusable(false);
                    phoneField.setFocusable(false);
                    emailField.setFocusable(false);

                    nameField.setBorderColor(CARD);
                    phoneField.setBorderColor(CARD);
                    emailField.setBorderColor(CARD);

                    roleButtonsPanel.setVisible(false);
                    roleField.setVisible(true);

                    saveButton.setVisible(false);
                    editButton.setVisible(true);

                    card.revalidate();
                    card.repaint();

                    JOptionPane.showMessageDialog(
                            this,
                            "Employee updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (java.sql.SQLException ex) {

                    ex.printStackTrace();

                    JOptionPane.showMessageDialog(
                            this,
                            "Could not update employee.\n"
                            + ex.getMessage(),
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            });

            buttonsPanel.add(deleteButton);
            buttonsPanel.add(editButton, "right");
            buttonsPanel.add(saveButton, "right");

            card.add(buttonsPanel, "growx");
        }

        return card;
    }

    // Update category button colors
    private void updateCategoryButtons() {

        for (var entry : categoryButtons.entrySet()) {

            GameSideButton button = entry.getValue();

            button.setButtonColors(
                    CHIP_COLOR,
                    PURPLE
            );

            button.setBorderColors(
                    new Color(65, 57, 88),
                    LIGHT_PURPLE
            );

            if (entry.getKey().equals(selectedCategory)) {

                button.setSelected(true);
                button.setForeground(Color.WHITE);

            } else {

                button.setSelected(false);

                button.setForeground(
                        new Color(205, 195, 220)
                );
            }
        }
    }

    // Delete employee from PostgreSQL
    private void deleteEmployee(employee emp) {

        try {

            boolean deleted =
                    employeeDAO.deleteEmployee(
                            emp.getEmployeeID()
                    );

            if (!deleted) {

                JOptionPane.showMessageDialog(
                        this,
                        "Employee was not found or could not be deleted.",
                        "Delete Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            employees.removeIf(
                    e -> e.getEmployeeID() == emp.getEmployeeID()
            );

            totalNumber.setText(
                    String.valueOf(employees.size())
            );

            refreshEmployees();

            JOptionPane.showMessageDialog(
                    this,
                    "Employee deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (java.sql.SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete employee.\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Refresh employee cards
    private void refreshEmployees() {

        if (employeesGrid == null || searchField == null) {
            return;
        }

        employeesGrid.removeAll();

        String searchText = searchField.getText()
                .trim()
                .toLowerCase();

        for (employee emp : employees) {

            boolean matchesCategory =
                    selectedCategory.equals("ALL")
                    || emp.getRole().name().equals(selectedCategory);

            boolean matchesSearch =
                    (emp.getEmployeeName() != null
                    && emp.getEmployeeName().toLowerCase()
                            .contains(searchText))
                    || String.valueOf(emp.getEmployeeID())
                            .contains(searchText)
                    || (emp.getEmail() != null
                    && emp.getEmail().toLowerCase()
                            .contains(searchText));

            if (matchesCategory && matchesSearch) {

                employeesGrid.add(
                        createEmployeeCard(emp),
                        "growx, pushx"
                );
            }
        }

        employeesGrid.revalidate();
        employeesGrid.repaint();
    }

    // Open Add Employee window
    private void openAddEmployeeFrame() {

        JFrame addFrame =
                new JFrame("Add New Employee");

        addFrame.setSize(480, 690);

        addFrame.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        addFrame.setLocationRelativeTo(null);
        addFrame.setResizable(false);

        JPanel panel = new JPanel(new MigLayout(
                "fillx, wrap 1, insets 22 30 22 30, gapy 5",
                "[grow, fill]"
        ));

        panel.setBackground(BG);

        JLabel title = new JLabel("Add New Employee");

        title.setFont(
                new Font("Poppins", Font.BOLD, 23)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Enter the employee information"
        );

        subtitle.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        subtitle.setForeground(MUTED);

        panel.add(title);
        panel.add(subtitle, "gapbottom 10");

        // Employee ID is generated by PostgreSQL
        JLabel idLabel = new JLabel("Employee ID");

        idLabel.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        idLabel.setForeground(LIGHT_PURPLE);

        CustomTextField2 idField =
                new CustomTextField2();

        idField.setText("Generated automatically");

        idField.setIcon(
                "/images2/employee_id.png"
        );

        idField.setEditable(false);
        idField.setFocusable(false);
        idField.setBackgroundColor(CARD);
        idField.setBorderColor(CARD);

        idField.setPreferredSize(
                new Dimension(150, 36)
        );

        panel.add(idLabel);
        panel.add(idField, "h 38!, gapbottom 4");

        // Full Name
        JLabel nameLabel = new JLabel("Full Name");

        nameLabel.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        nameLabel.setForeground(LIGHT_PURPLE);

        CustomTextField2 nameField =
                new CustomTextField2();

        nameField.setPlaceholder(
                "Enter employee name"
        );

        nameField.setIcon(
                "/images2/employee_name.png"
        );

        nameField.setBackgroundColor(CARD);
        nameField.setBorderColor(
                new Color(100, 85, 135)
        );

        nameField.setFocusColor(LIGHT_PURPLE);

        nameField.setPreferredSize(
                new Dimension(150, 36)
        );

        panel.add(nameLabel);
        panel.add(nameField, "h 38!, gapbottom 4");

        // Email
        JLabel emailLabel = new JLabel("Email");

        emailLabel.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        emailLabel.setForeground(LIGHT_PURPLE);

        CustomTextField2 emailField =
                new CustomTextField2();

        emailField.setPlaceholder(
                "Enter email address"
        );

        emailField.setIcon(
                "/images2/employee_email.png"
        );

        emailField.setBackgroundColor(CARD);
        emailField.setBorderColor(
                new Color(100, 85, 135)
        );

        emailField.setFocusColor(LIGHT_PURPLE);

        emailField.setPreferredSize(
                new Dimension(150, 36)
        );

        panel.add(emailLabel);
        panel.add(emailField, "h 38!, gapbottom 4");

        // Phone Number
        JLabel phoneLabel = new JLabel("Phone Number");

        phoneLabel.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        phoneLabel.setForeground(LIGHT_PURPLE);

        CustomTextField2 phoneField =
                new CustomTextField2();

        phoneField.setPlaceholder(
                "Enter phone number"
        );

        phoneField.setIcon(
                "/images2/employee_phone.png"
        );

        phoneField.setBackgroundColor(CARD);
        phoneField.setBorderColor(
                new Color(100, 85, 135)
        );

        phoneField.setFocusColor(LIGHT_PURPLE);

        phoneField.setPreferredSize(
                new Dimension(150, 36)
        );

        panel.add(phoneLabel);
        panel.add(phoneField, "h 38!, gapbottom 4");

        // Employee Image
        JLabel imageLabelTitle =
                new JLabel("Employee Image");

        imageLabelTitle.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        imageLabelTitle.setForeground(LIGHT_PURPLE);

        CustomTextField2 imagePathField =
                new CustomTextField2();

        imagePathField.setPlaceholder(
                "Choose employee image"
        );

        imagePathField.setEditable(false);
        imagePathField.setFocusable(false);
        imagePathField.setBackgroundColor(CARD);

        imagePathField.setBorderColor(
                new Color(100, 85, 135)
        );

        imagePathField.setFocusColor(LIGHT_PURPLE);

        imagePathField.setPreferredSize(
                new Dimension(150, 36)
        );

        GameSideButton browseButton =
                new GameSideButton("Browse", "");

        browseButton.setFont(
                new Font("Poppins", Font.BOLD, 11)
        );

        browseButton.setButtonColors(CARD, PURPLE);

        browseButton.setBorderColors(
                new Color(100, 85, 135),
                LIGHT_PURPLE
        );

        browseButton.setPreferredSize(
                new Dimension(90, 36)
        );

        JPanel imagePanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow][]"
        ));

        imagePanel.setOpaque(false);

        imagePanel.add(imagePathField, "growx");
        imagePanel.add(browseButton, "h 36!");

        panel.add(imageLabelTitle);
        panel.add(imagePanel, "growx, h 38!, gapbottom 7");

        browseButton.addActionListener(e -> {

            JFileChooser fileChooser =
                    new JFileChooser();

            FileNameExtensionFilter filter =
                    new FileNameExtensionFilter(
                            "Image Files (*.jpg, *.jpeg, *.png)",
                            "jpg",
                            "jpeg",
                            "png"
                    );

            fileChooser.setFileFilter(filter);

            int result =
                    fileChooser.showOpenDialog(addFrame);

            if (result == JFileChooser.APPROVE_OPTION) {

                File selectedFile =
                        fileChooser.getSelectedFile();

                imagePathField.setText(
                        selectedFile.getAbsolutePath()
                );
            }
        });

        // Password
        JLabel passwordLabel =
                new JLabel("Password");

        passwordLabel.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        passwordLabel.setForeground(LIGHT_PURPLE);

        CustomPasswordField passwordField =
                new CustomPasswordField(
                        CARD,
                        new Color(100, 85, 135),
                        LIGHT_PURPLE
                );

        passwordField.setPlaceholder(
                "Enter password"
        );

        passwordField.setIcon(
                "/images/passwordIcon.png"
        );

        passwordField.setBackgroundColor(CARD);
        passwordField.setBorderColor(
                new Color(100, 85, 135)
        );

        passwordField.setFocusColor(LIGHT_PURPLE);
        passwordField.setBackground(CARD);
        passwordField.setOpaque(false);

        passwordField.setPreferredSize(
                new Dimension(150, 38)
        );

        panel.add(passwordLabel);
        panel.add(passwordField, "h 38!, gapbottom 7");

        // Employee Role
        JLabel roleLabel =
                new JLabel("Employee Role");

        roleLabel.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        roleLabel.setForeground(LIGHT_PURPLE);

        panel.add(roleLabel, "gapbottom 3");

        JPanel rolePanel = new JPanel(new MigLayout(
                "insets 0, gap 8, fillx",
                "[grow][grow][grow]"
        ));

        rolePanel.setOpaque(false);

        GameSideButton cashierButton =
                new GameSideButton("Cashier", "");

        GameSideButton chefButton =
                new GameSideButton("Chef", "");

        GameSideButton adminButton =
                new GameSideButton("Admin", "");

        javax.swing.ButtonGroup roleGroup =
                new javax.swing.ButtonGroup();

        roleGroup.add(cashierButton);
        roleGroup.add(chefButton);
        roleGroup.add(adminButton);

        GameSideButton[] roleButtons = {
            cashierButton,
            chefButton,
            adminButton
        };

        for (GameSideButton button : roleButtons) {

            button.setFont(
                    new Font("Poppins", Font.BOLD, 11)
            );

            button.setButtonColors(
                    CARD,
                    PURPLE
            );

            button.setBorderColors(
                    new Color(100, 85, 135),
                    LIGHT_PURPLE
            );

            button.setForeground(MUTED);

            button.setPreferredSize(
                    new Dimension(90, 36)
            );

            button.addItemListener(e -> {

                button.setForeground(
                        button.isSelected()
                        ? Color.WHITE
                        : MUTED
                );
            });

            rolePanel.add(
                    button,
                    "growx, h 36!"
            );
        }

        panel.add(rolePanel, "growx, gapbottom 12");

        // Save and Cancel Buttons
        JPanel buttonsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 10",
                "[grow][grow]"
        ));

        buttonsPanel.setOpaque(false);

        GameSideButton saveButton =
                new GameSideButton("Save Employee", "");

        saveButton.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        saveButton.setButtonColors(
                new Color(105, 78, 145),
                new Color(135, 100, 180)
        );

        saveButton.setBorderColors(
                new Color(145, 115, 185),
                LIGHT_PURPLE
        );

        saveButton.setForeground(Color.WHITE);

        saveButton.setPreferredSize(
                new Dimension(180, 42)
        );

        GameSideButton cancelButton =
                new GameSideButton("Cancel", "");

        cancelButton.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        cancelButton.setButtonColors(
                CARD,
                PURPLE
        );

        cancelButton.setBorderColors(
                new Color(100, 85, 135),
                LIGHT_PURPLE
        );

        cancelButton.setForeground(LIGHT_PURPLE);

        cancelButton.setPreferredSize(
                new Dimension(180, 42)
        );

        // Save Employee to PostgreSQL
        saveButton.addActionListener(e -> {

            String name =
                    nameField.getText().trim();

            String email =
                    emailField.getText().trim();

            String phone =
                    phoneField.getText().trim();

            String imagePath =
                    imagePathField.getText().trim();

            String password =
                    new String(passwordField.getPassword());

            EmployeeRole selectedRole = null;

            if (cashierButton.isSelected()) {
                selectedRole = EmployeeRole.CASHIER;

            } else if (chefButton.isSelected()) {
                selectedRole = EmployeeRole.CHEF;

            } else if (adminButton.isSelected()) {
                selectedRole = EmployeeRole.ADMIN;
            }

            if (name.isEmpty()
                    || email.isEmpty()
                    || phone.isEmpty()
                    || password.isEmpty()
                    || selectedRole == null) {

                JOptionPane.showMessageDialog(
                        addFrame,
                        "Please fill all fields and select a role!",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            try {

                String hashedPassword =
                        hashPassword(password);

                // ID = 0 temporarily.
                // PostgreSQL generates the real employee ID.
                employee newEmployee = new employee(
                        0,
                        name,
                        phone,
                        hashedPassword,
                        email,
                        selectedRole,
                        imagePath.isEmpty() ? null : imagePath,
                        true
                );

                int generatedID =
                        employeeDAO.addEmployee(newEmployee);

                if (generatedID <= 0) {

                    JOptionPane.showMessageDialog(
                            addFrame,
                            "Employee could not be added.",
                            "Add Failed",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                // Create object using the ID returned by PostgreSQL
                employee savedEmployee = new employee(
                        generatedID,
                        name,
                        phone,
                        hashedPassword,
                        email,
                        selectedRole,
                        imagePath.isEmpty() ? null : imagePath,
                        true
                );

                employees.add(savedEmployee);

                totalNumber.setText(
                        String.valueOf(employees.size())
                );

                refreshEmployees();

                JOptionPane.showMessageDialog(
                        addFrame,
                        "Employee added successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                addFrame.dispose();

            } catch (java.sql.SQLException ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        addFrame,
                        "Could not add employee.\n"
                        + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );

            } catch (NoSuchAlgorithmException ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        addFrame,
                        "Could not hash the password.",
                        "Password Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        cancelButton.addActionListener(
                e -> addFrame.dispose()
        );

        buttonsPanel.add(saveButton, "growx, h 42!");
        buttonsPanel.add(cancelButton, "growx, h 42!");

        panel.add(buttonsPanel, "growx, gaptop 5");

        addFrame.setContentPane(panel);
        addFrame.setVisible(true);
    }

    // Hash password using SHA-256
    private String hashPassword(String password)
            throws NoSuchAlgorithmException {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        byte[] hashBytes = digest.digest(
                password.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder hexString =
                new StringBuilder();

        for (byte b : hashBytes) {

            String hex = Integer.toHexString(
                    0xff & b
            );

            if (hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }

    public enum EmployeeRole {
        ADMIN,
        CASHIER,
        CHEF,
        GAME_ATTENDANT
    }



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
