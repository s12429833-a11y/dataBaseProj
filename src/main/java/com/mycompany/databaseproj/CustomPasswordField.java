package com.mycompany.databaseproj;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CustomPasswordField extends JPasswordField {

    private Color backgroundColor;
    private Color borderColor;
    private Color focusColor;

    private String placeholder;

    private ImageIcon icon;
    private ImageIcon eyeIcon;
    private ImageIcon eyeOffIcon;

    private boolean passwordVisible = false;
    private char defaultEchoChar;

    // ================= CONSTRUCTORS =================

    public CustomPasswordField() {

        this(
            new Color(34, 40, 68),
            new Color(128, 85, 232),
            new Color(34, 197, 221)
        );
    }

    public CustomPasswordField(
            Color background,
            Color border,
            Color focus) {

        backgroundColor = background;
        borderColor = border;
        focusColor = focus;

        setOpaque(false);
        setBackground(backgroundColor);

        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);

        setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        setBorder(
            new EmptyBorder(10, 45, 10, 40)
        );

        setPreferredSize(
            new Dimension(400, 55)
        );

        // Load icons
        URLLoadIcons();

        defaultEchoChar = getEchoChar();

        // Eye button click
        addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getX() >= getWidth() - 40) {

                    passwordVisible = !passwordVisible;

                    if (passwordVisible) {
                        setEchoChar((char) 0);
                    } else {
                        setEchoChar(defaultEchoChar);
                    }

                    repaint();
                }
            }
        });
    }

    // ================= LOAD ICONS =================

    private void URLLoadIcons() {

        java.net.URL eyeURL =
            getClass().getResource("/images/eyeIcon.png");

        java.net.URL eyeOffURL =
            getClass().getResource("/images/eye_off.png");

        if (eyeURL != null) {
            eyeIcon = new ImageIcon(eyeURL);
        }

        if (eyeOffURL != null) {
            eyeOffIcon = new ImageIcon(eyeOffURL);
        }
    }

    // ================= PLACEHOLDER =================

    public void setPlaceholder(String text) {

        placeholder = text;
        repaint();
    }

    // ================= SET ICON =================

    public void setIcon(String path) {

        java.net.URL imgURL =
            getClass().getResource(path);

        if (imgURL != null) {

            icon = new ImageIcon(imgURL);

        } else {

            System.out.println(
                "Image not found: " + path
            );
        }

        repaint();
    }

    // ================= COLORS =================

    public void setBackgroundColor(Color color) {

        backgroundColor = color;
        setBackground(color);
        repaint();
    }

    public void setBorderColor(Color color) {

        borderColor = color;
        repaint();
    }

    public void setFocusColor(Color color) {

        focusColor = color;
        repaint();
    }

    // ================= PAINT COMPONENT =================

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Background
        g2.setColor(backgroundColor);

        g2.fillRoundRect(
            0, 0,
            getWidth(),
            getHeight(),
            18, 18
        );

        g2.dispose();

        // Draw text
        super.paintComponent(g);

        Graphics2D g3 = (Graphics2D) g.create();

        g3.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Left icon
        if (icon != null) {

            g3.drawImage(
                icon.getImage(),
                12,
                (getHeight() - 20) / 2,
                20, 20,
                this
            );
        }

        // Placeholder
        if (getPassword().length == 0
                && placeholder != null) {

            g3.setColor(
                new Color(160, 160, 180)
            );

            g3.setFont(getFont());

            g3.drawString(
                placeholder,
                45,
                getHeight() / 2 + 5
            );
        }

        // Eye icon
        ImageIcon currentIcon = passwordVisible
                ? eyeIcon
                : eyeOffIcon;

        if (currentIcon != null) {

            g3.drawImage(
                currentIcon.getImage(),
                getWidth() - 32,
                (getHeight() - 20) / 2,
                20, 20,
                this
            );
        }

        g3.dispose();
    }

    // ================= PAINT BORDER =================

    @Override
    protected void paintBorder(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        if (isFocusOwner()) {

            g2.setColor(focusColor);

        } else {

            g2.setColor(borderColor);
        }

        g2.setStroke(
            new BasicStroke(1.5f)
        );

        g2.drawRoundRect(
            1, 1,
            getWidth() - 3,
            getHeight() - 3,
            18, 18
        );

        g2.dispose();
    }
}