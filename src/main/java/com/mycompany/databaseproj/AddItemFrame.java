
package com.mycompany.databaseproj;

import java.util.ArrayList;
import javax.swing.WindowConstants;

public class AddItemFrame extends javax.swing.JFrame {

    private AddItemPanel panel;

    public AddItemFrame(ArrayList<MenuItem> menuItems) {

        initComponents();

        panel = new AddItemPanel(menuItems);

        setContentPane(panel);

        setDefaultCloseOperation(
                WindowConstants.DISPOSE_ON_CLOSE
        );

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        setDefaultCloseOperation(
                WindowConstants.EXIT_ON_CLOSE
        );

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(getContentPane());

        getContentPane().setLayout(layout);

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

        pack();
    }
}
