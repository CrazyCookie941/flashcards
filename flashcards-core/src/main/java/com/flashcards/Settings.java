package com.flashcards;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Settings 
{
    private static final String PATH = "settings.properties";
    
    public int dailyNewLimit = 10;
    public int dailyReviewLimit = 20;
    public boolean showReading = true;
    public double desiredRetention = 0.90;

    public static Settings load()
    {
        Settings s = new Settings();
        Properties props = new Properties();

        try (FileInputStream in = new FileInputStream(PATH)) { props.load(in); }
        catch (IOException e) { return s; }

        try 
        {
            s.dailyNewLimit = Integer.parseInt(props.getProperty("daily_new_limit", "10"));
            s.dailyReviewLimit = Integer.parseInt(props.getProperty("daily_review_limit", "20"));
            s.showReading = Boolean.parseBoolean(props.getProperty("show_reading", "true"));
            s.desiredRetention = Double.parseDouble(props.getProperty("desired_retention", "0.90"));
        }
        catch (NumberFormatException e) { System.out.println("Bad value in " + PATH + ", using defaults"); }

        return s;
    }

    public void save() throws IOException
    {
        Properties props = new Properties();
        props.setProperty("daily_new_limit", String.valueOf(dailyNewLimit));
        props.setProperty("daily_review_limit", String.valueOf(dailyReviewLimit));
        props.setProperty("show_reading", String.valueOf(showReading));
        props.setProperty("desired_retention", String.valueOf(desiredRetention));

        try (FileOutputStream out = new FileOutputStream(PATH)) { props.store(out, "flashcard app settings"); }
    }
}
