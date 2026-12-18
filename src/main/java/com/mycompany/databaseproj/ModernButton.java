/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;

/**
 *
 * @author LENOVO
 */
import javax.swing.*;
import java.awt.*;

public class ModernButton extends JButton {

    private Color normalColor =
        new Color(48, 35, 79);

    private Color hoverColor =
        new Color(76, 55, 120);

    private boolean hovering = false;

    public ModernButton(String text) {
        super(text);

        setFont(new Font("Poppins", Font.BOLD, 17));
        setForeground(Color.WHITE);

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);

        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                hovering = true;
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                hovering = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(hovering ? hoverColor : normalColor);

        g2.fillRoundRect(
            1, 1, getWidth()-2, getHeight()-2,
            40, 40
        );

        g2.setColor(new Color(114, 229, 255));

        g2.setStroke(new BasicStroke(1.5f));

        g2.drawRoundRect(
            1, 1, getWidth()-3, getHeight()-3,
            40, 40
        );

        g2.dispose();

        super.paintComponent(g);
    }
    
    
    public void setButtonColors(Color normal, Color hover) 
    {
    this.normalColor = normal;
    this.hoverColor = hover;
    repaint();
    }
}