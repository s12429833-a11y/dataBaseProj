
package com.mycompany.databaseproj;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import net.miginfocom.swing.MigLayout;

public class gameInfo extends javax.swing.JPanel {

    private final Color BG = new Color(15, 19, 43);
    private final Color CARD = new Color(35, 42, 78);
    private final Color PURPLE = new Color(48, 35, 79);
    private final Color LIGHT_PURPLE = new Color(190, 155, 245);
    private final Color WHITE = Color.WHITE;

    private boolean isPlaying = false;

    public gameInfo(Game game) {

        initComponents();

        setBackground(BG);
        setLayout(new BorderLayout());

        // Main Content Panel
        JPanel content = new JPanel(
                new MigLayout(
                        "fillx, wrap 1, insets 25 45 30 45, gapy 16",
                        "[grow, fill]",
                        "[]"
                )
        );

        content.setBackground(BG);
        content.setOpaque(false);

        // Game Name
        JLabel nameLabel = new JLabel(game.name);
        nameLabel.setFont(new Font("Poppins", Font.BOLD, 27));
        nameLabel.setForeground(WHITE);

        content.add(nameLabel, "center");

        // ================= GAME IMAGE =================

        ImageIcon original = ImageLoader.loadImage(
                game.imagePath,
                700,
                300
        );

        if (original != null) {

            JLabel imageLabel = new JLabel() {

                @Override
                protected void paintComponent(Graphics g) {

                    Graphics2D g2 = (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    g2.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC
                    );

                    int arc = 28;

                    g2.setClip(
                            new java.awt.geom.RoundRectangle2D.Float(
                                    0, 0, getWidth(), getHeight(), arc, arc
                            )
                    );

                    Image img = original.getImage();

                    double scale = Math.max(
                            (double) getWidth() / img.getWidth(this),
                            (double) getHeight() / img.getHeight(this)
                    );

                    int w = (int) (img.getWidth(this) * scale);
                    int h = (int) (img.getHeight(this) * scale);

                    int x = (getWidth() - w) / 2;
                    int y = (getHeight() - h) / 2;

                    g2.drawImage(img, x, y, w, h, this);

                    g2.dispose();
                }
            };

            imageLabel.setPreferredSize(new Dimension(700, 300));
            imageLabel.setMinimumSize(new Dimension(700, 300));
            imageLabel.setMaximumSize(new Dimension(700, 300));

            content.add(imageLabel, "center, w 700!, h 300!");

        } else {

            JLabel imageLabel = new JLabel("No Image Available");
            imageLabel.setFont(new Font("Poppins", Font.PLAIN, 14));
            imageLabel.setForeground(WHITE);

            content.add(imageLabel, "center");
        }

        // ================= GAME INFORMATION =================

        JPanel infoPanel = new JPanel(
                new MigLayout(
                        "fillx, insets 18 25 18 25",
                        "[grow][grow][grow]",
                        "[]"
                )
        ) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(CARD);

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 24, 24
                );

