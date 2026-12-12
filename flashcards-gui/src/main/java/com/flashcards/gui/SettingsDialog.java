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
    }    
}
