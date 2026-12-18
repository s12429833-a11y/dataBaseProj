/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;

/**
 *
 * @author LENOVO
 */


import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CustomTextField2 extends JTextField {

    private Color backgroundColor;
    private Color borderColor;
    private Color focusColor;

    private String placeholder;
    private ImageIcon icon;

    public CustomTextField2() {

        this(
            new Color(34, 40, 68),
            new Color(128, 85, 232),
            new Color(34, 197, 221)
        );
    }

    public CustomTextField2(
            Color background,
            Color border,
            Color focus) {

        backgroundColor = background;
        borderColor = border;
        focusColor = focus;

        setOpaque(false);

        setBackground(background);

        setUI(new javax.swing.plaf.basic.BasicTextFieldUI());

        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);

        setFont(new Font("SansSerif", Font.PLAIN, 14));

        // Always align text to the left
        setHorizontalAlignment(JTextField.LEFT);

        // Default padding when there is no icon
        updateTextPadding();

        setPreferredSize(new Dimension(400, 55));
    }

    // Update padding depending on icon
    private void updateTextPadding() {

        int leftPadding = (icon != null) ? 45 : 12;

        setBorder(new EmptyBorder(
                10,
                leftPadding,
                10,
                12
        ));

        revalidate();
        repaint();
    }

    // Set Placeholder
    public void setPlaceholder(String text) {

        placeholder = text;
        repaint();
    }

    // Set Icon
    public void setIcon(String path) {

        if (path == null || path.isEmpty()) {

            icon = null;

        } else {

            java.net.URL imgURL = getClass().getResource(path);

            if (imgURL != null) {

                icon = new ImageIcon(imgURL);

            } else {

                icon = null;
                System.out.println("Image not found: " + path);
            }
        }

        // Automatically update text position
        updateTextPadding();
    }

    // Change background
    public void setBackgroundColor(Color color) {

        backgroundColor = color;
        repaint();
    }

    // Change border
    public void setBorderColor(Color color) {

        borderColor = color;
        repaint();
    }

    // Change focus color
    public void setFocusColor(Color color) {

        focusColor = color;
        repaint();
    }

    // Draw background, icon and placeholder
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
                getWidth(), getHeight(),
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

        // Icon
        if (icon != null) {

            g3.drawImage(
                    icon.getImage(),
                    12,
                    (getHeight() - 20) / 2,
                    20,
                    20,
                    this
            );
        }

        // Placeholder
        if (getText().isEmpty()
                && placeholder != null
                && !isFocusOwner()) {

            g3.setColor(new Color(160, 160, 180));
            g3.setFont(getFont());

            FontMetrics fm = g3.getFontMetrics();

            int x = (icon != null) ? 45 : 12;

            int y = (getHeight() - fm.getHeight()) / 2
                    + fm.getAscent();

            g3.drawString(
                    placeholder,
                    x,
                    y
            );
        }

        g3.dispose();
    }

    // Rounded border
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

        g2.setStroke(new BasicStroke(1.5f));

        g2.drawRoundRect(
                1, 1,
                getWidth() - 3,
                getHeight() - 3,
                18, 18
        );

        g2.dispose();
    }
}
