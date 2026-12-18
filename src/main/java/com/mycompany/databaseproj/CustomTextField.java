/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;


import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CustomTextField extends JTextField {

    private Color backgroundColor;
    private Color borderColor;
    private Color focusColor;

    private String placeholder;
    private ImageIcon icon;

    // Default Constructor
    public CustomTextField() {
        this(
            new Color(34, 40, 68),
            new Color(128, 85, 232),
            new Color(34, 197, 221)
        );
    }

    // Constructor with custom colors
    public CustomTextField(Color background, Color border, Color focus) {

        backgroundColor = background;
        borderColor = border;
        focusColor = focus;

        setOpaque(false);
        
        setBackground(background);
        setUI(new javax.swing.plaf.basic.BasicTextFieldUI());
        
        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);
        setFont(new Font("SansSerif", Font.PLAIN, 14));

        setBorder(new EmptyBorder(10, 45, 10, 12));
        setPreferredSize(new Dimension(400, 55));
    }

    // Set Placeholder
    public void setPlaceholder(String text) {
        placeholder = text;
        repaint();
    }

    // Set Icon
    public void setIcon(String path) {
    java.net.URL imgURL = getClass().getResource(path);

    if (imgURL != null) {
        icon = new ImageIcon(imgURL);
    } else {
        System.out.println("Image not found: " + path);
    }

    repaint();
}

    // Change background color
    public void setBackgroundColor(Color color) {
        backgroundColor = color;
        repaint();
    }

    // Change border color
    public void setBorderColor(Color color) {
        borderColor = color;
        repaint();
    }

    // Change focus color
    public void setFocusColor(Color color) {
        focusColor = color;
        repaint();
    }

    // Draw background and icon
    @Override
protected void paintComponent(Graphics g) {

    Graphics2D g2 = (Graphics2D) g.create();

    g2.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING,
        RenderingHints.VALUE_ANTIALIAS_ON
    );

    // Draw Background first
    g2.setColor(backgroundColor);

    g2.fillRoundRect(
        0, 0,
        getWidth(), getHeight(),
        18, 18
    );

    g2.dispose();

    // Draw text field content
    super.paintComponent(g);

    Graphics2D g3 = (Graphics2D) g.create();

    g3.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING,
        RenderingHints.VALUE_ANTIALIAS_ON
    );

    // Draw Icon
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

    // Draw Placeholder
    if (getText().isEmpty() && placeholder != null) {

        g3.setColor(new Color(160, 160, 180));
        g3.setFont(getFont());

        g3.drawString(
            placeholder,
            45,
            getHeight() / 2 + 5
        );
    }

    g3.dispose();
}
    // Draw rounded border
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