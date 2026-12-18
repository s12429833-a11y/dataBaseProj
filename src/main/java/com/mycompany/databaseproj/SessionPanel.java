
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.miginfocom.swing.MigLayout;

public class SessionPanel extends javax.swing.JPanel {

    private final Color background = new Color(15, 18, 43);
    private final Color cardColor = new Color(39, 44, 76);
    private final Color purple = new Color(105, 66, 151);
    private final Color lightPurple = new Color(215, 195, 245);
    private final Color muted = new Color(170, 170, 195);

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Computer computer;
    private final SessionManager sessionManager;
    private final WalletManager walletManager;
    private final Runnable onSessionStarted;

    private CustomTextField playerIdField;
    private CustomTextField employeeIdField;
    private CustomTextField balanceField;
    private GameSideButton addBalanceButton;

    public SessionPanel(
            Computer computer,
            SessionManager sessionManager,
            WalletManager walletManager,
            Runnable onSessionStarted
    ) {
        this.computer = computer;
        this.sessionManager = sessionManager;
        this.walletManager = walletManager;
        this.onSessionStarted = onSessionStarted;

        buildStartSessionPanel();
    }

    public SessionPanel(Session session) {
        this.computer = null;
        this.sessionManager = null;
        this.walletManager = null;
        this.onSessionStarted = null;

        buildDetailsPanel(session);
    }

