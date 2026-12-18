/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.databaseproj;


import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CustomDatePicker extends JPanel {

    private DatePicker datePicker;

    public CustomDatePicker() {

        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(250, 44));

        DatePickerSettings settings = new DatePickerSettings();

        settings.setFormatForDatesCommonEra("dd/MM/yyyy");
        settings.setAllowEmptyDates(true);

        datePicker = new DatePicker(settings);

        datePicker.getComponentDateTextField().setBackground(
            new Color(34, 40, 68)
        );

        datePicker.getComponentDateTextField().setForeground(Color.WHITE);

        datePicker.getComponentDateTextField().setCaretColor(Color.WHITE);

        datePicker.getComponentDateTextField().setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        datePicker.getComponentDateTextField().setBorder(
            new EmptyBorder(10, 12, 10, 12)
        );

        datePicker.getComponentDateTextField().setOpaque(true);

        add(datePicker, BorderLayout.CENTER);
    }

    public java.time.LocalDate getDate() {
        return datePicker.getDate();
    }

    public void setDate(java.time.LocalDate date) {
        datePicker.setDate(date);
    }
}