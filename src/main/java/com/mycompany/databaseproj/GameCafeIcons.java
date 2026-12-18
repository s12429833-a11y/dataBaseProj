
package com.mycompany.databaseproj;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.Path2D;

public class GameCafeIcons {

    // White outline waving hand icon
    public static Icon waveIcon() {
        return new Icon() {

            @Override
            public int getIconWidth() {
                return 30;
            }

            @Override
            public int getIconHeight() {
                return 30;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.translate(x, y);

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(Color.WHITE);

                g2.setStroke(new BasicStroke(
                        2.0f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

                // Hand outline
                Path2D hand = new Path2D.Double();

                hand.moveTo(8, 27);

                hand.lineTo(8, 18);

                hand.curveTo(5, 17, 3, 15, 4, 13);
                hand.curveTo(5, 11, 7, 12, 9, 15);

                hand.lineTo(9, 5);
                hand.curveTo(9, 2, 12, 2, 12, 5);
                hand.lineTo(12, 13);

                hand.lineTo(13, 4);
                hand.curveTo(13, 1, 16, 1, 16, 4);
                hand.lineTo(16, 13);

                hand.lineTo(17, 6);
                hand.curveTo(17, 3, 20, 3, 20, 6);
                hand.lineTo(20, 14);

                hand.lineTo(21, 10);
                hand.curveTo(21, 7, 24, 7, 24, 10);
                hand.lineTo(24, 18);

                hand.curveTo(25, 23, 22, 26, 18, 27);

                hand.closePath();

                g2.draw(hand);

                // Palm detail line
                Path2D palmLine = new Path2D.Double();

                palmLine.moveTo(12, 19);
                palmLine.curveTo(15, 17, 19, 18, 21, 20);

                g2.draw(palmLine);

                g2.dispose();
            }
        };
    }

    // Rating star icon
    public static Icon starIcon() {
        return new Icon() {

            @Override
            public int getIconWidth() {
                return 15;
            }

            @Override
            public int getIconHeight() {
                return 15;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.translate(x, y);

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                Path2D star = new Path2D.Double();

                double centerX = 7.5;
                double centerY = 7.5;
                double outer = 7;
                double inner = 3;

                for (int i = 0; i < 10; i++) {

                    double angle =
                            Math.PI * i / 5 - Math.PI / 2;

                    double radius =
                            (i % 2 == 0) ? outer : inner;

                    double px =
                            centerX + Math.cos(angle) * radius;

                    double py =
                            centerY + Math.sin(angle) * radius;

                    if (i == 0) {
                        star.moveTo(px, py);
                    } else {
                        star.lineTo(px, py);
                    }
                }

                star.closePath();

                g2.setColor(new Color(255, 195, 75));
                g2.fill(star);

                g2.dispose();
            }
        };
    }
}
