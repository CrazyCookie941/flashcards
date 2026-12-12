package com.flashcards.gui;

import com.flashcards.Settings;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class SettingsDialog 
{
    public static void open(JFrame owner, Settings settings)
    {
        JDialog dialog = new JDialog(owner, "Settings", true);

        JSpinner newLimit = new JSpinner(new SpinnerNumberModel(settings.dailyNewLimit, 0, 500, 1));
        JSpinner reviewLimit = new JSpinner(new SpinnerNumberModel(settings.dailyReviewLimit, 0, 2000, 5));
        JSpinner retention = new JSpinner(new SpinnerNumberModel(settings.desiredRetention, 0.70, 0.97, 0.01));
        retention.setEditor(new JSpinner.NumberEditor(retention, "0.00"));
        JCheckBox showReading = new JCheckBox("Show reading (furigana)", settings.showReading);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("New cards per session"));
        form.add(newLimit);
        form.add(new JLabel("Review cards per session"));
        form.add(reviewLimit);
        form.add(new JLabel("Desired retention (0.70 - 0.97)"));
        form.add(retention);
        form.add(showReading);
        form.add(new JLabel(""));

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");

        save.addActionListener(event -> 
        {
            settings.dailyNewLimit = ((Number) newLimit.getValue()).intValue();
            settings.dailyReviewLimit = ((Number) reviewLimit.getValue()).intValue();
            settings.showReading = showReading.isSelected();

            double rawRetention = ((Number) retention.getValue()).doubleValue();
            settings.desiredRetention = Math.round(rawRetention * 100) / 100.0;

            try
            {
                settings.save();
                dialog.dispose();
            }
            catch (IOException e)
            {
                JOptionPane.showMessageDialog(dialog, "Could not save settings: " +  e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancel.addActionListener(event -> dialog.dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }    
}
