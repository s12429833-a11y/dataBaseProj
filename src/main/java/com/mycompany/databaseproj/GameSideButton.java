
package com.mycompany.databaseproj;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;

public class GameSideButton extends JToggleButton {

    private Color normalColor = new Color(48, 35, 79);
    private Color hoverColor = new Color(76, 55, 120);
    private Color selectedColor = new Color(76, 55, 120);

    private Color normalBorder = new Color(114, 229, 255);
    private Color selectedBorder = new Color(114, 229, 255);

    public GameSideButton(String text, String iconPath) {

        setText(text);

        // Load icon
        java.net.URL imageURL = getClass().getResource(iconPath);

        if (imageURL == null) {
            System.out.println("ICON NOT FOUND: " + iconPath);
        } else {
            ImageIcon originalIcon = new ImageIcon(imageURL);

            Image scaledImage = originalIcon.getImage().getScaledInstance(
                    22, 22,
                    Image.SCALE_SMOOTH
            );

            setIcon(new ImageIcon(scaledImage));
        }

        setHorizontalAlignment(SwingConstants.LEFT);
        setHorizontalTextPosition(SwingConstants.RIGHT);
        setVerticalAlignment(SwingConstants.CENTER);
        setIconTextGap(12);

        setFont(new Font("Poppins", Font.BOLD, 14));
        setForeground(Color.WHITE);

        setPreferredSize(new Dimension(210, 45));

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);

        setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 10));
    }

    // Change background colors
    public void setButtonColors(Color normal, Color hover) {

        this.normalColor = normal;
        this.hoverColor = hover;
        this.selectedColor = hover;

        repaint();
    }

    // Change border colors
    public void setBorderColors(Color normal, Color selected) {

        this.normalBorder = normal;
        this.selectedBorder = selected;

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        // Background
        if (isSelected()) {
            g2.setColor(selectedColor);
        } else if (getModel().isRollover()) {
            g2.setColor(hoverColor);
        } else {
            g2.setColor(normalColor);
        }

        g2.fillRoundRect(
                1, 1, width - 2, height - 2,
                20, 20
        );

        // Border
        g2.setColor(isSelected() ? selectedBorder : normalBorder);

        g2.setStroke(new java.awt.BasicStroke(
                isSelected() ? 2f : 1.5f
        ));

        g2.drawRoundRect(
                1, 1, width - 3, height - 3,
                20, 20
        );

        g2.dispose();

        super.paintComponent(g);
    }
}
