
package com.mycompany.databaseproj;

import java.awt.Image;
import java.io.File;
import java.net.URL;
import javax.swing.ImageIcon;

public class ImageLoader {

    public static ImageIcon loadImage(
            String imagePath,
            int width,
            int height) {

        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }

        try {

            ImageIcon original = null;

            // First: Search inside project resources
            URL imageURL = ImageLoader.class.getResource(imagePath);

            if (imageURL != null) {
                original = new ImageIcon(imageURL);
            } else {

                // Second: Search using external file path
                File file = new File(imagePath);

                if (file.exists() && file.isFile()) {
                    original = new ImageIcon(file.getAbsolutePath());
                }
            }

            if (original == null
                    || original.getIconWidth() <= 0
                    || original.getIconHeight() <= 0) {
                return null;
            }

            int originalWidth = original.getIconWidth();
            int originalHeight = original.getIconHeight();

            double scale = Math.min(
                    (double) width / originalWidth,
                    (double) height / originalHeight
            );

            int newWidth = Math.max(
                    1,
                    (int) (originalWidth * scale)
            );

            int newHeight = Math.max(
                    1,
                    (int) (originalHeight * scale)
            );

            Image scaled = original.getImage().getScaledInstance(
                    newWidth,
                    newHeight,
                    Image.SCALE_SMOOTH
            );

            return new ImageIcon(scaled);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
