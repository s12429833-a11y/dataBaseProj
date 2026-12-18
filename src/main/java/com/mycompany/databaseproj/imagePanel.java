/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;


import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class imagePanel extends JPanel {

    private Image backgroundImage;

    public imagePanel(String imagePath) {

    java.net.URL imageURL = getClass().getResource(imagePath);

    if (imageURL == null) {
       throw new RuntimeException("Image not found: " + imagePath);
     
    }

    backgroundImage = new ImageIcon(imageURL).getImage();

    setLayout(null);
}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(backgroundImage, 0, 0,
                getWidth(), getHeight(), this);
    }
}