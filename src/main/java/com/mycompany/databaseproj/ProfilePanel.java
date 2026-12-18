
package com.mycompany.databaseproj;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.UUID;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ProfilePanel extends JPanel {

    private Player currentPlayer;
    private employee currentEmployee;

    private final PlayerDAO playerDAO = new PlayerDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private final Color BACKGROUND = new Color(24, 20, 39);
    private final Color CARD = new Color(43, 35, 65);
    private final Color FIELD = new Color(51, 42, 75);

    private final Color PURPLE = new Color(145, 105, 245);
    private final Color CYAN = new Color(105, 225, 255);

    private final Color WHITE = new Color(250, 248, 255);
    private final Color MUTED = new Color(205, 195, 225);

    private JLabel profileImage;
    private JLabel nameLabel;
    private JLabel roleLabel;
    private JLabel idLabel;
    private JLabel statusLabel;

    private CustomTextField nameField;
    private CustomTextField emailField;
    private CustomTextField phoneField;

    private JButton editButton;
    private GameSideButton saveButton;
    private GameSideButton cancelButton;
    private GameSideButton passwordButton;

    private JButton changePictureButton;

    private boolean editing = false;

    // ================= CONSTRUCTORS =================

    public ProfilePanel(Player player) {

        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }

        currentPlayer = player;
        initializePanel();
    }

    public ProfilePanel(employee emp) {

        if (emp == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }

        currentEmployee = emp;
        initializePanel();
    }

    // ================= INITIALIZE =================

    private void initializePanel() {

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BACKGROUND);
        mainContent.setBorder(new EmptyBorder(25, 35, 25, 35));

        mainContent.add(buildTitle());
        mainContent.add(Box.createVerticalStrut(18));

        mainContent.add(buildProfileHeader());
        mainContent.add(Box.createVerticalStrut(18));

        mainContent.add(buildPersonalInformation());
        mainContent.add(Box.createVerticalStrut(18));

        mainContent.add(buildSecuritySection());

        add(mainContent, BorderLayout.CENTER);
    }

    // ================= TITLE =================

    private JPanel buildTitle() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Poppins", Font.BOLD, 28));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel("Manage your personal account");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(225, 216, 245));

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subtitle);

        return panel;
    }

    // ================= CARD =================

    private JPanel createCard() {

        JPanel panel = new JPanel() {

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
                        24, 24
                );

                g2.setColor(new Color(91, 73, 125));
                g2.setStroke(new BasicStroke(1.2f));

                g2.drawRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        24, 24
                );

                g2.dispose();
            }
        };

        panel.setBackground(CARD);
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    // ================= PROFILE HEADER =================

    private JPanel buildProfileHeader() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(22, 10));
        card.setBorder(new EmptyBorder(16, 22, 16, 22));

        // Updated dimensions to fit the image and pencil button.
        card.setPreferredSize(new Dimension(1000, 145));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        // Image wrapper with pencil button overlay.
        JPanel pictureWrapper = new JPanel(null);
        pictureWrapper.setOpaque(false);
        pictureWrapper.setPreferredSize(new Dimension(110, 110));
        pictureWrapper.setMinimumSize(new Dimension(110, 110));
        pictureWrapper.setMaximumSize(new Dimension(110, 110));

        profileImage = createProfileImage();

        profileImage.setBounds(0, 5, 100, 100);

        changePictureButton = createPictureEditButton();
        changePictureButton.setBounds(75, 75, 34, 34);

        changePictureButton.addActionListener(
                e -> showChangePictureDialog()
        );

        pictureWrapper.add(profileImage);
        pictureWrapper.add(changePictureButton);

        card.add(pictureWrapper, BorderLayout.WEST);

        // Profile information.
        JPanel information = new JPanel();
        information.setLayout(new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setBackground(CARD);

        nameLabel = new JLabel();
        nameLabel.setFont(new Font("Poppins", Font.BOLD, 24));
        nameLabel.setForeground(WHITE);

        roleLabel = new JLabel();
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        roleLabel.setForeground(CYAN);

        idLabel = new JLabel();
        idLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        idLabel.setForeground(MUTED);

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        information.add(Box.createVerticalGlue());
        information.add(nameLabel);
        information.add(Box.createVerticalStrut(4));
        information.add(roleLabel);
        information.add(Box.createVerticalStrut(7));
        information.add(idLabel);
        information.add(Box.createVerticalStrut(5));
        information.add(statusLabel);
        information.add(Box.createVerticalGlue());

        card.add(information, BorderLayout.CENTER);

        updateHeader();

        return card;
    }

    // ================= PICTURE EDIT BUTTON =================

    private JButton createPictureEditButton() {

        JButton button = new JButton() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                // Button background.
                Color background = getModel().isRollover()
                        ? new Color(110, 85, 165)
                        : new Color(85, 65, 135);

                g2.setColor(background);
                g2.fillOval(1, 1, getWidth() - 3, getHeight() - 3);

                // Cyan outline.
                g2.setColor(CYAN);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);

                // Pencil icon.
                g2.setColor(WHITE);
                g2.setStroke(new BasicStroke(
                        2.4f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

                g2.drawLine(12, 23, 23, 12);
                g2.drawLine(10, 25, 13, 24);
                g2.drawLine(22, 11, 25, 14);

                g2.dispose();
            }
        };

        button.setPreferredSize(new Dimension(34, 34));
        button.setMinimumSize(new Dimension(34, 34));
        button.setMaximumSize(new Dimension(34, 34));

        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText("Change profile picture");

        return button;
    }

    // ================= PROFILE IMAGE =================

    private JLabel createProfileImage() {

        JLabel imageLabel = new JLabel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(PURPLE);
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.setClip(
                        new Ellipse2D.Float(
                                0, 0,
                                getWidth(), getHeight()
                        )
                );

                super.paintComponent(g2);
                g2.dispose();
            }
        };

        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);

        imageLabel.setPreferredSize(new Dimension(100, 100));
        imageLabel.setMinimumSize(new Dimension(100, 100));
        imageLabel.setMaximumSize(new Dimension(100, 100));

        imageLabel.setOpaque(false);

        refreshProfileImage(imageLabel);

        return imageLabel;
    }

    private void refreshProfileImage(JLabel imageLabel) {

        String path = currentPlayer != null
                ? currentPlayer.getImagePath()
                : currentEmployee.getImagePath();

        ImageIcon icon = loadImage(path, 100, 100);

        if (icon != null) {

            imageLabel.setIcon(icon);
            imageLabel.setText("");

        } else {

            imageLabel.setIcon(null);

            String name = currentEmployee != null
                    ? currentEmployee.getEmployeeName()
                    : currentPlayer.getNickname();

            String initial = (
                    name != null && !name.trim().isEmpty()
            )
                    ? name.trim().substring(0, 1).toUpperCase()
                    : "?";

            imageLabel.setText(initial);
            imageLabel.setFont(new Font("Poppins", Font.BOLD, 45));
            imageLabel.setForeground(WHITE);
        }

        imageLabel.repaint();
    }

    private ImageIcon loadImage(String path, int width, int height) {

        if (path == null || path.trim().isEmpty()) {
            return null;
        }

        try {

            File file = new File(path);

            if (!file.isAbsolute()) {
                file = new File(System.getProperty("user.dir"), path);
            }

            if (file.exists() && file.isFile()) {

                ImageIcon icon = new ImageIcon(file.getAbsolutePath());

                Image image = icon.getImage().getScaledInstance(
                        width,
                        height,
                        Image.SCALE_SMOOTH
                );

                return new ImageIcon(image);
            }

            // Fallback: project resources.
            String resourcePath = path.startsWith("/")
                    ? path
                    : "/" + path;

            java.net.URL url = getClass().getResource(resourcePath);

            if (url != null) {

                ImageIcon icon = new ImageIcon(url);

                Image image = icon.getImage().getScaledInstance(
                        width,
                        height,
                        Image.SCALE_SMOOTH
                );

                return new ImageIcon(image);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }

    // ================= CHANGE PROFILE PICTURE =================

    private void showChangePictureDialog() {

        JLabel preview = new JLabel();

        preview.setPreferredSize(new Dimension(145, 145));
        preview.setHorizontalAlignment(SwingConstants.CENTER);
        preview.setVerticalAlignment(SwingConstants.CENTER);
        preview.setOpaque(true);
        preview.setBackground(FIELD);

        preview.setBorder(
                BorderFactory.createLineBorder(
                        new Color(125, 100, 175),
                        2
                )
        );

        String currentPath = currentPlayer != null
                ? currentPlayer.getImagePath()
                : currentEmployee.getImagePath();

        ImageIcon currentIcon = loadImage(currentPath, 135, 135);

        if (currentIcon != null) {
            preview.setIcon(currentIcon);
        } else {
            preview.setText("No Image");
            preview.setForeground(MUTED);
            preview.setFont(new Font("Poppins", Font.PLAIN, 15));
        }

        JLabel fileNameLabel = new JLabel("Choose a new profile picture");
        fileNameLabel.setForeground(MUTED);
        fileNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(CARD);
        content.setBorder(
                BorderFactory.createEmptyBorder(22, 25, 22, 25)
        );

        JLabel title = new JLabel("Update Profile Picture");
        title.setFont(new Font("Poppins", Font.BOLD, 21));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "Select an image from your computer"
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(MUTED);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        preview.setAlignmentX(Component.CENTER_ALIGNMENT);
        fileNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        GameSideButton chooseButton = createButton(
                "Choose Image",
                new Color(85, 65, 135)
        );

        chooseButton.setPreferredSize(new Dimension(155, 40));
        chooseButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        GameSideButton saveButton = createButton(
                "Save Picture",
                new Color(35, 115, 90)
        );

        saveButton.setPreferredSize(new Dimension(140, 40));

        GameSideButton cancelButton = createButton(
                "Cancel",
                new Color(85, 55, 75)
        );

        cancelButton.setPreferredSize(new Dimension(110, 40));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 0)
        );

        buttons.setBackground(CARD);
        buttons.add(cancelButton);
        buttons.add(saveButton);

        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(description);
        content.add(Box.createVerticalStrut(20));
        content.add(preview);
        content.add(Box.createVerticalStrut(10));
        content.add(fileNameLabel);
        content.add(Box.createVerticalStrut(15));
        content.add(chooseButton);
        content.add(Box.createVerticalStrut(20));
        content.add(buttons);

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Change Profile Picture",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setContentPane(content);
        dialog.setSize(440, 430);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        final File[] selectedFile = {null};

        chooseButton.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Choose Profile Picture");

            chooser.setFileFilter(
                    new FileNameExtensionFilter(
                            "Image Files (JPG, PNG, JPEG, GIF)",
                            "jpg", "jpeg", "png", "gif"
                    )
            );

            int result = chooser.showOpenDialog(dialog);

            if (result == JFileChooser.APPROVE_OPTION) {

                File file = chooser.getSelectedFile();

                if (file != null && file.isFile()) {

                    selectedFile[0] = file;

                    ImageIcon icon = loadImage(
                            file.getAbsolutePath(),
                            135,
                            135
                    );

                    if (icon != null) {

                        preview.setIcon(icon);
                        preview.setText("");
                        fileNameLabel.setText(file.getName());

                    } else {

                        selectedFile[0] = null;

                        JOptionPane.showMessageDialog(
                                dialog,
                                "Could not load this image.",
                                "Invalid Image",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        saveButton.addActionListener(e -> {

            if (selectedFile[0] == null) {

                JOptionPane.showMessageDialog(
                        dialog,
                        "Please choose an image first.",
                        "No Image Selected",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            try {

                String savedPath = saveImageToProject(selectedFile[0]);

                boolean updated;

                if (currentPlayer != null) {

                    updated = playerDAO.updateProfilePicture(
                            currentPlayer.getId(),
                            savedPath
                    );

                    if (updated) {
                        currentPlayer.setImagePath(savedPath);
                    }

                } else {

                    updated = employeeDAO.updateProfilePicture(
                            currentEmployee.getEmployeeID(),
                            savedPath
                    );

                    if (updated) {
                        currentEmployee.setImagePath(savedPath);
                    }
                }

                if (!updated) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "The picture could not be saved in the database.",
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                refreshProfileImage(profileImage);

                JOptionPane.showMessageDialog(
                        dialog,
                        "Profile picture updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dialog.dispose();

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        dialog,
                        "Error updating profile picture:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        dialog.setVisible(true);
    }

    // ================= SAVE IMAGE TO PROJECT =================

    private String saveImageToProject(File source) throws IOException {

        String originalName = source.getName();
        String extension = "";

        int dot = originalName.lastIndexOf('.');

        if (dot >= 0) {
            extension = originalName.substring(dot).toLowerCase();
        }

        if (!extension.equals(".jpg")
                && !extension.equals(".jpeg")
                && !extension.equals(".png")
                && !extension.equals(".gif")) {

            throw new IOException("Unsupported image format.");
        }

        Path folder = Paths.get(
                System.getProperty("user.dir"),
                "profile_images"
        );

        Files.createDirectories(folder);

        int accountId = currentPlayer != null
                ? currentPlayer.getId()
                : currentEmployee.getEmployeeID();

        String accountType = currentPlayer != null
                ? "player"
                : "employee";

        String fileName = accountType
                + "_" + accountId
                + "_" + UUID.randomUUID()
                + extension;

        Path destination = folder.resolve(fileName);

        Files.copy(
                source.toPath(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
        );

        return "profile_images/" + fileName;
    }

    // ================= UPDATE HEADER =================

    private void updateHeader() {

        if (currentPlayer != null) {

            nameLabel.setText(currentPlayer.getNickname());
            roleLabel.setText("Gaming Member");

            idLabel.setText(
                    "Player ID: " + currentPlayer.getId()
            );

            boolean active = currentPlayer.isActive();

            statusLabel.setText(
                    active ? "Active Account" : "Inactive Account"
            );

            statusLabel.setForeground(
                    active
                            ? new Color(90, 230, 155)
                            : new Color(255, 120, 130)
            );

        } else {

            nameLabel.setText(currentEmployee.getEmployeeName());

            roleLabel.setText(
                    currentEmployee.getRole() == null
                            ? "Employee"
                            : currentEmployee.getRole()
                                    .toString()
                                    .replace("_", " ")
            );

            idLabel.setText(
                    "Employee ID: " + currentEmployee.getEmployeeID()
            );

            boolean active = currentEmployee.isActive();

            statusLabel.setText(
                    active ? "Active Account" : "Inactive Account"
            );

            statusLabel.setForeground(
                    active
                            ? new Color(90, 230, 155)
                            : new Color(255, 120, 130)
            );
        }
    }

    // ================= PERSONAL INFORMATION =================

    private JPanel buildPersonalInformation() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 12));
        card.setBorder(new EmptyBorder(18, 22, 14, 22));

        card.setPreferredSize(new Dimension(1000, 285));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));

        JLabel title = sectionTitle("Personal Information");

        JPanel fields = new JPanel(new GridLayout(3, 1, 0, 7));
        fields.setBackground(CARD);

        nameField = createField();
        emailField = createField();
        phoneField = createField();

        nameField.setIcon("/images2/employee_name.png");
        emailField.setIcon("/images2/employee_email.png");
        phoneField.setIcon("/images2/employee_phone.png");

        nameField.setText(
                currentPlayer != null
                        ? currentPlayer.getNickname()
                        : currentEmployee.getEmployeeName()
        );

        emailField.setText(
                currentPlayer != null
                        ? safeText(currentPlayer.getEmail())
                        : safeText(currentEmployee.getEmail())
        );

        phoneField.setText(
                currentPlayer != null
                        ? safeText(currentPlayer.getPhoneNum())
                        : safeText(currentEmployee.getPhoneNumber())
        );

        fields.add(createInformationRow("Full Name", nameField));
        fields.add(createInformationRow("Email Address", emailField));
        fields.add(createInformationRow("Phone Number", phoneField));

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        buttons.setBackground(CARD);

        editButton = createEditButton();

        saveButton = createButton("Save", new Color(35, 115, 90));
        cancelButton = createButton("Cancel", new Color(85, 55, 75));

        saveButton.setVisible(false);
        cancelButton.setVisible(false);

        editButton.addActionListener(e -> enableEditing());
        saveButton.addActionListener(e -> saveChanges());
        cancelButton.addActionListener(e -> cancelEditing());

        buttons.add(editButton);
        buttons.add(saveButton);
        buttons.add(cancelButton);

        card.add(title, BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        return card;
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private JLabel sectionTitle(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(WHITE);
        label.setFont(new Font("Poppins", Font.BOLD, 19));

        return label;
    }

    // ================= TEXT FIELDS =================

    private CustomTextField createField() {

        CustomTextField field = new CustomTextField(
                FIELD, FIELD, PURPLE
        );

        field.setFont(new Font("Poppins", Font.PLAIN, 15));
        field.setForeground(WHITE);
        field.setCaretColor(WHITE);
        field.setFocusable(false);

        return field;
    }

    private JPanel createInformationRow(
            String labelText,
            CustomTextField field) {

        JPanel row = new JPanel(new BorderLayout(15, 5));
        row.setBackground(CARD);

        JLabel label = new JLabel(labelText);
        label.setForeground(MUTED);
        label.setFont(new Font("Poppins", Font.BOLD, 14));
        label.setPreferredSize(new Dimension(185, 38));

        field.setPreferredSize(new Dimension(300, 40));
        field.setEditable(false);

        field.setBackgroundColor(FIELD);
        field.setBorderColor(FIELD);
        field.setFocusColor(PURPLE);

        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);

        return row;
    }

    // ================= EDIT BUTTON =================

    private JButton createEditButton() {

        JButton button = new JButton() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color color = getModel().isRollover()
                        ? WHITE
                        : CYAN;

                g2.setColor(color);
                g2.setFont(new Font("Poppins", Font.BOLD, 15));
                g2.drawString("Edit", 2, 24);

                g2.setStroke(new BasicStroke(
                        2.2f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

                int x = 43;
                int y = 11;

                g2.drawLine(x, y + 13, x + 13, y);
                g2.drawLine(x - 2, y + 16, x + 1, y + 10);
                g2.drawLine(x + 13, y, x + 16, y + 3);
                g2.drawLine(x - 2, y + 16, x + 4, y + 14);

                g2.dispose();
            }
        };

        button.setPreferredSize(new Dimension(75, 35));

        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText("Edit personal information");

        return button;
    }

    // ================= GENERAL BUTTON =================

    private GameSideButton createButton(String text, Color color) {

        GameSideButton button = new GameSideButton(text, "");

        button.setButtonColors(
                color,
                new Color(
                        Math.min(color.getRed() + 20, 255),
                        Math.min(color.getGreen() + 20, 255),
                        Math.min(color.getBlue() + 20, 255)
                )
        );

        button.setBorderColors(CYAN, CYAN);
        button.setPreferredSize(new Dimension(145, 40));

        return button;
    }

    // ================= EDITING =================

    private void enableEditing() {

        editing = true;

        setFieldEditing(nameField, true);
        setFieldEditing(emailField, true);
        setFieldEditing(phoneField, true);

        editButton.setVisible(false);
        saveButton.setVisible(true);
        cancelButton.setVisible(true);
    }

    private void setFieldEditing(
            CustomTextField field,
            boolean enabled) {

        field.setEditable(enabled);
        field.setFocusable(enabled);

        field.setBackgroundColor(
                enabled
                        ? new Color(55, 44, 82)
                        : FIELD
        );

        field.setBorderColor(enabled ? PURPLE : FIELD);
        field.setCaretColor(WHITE);
        field.repaint();
    }

    // ================= SAVE PROFILE INFORMATION =================

    private void saveChanges() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            boolean updated;

            if (currentPlayer != null) {

                updated = playerDAO.updateProfileInfo(
                        currentPlayer.getId(),
                        name,
                        email,
                        phone
                );

                if (updated) {
                    currentPlayer.setNickname(name);
                    currentPlayer.setEmail(email);
                    currentPlayer.setPhoneNum(phone);
                }

            } else {

                updated = employeeDAO.updateProfileInfo(
                        currentEmployee.getEmployeeID(),
                        name,
                        email,
                        phone
                );

                if (updated) {
                    currentEmployee.setEmployeeName(name);
                    currentEmployee.setEmail(email);
                    currentEmployee.setPhoneNumber(phone);
                }
            }

            if (!updated) {

                JOptionPane.showMessageDialog(
                        this,
                        "No profile information was updated.",
                        "Update Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            updateHeader();
            finishEditing();

            JOptionPane.showMessageDialog(
                    this,
                    "Profile updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not update profile:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= CANCEL EDITING =================

    private void cancelEditing() {

        nameField.setText(
                currentPlayer != null
                        ? currentPlayer.getNickname()
                        : currentEmployee.getEmployeeName()
        );

        emailField.setText(
                currentPlayer != null
                        ? safeText(currentPlayer.getEmail())
                        : safeText(currentEmployee.getEmail())
        );

        phoneField.setText(
                currentPlayer != null
                        ? safeText(currentPlayer.getPhoneNum())
                        : safeText(currentEmployee.getPhoneNumber())
        );

        finishEditing();
    }

    private void finishEditing() {

        editing = false;

        setFieldEditing(nameField, false);
        setFieldEditing(emailField, false);
        setFieldEditing(phoneField, false);

        editButton.setVisible(true);
        saveButton.setVisible(false);
        cancelButton.setVisible(false);
    }

    // ================= ACCOUNT SECURITY =================

    private JPanel buildSecuritySection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(15, 10));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        card.setPreferredSize(new Dimension(1000, 115));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel title = sectionTitle("Account Security");

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(WHITE);
        passwordLabel.setFont(new Font("SansSerif", Font.BOLD, 15));

        passwordButton = createButton(
                "Change Password",
                new Color(85, 65, 135)
        );

        passwordButton.setPreferredSize(new Dimension(175, 42));

        passwordButton.setButtonColors(
                new Color(85, 65, 135),
                new Color(110, 85, 165)
        );

        passwordButton.setBorderColors(
                new Color(125, 100, 175),
                CYAN
        );

        passwordButton.addActionListener(
                e -> showChangePasswordDialog()
        );

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CARD);

        content.add(passwordLabel, BorderLayout.WEST);
        content.add(passwordButton, BorderLayout.EAST);

        card.add(title, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    // ================= CHANGE PASSWORD =================

    private void showChangePasswordDialog() {

        CustomPasswordField currentPasswordField =
                new CustomPasswordField();

        currentPasswordField.setPlaceholder("Current Password");
        currentPasswordField.setIcon("/images/passwordIcon.png");

        CustomPasswordField newPasswordField =
                new CustomPasswordField();

        newPasswordField.setPlaceholder("New Password");
        newPasswordField.setIcon("/images/passwordIcon.png");

        CustomPasswordField confirmPasswordField =
                new CustomPasswordField();

        confirmPasswordField.setPlaceholder("Confirm New Password");
        confirmPasswordField.setIcon("/images/passwordIcon.png");

        Dimension fieldSize = new Dimension(400, 55);

        for (CustomPasswordField field : new CustomPasswordField[]{
            currentPasswordField,
            newPasswordField,
            confirmPasswordField
        }) {

            field.setPreferredSize(fieldSize);
            field.setMinimumSize(fieldSize);
            field.setMaximumSize(fieldSize);
            field.setOpaque(false);
        }

        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setBackground(CARD);

        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(CARD);

        JLabel title = new JLabel("Change Password");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(WHITE);

        JLabel description = new JLabel(
                "Update your account password"
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 15));
        description.setForeground(new Color(225, 216, 245));

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(description);

        JPanel fieldsPanel = new JPanel(
                new GridLayout(3, 1, 0, 15)
        );

        fieldsPanel.setBackground(CARD);

        fieldsPanel.add(currentPasswordField);
        fieldsPanel.add(newPasswordField);
        fieldsPanel.add(confirmPasswordField);

        GameSideButton updateButton =
                new GameSideButton("Update Password", "");

        GameSideButton cancelButton2 =
                new GameSideButton("Cancel", "");

        updateButton.setButtonColors(
                new Color(85, 65, 135),
                new Color(110, 85, 165)
        );

        updateButton.setBorderColors(
                new Color(125, 100, 175),
                CYAN
        );

        cancelButton2.setButtonColors(
                new Color(48, 40, 66),
                new Color(70, 58, 92)
        );

        cancelButton2.setBorderColors(
                new Color(91, 73, 125),
                new Color(125, 100, 175)
        );

        updateButton.setPreferredSize(new Dimension(180, 45));
        cancelButton2.setPreferredSize(new Dimension(115, 45));

        JPanel buttonsPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        buttonsPanel.setBackground(CARD);
        buttonsPanel.add(cancelButton2);
        buttonsPanel.add(updateButton);

        panel.add(header, BorderLayout.NORTH);
        panel.add(fieldsPanel, BorderLayout.CENTER);
        panel.add(buttonsPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Change Password",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setContentPane(panel);
        dialog.setSize(470, 370);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        cancelButton2.addActionListener(e -> dialog.dispose());

        updateButton.addActionListener(e -> {

            char[] current = currentPasswordField.getPassword();
            char[] newPass = newPasswordField.getPassword();
            char[] confirm = confirmPasswordField.getPassword();

            try {

                if (current.length == 0
                        || newPass.length == 0
                        || confirm.length == 0) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "Please fill in all fields."
                    );

                    return;
                }

                if (!Arrays.equals(newPass, confirm)) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "New passwords do not match!"
                    );

                    return;
                }

                if (newPass.length < 8) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "Password must be at least 8 characters."
                    );

                    return;
                }

                String currentHash = PasswordUtil.hashPassword(
                        new String(current)
                );

                String storedHash = currentPlayer != null
                        ? currentPlayer.getPasswordHash()
                        : currentEmployee.getPasswordHash();

                if (storedHash == null
                        || !MessageDigest.isEqual(
                                currentHash.getBytes(
                                        java.nio.charset.StandardCharsets.UTF_8
                                ),
                                storedHash.getBytes(
                                        java.nio.charset.StandardCharsets.UTF_8
                                )
                        )) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "Current password is incorrect.",
                            "Incorrect Password",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                String newHash = PasswordUtil.hashPassword(
                        new String(newPass)
                );

                boolean updated;

                if (currentPlayer != null) {

                    updated = playerDAO.updatePasswordHash(
                            currentPlayer.getId(),
                            newHash
                    );

                    if (updated) {
                        currentPlayer.setPasswordHash(newHash);
                    }

                } else {

                    updated = employeeDAO.updatePasswordHash(
                            currentEmployee.getEmployeeID(),
                            newHash
                    );

                    if (updated) {
                        currentEmployee.setPasswordHash(newHash);
                    }
                }

                if (!updated) {

                    JOptionPane.showMessageDialog(
                            dialog,
                            "Password could not be updated.",
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                JOptionPane.showMessageDialog(
                        dialog,
                        "Password changed successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dialog.dispose();

            } catch (Exception ex) {

                ex.printStackTrace();

                JOptionPane.showMessageDialog(
                        dialog,
                        "Could not change password:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

            } finally {

                Arrays.fill(current, '\0');
                Arrays.fill(newPass, '\0');
                Arrays.fill(confirm, '\0');
            }
        });

        dialog.setVisible(true);
    }
}
