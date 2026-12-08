package com.flashcards.cli;
import com.flashcards.Card;
import com.flashcards.CardRepository;

import java.util.Scanner;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Properties;

public class FlashcardsCLI
{
    public static List<Card> newCards = new ArrayList<>();
    public static List<Card> reviewCards = new ArrayList<>();

    public static void main(String[] args)
    {
        String settingsPath = "settings.properties";

        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(settingsPath)) { props.load(in); }
        catch (IOException e) { System.out.println("Could not load " + settingsPath); }

        int newLimit = Integer.parseInt(props.getProperty("daily_new_limit", "10"));
        int reviewLimit = Integer.parseInt(props.getProperty("daily_review_limit", "20"));
        boolean showReading = Boolean.parseBoolean(props.getProperty("show_reading", "true"));
        double desiredRetention = Double.parseDouble(props.getProperty("desired_retention", "0.90"));

        CardRepository repo = new CardRepository();
        Scanner scanner = new Scanner(System.in);
        newCards.addAll(repo.loadNewCards(newLimit));
        reviewCards.addAll(repo.loadDueCards(reviewLimit));

        System.out.println("Welcome back! Today you have " + newCards.size() + " new cards to study and " + reviewCards.size() + " review cards to study.");
        System.out.println("Press Enter to begin");
        scanner.nextLine();

        List<Card> studyQueue = new ArrayList<>();
        studyQueue.addAll(reviewCards);
        studyQueue.addAll(newCards);

        while (!studyQueue.isEmpty())
        {
            List<Card> againCards = new ArrayList<>();

            for (Card currentCard : studyQueue)
            {
                if (showReading) { System.out.println(currentCard.question + " (" + currentCard.reading + ")"); }
                else { System.out.println(currentCard.question); }
                scanner.nextLine();

                System.out.println(currentCard.answer);
                System.out.println("A(gain) / H(ard) / G(ood) / E(asy)");
                String difficulty = scanner.nextLine();

                int grade = 3; //default to good (3)
                switch (difficulty.trim().toUpperCase())
                {
                    case "A":
                        grade = 1;
                        againCards.add(currentCard);
                        break;

                    case "H":
                        grade = 2;
                        break;

                    case "G":
                        grade = 3;
                        break;

                    case "E":
                        grade = 4;
                        break;
                }

                currentCard.review(grade, desiredRetention);
                repo.saveProgrss(currentCard);
                if (grade > 1 && !reviewCards.contains(currentCard)) { reviewCards.add(currentCard); }
                reviewCards.add(currentCard);
                clearScreen();
            }
            Collections.shuffle(againCards);
            studyQueue = againCards;
        }
        newCards.clear();
        scanner.close();
    }

    public static void clearScreen()
    {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
}