                g2.dispose();
            }
        };

        infoPanel.setOpaque(false);
        infoPanel.setBackground(CARD);

        // Rating
        JPanel ratingInfo = new JPanel(
                new MigLayout("wrap 1, insets 5", "[center]")
        );

        ratingInfo.setOpaque(false);

        java.net.URL starURL = getClass().getResource("/images/star.png");

        Image starImage = null;

        if (starURL != null) {
            starImage = new ImageIcon(starURL).getImage();
        }

        final Image finalStarImage = starImage;

        JLabel ratingValue = new JLabel(game.rating) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                if (finalStarImage != null) {

                    Graphics2D g2 = (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC
                    );

                    g2.drawImage(
                            finalStarImage,
                            0, 0, 18, 18,
                            this
                    );

                    g2.dispose();
                }
            }
        };

        ratingValue.setBorder(
                BorderFactory.createEmptyBorder(0, 23, 0, 0)
        );

        ratingValue.setFont(new Font("Poppins", Font.BOLD, 16));
        ratingValue.setForeground(LIGHT_PURPLE);

        JLabel ratingTitle = new JLabel("Rating");
        ratingTitle.setFont(new Font("Poppins", Font.PLAIN, 11));
        ratingTitle.setForeground(WHITE);

        ratingInfo.add(ratingValue);
        ratingInfo.add(ratingTitle);

        infoPanel.add(ratingInfo, "center");

        // Age and Category
        infoPanel.add(createInfo(game.age, "Age"), "center");
        infoPanel.add(createInfo(game.genre.name(), "Category"), "center");

        content.add(infoPanel, "growx");

        // ================= DESCRIPTION =================

        JLabel descriptionTitle = new JLabel("About this game");

        descriptionTitle.setFont(new Font("Poppins", Font.BOLD, 20));
        descriptionTitle.setForeground(LIGHT_PURPLE);

        JTextArea description = new JTextArea(game.description);

        description.setFont(new Font("Poppins", Font.PLAIN, 14));
        description.setForeground(WHITE);
        description.setBackground(BG);

        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        description.setEditable(false);
        description.setFocusable(false);
        description.setOpaque(false);

        description.setBorder(
                BorderFactory.createEmptyBorder(8, 5, 8, 5)
        );

        description.setHighlighter(null);
        description.setCaretColor(BG);

        JPanel descriptionPanel = new JPanel(
                new MigLayout(
                        "fillx, wrap 1, insets 0",
                        "[grow, fill]"
                )
        );

        descriptionPanel.setOpaque(false);

        descriptionPanel.add(descriptionTitle);
        descriptionPanel.add(description, "growx, h 140!");

        content.add(descriptionPanel, "growx");

        // ================= PLAY BUTTON =================

        GameSideButton playButton = new GameSideButton("Play", "");

        playButton.setForeground(WHITE);
        playButton.setBackground(PURPLE);
        playButton.setFocusPainted(false);
        playButton.setBorderPainted(false);

        playButton.setButtonColors(
                new Color(78, 58, 115),
                new Color(115, 85, 166)
        );

        playButton.setBorderColors(
                new Color(190, 165, 225),
                new Color(215, 190, 250)
        );

        playButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        playButton.addActionListener(e -> {

            isPlaying = !isPlaying;

            if (isPlaying) {

                playButton.setText("Playing...");

                playButton.setButtonColors(
                        new Color(40, 91, 80),
                        new Color(57, 125, 108)
                );

                playButton.setBorderColors(
                        new Color(100, 190, 160),
                        new Color(130, 220, 185)
                );

            } else {

                playButton.setText("Play");

                playButton.setButtonColors(
                        new Color(78, 58, 115),
                        new Color(115, 85, 166)
                );

                playButton.setBorderColors(
                        new Color(190, 165, 225),
                        new Color(215, 190, 250)
                );
            }
        });

        JLabel line = new JLabel(
                "Click Play to start your adventure!"
        );

        line.setFont(new Font("Poppins", Font.BOLD, 12));
        line.setForeground(LIGHT_PURPLE);

        JPanel playPanel = new JPanel(
                new MigLayout(
                        "wrap 1, insets 0, gapy 8, fillx",
                        "[center]"
                )
        );

        playPanel.setOpaque(false);

        playPanel.add(playButton, "center, w 250!, h 48!");
        playPanel.add(line, "center");

        content.add(playPanel, "center");

        // Add Content
        add(content, BorderLayout.CENTER);
    }

    // ================= INFO PANEL =================

    private JPanel createInfo(String value, String title) {

        JPanel panel = new JPanel(
                new MigLayout(
                        "wrap 1, insets 5",
                        "[center]"
                )
        );

        panel.setOpaque(false);

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(
                new Font("Poppins", Font.BOLD, 16)
        );

        valueLabel.setForeground(LIGHT_PURPLE);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Poppins", Font.PLAIN, 11)
        );

        titleLabel.setForeground(WHITE);

        panel.add(valueLabel);
        panel.add(titleLabel);

        return panel;
    }
    // ================= INIT COMPONENTS =================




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
