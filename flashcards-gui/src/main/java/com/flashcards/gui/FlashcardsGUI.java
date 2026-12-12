package com.flashcards.gui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class FlashcardsGUI 
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> 
        {
            JFrame window = new JFrame("Flashcards");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setSize(500, 300);

            JLabel label = new JLabel("Hello", SwingConstants.CENTER);
            window.add(label);

            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }    
}