    private void buildStartSessionPanel() {

        setLayout(new MigLayout(
                "insets 22, fillx, wrap 2, gap 12",
                "[grow, fill][grow, fill]",
                "[]"
        ));

        setBackground(background);

        addTitle("Start Gaming Session");

        employeeIdField = createField(true);
        playerIdField = createField(true);

        CustomTextField computerIdField = createField(false);
        computerIdField.setText(
                String.valueOf(computer.getComputerId())
        );

        CustomTextField rateField = createField(false);
        rateField.setText(
                "NIS " + computer.getHourlyRate()
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString()
        );

        CustomTextField startTimeField = createField(false);
        startTimeField.setText(
                LocalDateTime.now().format(dateFormat)
        );

        balanceField = createField(false);
        balanceField.setText("Enter player number");

        addLabeledField("Employee Number", employeeIdField);
        addLabeledField("Player Number", playerIdField);
        addLabeledField("Computer Number", computerIdField);
        addLabeledField("Hourly Rate", rateField);
        addLabeledField("Start Time", startTimeField);

        JPanel balanceRow = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow, fill][]",
                "[]"
        ));

        balanceRow.setOpaque(false);

        addBalanceButton = createActionButton("+");
        addBalanceButton.setToolTipText("Add balance");
        addBalanceButton.setPreferredSize(
                new Dimension(44, 44)
        );
        addBalanceButton.setVisible(false);
        addBalanceButton.addActionListener(
                e -> addPlayerBalance()
        );

        balanceRow.add(balanceField, "growx");
        balanceRow.add(addBalanceButton);

        addLabeledField("Player Balance", balanceRow);

        playerIdField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePlayerBalance();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePlayerBalance();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePlayerBalance();
            }
        });

        GameSideButton startButton = createActionButton("Start");
        GameSideButton cancelButton = createCancelButton();

        startButton.addActionListener(e -> startSession());
        cancelButton.addActionListener(e -> closeWindow());

        add(startButton, "span 2, split 2, center, w 130!, h 42!");
        add(cancelButton, "w 130!, h 42!");
    }

    private void buildDetailsPanel(Session session) {

        setLayout(new MigLayout(
                "insets 22, fillx, wrap 2, gap 12",
                "[grow, fill][grow, fill]",
                "[]"
        ));

        setBackground(background);

        addTitle("Session Details");

        addReadOnlyField(
                "Session Number",
                String.valueOf(session.getSessionId())
        );

        addReadOnlyField(
                "Player Number",
                String.valueOf(session.getPlayerId())
        );

        addReadOnlyField(
                "Employee Number",
                String.valueOf(session.getEmployeeId())
        );

        addReadOnlyField(
                "Computer Number",
                String.valueOf(session.getComputerId())
        );

        addReadOnlyField(
                "Start Time",
                formatTime(session.getStartTime())
        );

        addReadOnlyField(
                "Last Charged",
                formatTime(session.getLastChargedAt())
        );

        GameSideButton cancelButton = createCancelButton();
        cancelButton.addActionListener(e -> closeWindow());

        add(cancelButton, "span 2, center, w 130!, h 42!");
    }

    private void addTitle(String text) {

        JLabel title = new JLabel(text);
        title.setFont(new Font("Poppins", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        add(title, "span 2, left, wrap");
    }

    private void addReadOnlyField(String label, String value) {

        CustomTextField field = createField(false);
        field.setText(value);

        addLabeledField(label, field);
    }

    private void addLabeledField(
            String text,
            java.awt.Component component
    ) {

        JPanel fieldPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gap 5",
                "[grow, fill]",
                "[][]"
        ));

        fieldPanel.setOpaque(false);

        JLabel label = new JLabel(text);
        label.setFont(new Font("Poppins", Font.BOLD, 12));
        label.setForeground(lightPurple);

        fieldPanel.add(label, "left");
        fieldPanel.add(component, "growx, h 44!");

        add(fieldPanel, "growx");
    }

    private CustomTextField createField(boolean editable) {

        CustomTextField field = new CustomTextField();

        field.setBackgroundColor(cardColor);
        field.setBorderColor(purple);
        field.setFocusColor(new Color(155, 115, 205));
        field.setForeground(Color.WHITE);
        field.setFont(new Font("Poppins", Font.PLAIN, 13));

        field.setEditable(editable);
        field.setFocusable(editable);
        field.setPreferredSize(new Dimension(220, 44));

        if (!editable) {
            field.setCaretColor(cardColor);
        }

        return field;
    }

    private GameSideButton createActionButton(String text) {

        GameSideButton button = new GameSideButton(text, " ");

        button.setButtonColors(
                new Color(65, 39, 98),
                new Color(85, 52, 120)
        );

        button.setBorderColors(
                new Color(105, 75, 140),
                new Color(190, 155, 230)
        );

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Poppins", Font.BOLD, 14));
        button.setHorizontalAlignment(SwingConstants.CENTER);

        return button;
    }

    private GameSideButton createCancelButton() {

        GameSideButton button = new GameSideButton("Cancel", " ");

        button.setButtonColors(cardColor, cardColor);
        button.setBorderColors(
                purple,
                new Color(190, 155, 230)
        );

        button.setForeground(lightPurple);
        button.setFont(new Font("Poppins", Font.BOLD, 13));
        button.setHorizontalAlignment(SwingConstants.CENTER);

        return button;
    }

    private void updatePlayerBalance() {

        String text = playerIdField.getText().trim();

        if (text.isEmpty()) {
            balanceField.setText("");
            addBalanceButton.setVisible(false);
            return;
        }

        try {

            int playerId = Integer.parseInt(text);

            Player player = walletManager.findPlayer(playerId);

            if (player == null) {
                balanceField.setText("Player not found");
                addBalanceButton.setVisible(false);
                return;
            }

            BigDecimal balance = BigDecimal.valueOf(
                    player.getBalance()
            ).setScale(2, RoundingMode.HALF_UP);

            balanceField.setText(
                    "NIS " + balance.toPlainString()
            );

            addBalanceButton.setVisible(
                    balance.compareTo(computer.getHourlyRate()) < 0
            );

            revalidate();
            repaint();

        } catch (NumberFormatException ex) {

            balanceField.setText("");
            addBalanceButton.setVisible(false);
        }
    }

    private void addPlayerBalance() {

        try {

            int playerId = Integer.parseInt(
                    playerIdField.getText().trim()
            );

            Player player = walletManager.findPlayer(playerId);

            if (player == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Player not found."
                );
                return;
            }

            showAddBalanceDialog(player);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid player number."
            );
        }
    }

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

        Color dialogBackground = new Color(40, 32, 53);
        Color fieldBackground = new Color(54, 44, 68);
        Color fieldBorder = new Color(91, 68, 117);
        Color fieldFocus = new Color(174, 135, 218);

        JPanel content = new JPanel(new MigLayout(
                "fillx, insets 24, wrap 1, gapy 8",
                "[grow, fill]",
                "[]10[]5[]10[]5[]10[]"
        ));

        content.setBackground(dialogBackground);

        JLabel title = new JLabel("Add Balance");
        title.setFont(new Font("Poppins", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel playerLabel = new JLabel("Player");
        playerLabel.setForeground(muted);

        CustomTextField playerField = new CustomTextField(
                fieldBackground,
                fieldBorder,
                fieldFocus
        );

        playerField.setText(
                player.getNickname() + " (#P" + player.getId() + ")"
        );

        playerField.setEditable(false);
        playerField.setFocusable(false);
        playerField.setPreferredSize(new Dimension(400, 46));

        JLabel balanceLabel = new JLabel("Current Balance");
        balanceLabel.setForeground(muted);

        JLabel balanceValue = new JLabel(String.format(
                java.util.Locale.US,
                "NIS %.2f",
                player.getBalance()
        ));

        balanceValue.setFont(
                new Font("Poppins", Font.BOLD, 23)
        );

        balanceValue.setForeground(lightPurple);

        JLabel amountLabel = new JLabel("Amount");
        amountLabel.setForeground(muted);

        CustomTextField amountField = new CustomTextField(
                fieldBackground,
                fieldBorder,
                fieldFocus
        );

        amountField.setPlaceholder("Enter amount...");
        amountField.setPreferredSize(new Dimension(400, 50));

        GameSideButton confirmButton =
                new GameSideButton("Confirm Top-up", "");

        confirmButton.setButtonColors(
                new Color(76, 48, 112),
                new Color(105, 70, 148)
        );

        confirmButton.setBorderColors(
                fieldBorder,
                fieldFocus
        );

        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFont(
                new Font("Poppins", Font.BOLD, 15)
        );

        confirmButton.setPreferredSize(
                new Dimension(400, 48)
        );

        confirmButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        confirmButton.addActionListener(e -> {

            try {

                String text = amountField.getText().trim();

                if (text.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            dialog,
                            "Please enter an amount."
                    );
                    return;
                }

                double amount = Double.parseDouble(text);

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
                        "Balance added for gaming session"
                );

                if (success) {

                    // تحديث الرصيد في SessionPanel
                    updatePlayerBalance();

                    // البحث عن mainFrame من خلال النافذة الأم
                    java.awt.Window window =
                            SwingUtilities.getWindowAncestor(this);

                    while (window != null && !(window instanceof mainFrame)) {
                        window = window.getOwner();
                    }

                    // تحديث صفحات اللاعبين والمحفظة
                    if (window instanceof mainFrame) {
                        ((mainFrame) window).refreshBalanceRelatedPanels();
                    }

                    // إغلاق نافذة إضافة الرصيد
                    dialog.dispose();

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

        content.add(title, "right");
        content.add(playerLabel, "right");
        content.add(playerField, "growx, h 46!");
        content.add(balanceLabel, "right");
        content.add(balanceValue, "right");
        content.add(amountLabel, "right");
        content.add(amountField, "growx, h 50!");
        content.add(confirmButton, "growx, h 48!, gaptop 8");

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void startSession() {

        try {

            int playerId = Integer.parseInt(
                    playerIdField.getText().trim()
            );

            int employeeId = Integer.parseInt(
                    employeeIdField.getText().trim()
            );

            Session session = sessionManager.startSession(
                    playerId,
                    computer.getComputerId(),
                    employeeId,
                    computer.getHourlyRate()
            );

            if (session == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not start the session. Check the player, employee and balance."
                );

                return;
            }

            computer.setStatus(ComputerStatus.IN_USE);

            if (onSessionStarted != null) {
                onSessionStarted.run();
            }

            closeWindow();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid player and employee numbers."
            );
        }
    }

    private String formatTime(LocalDateTime time) {

        return time == null
                ? "—"
                : time.format(dateFormat);
    }

    private void closeWindow() {

        java.awt.Window window =
                SwingUtilities.getWindowAncestor(this);

        if (window != null) {
            window.dispose();
        }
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
