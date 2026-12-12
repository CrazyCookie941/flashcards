package com.flashcards.cli;
import com.flashcards.Card;
import com.flashcards.CardRepository;
import com.flashcards.Settings;
import com.flashcards.StudySession;

import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

public class FlashcardsCLI
{
    public static List<Card> newCards = new ArrayList<>();
    public static List<Card> reviewCards = new ArrayList<>();

    public static void main(String[] args)
    {
        Settings settings = Settings.load();

        int newLimit = settings.dailyNewLimit;
        int reviewLimit = settings.dailyReviewLimit;
        boolean showReading = settings.showReading;
        double desiredRetention = settings.desiredRetention;

        CardRepository repo = new CardRepository();
        Scanner scanner = new Scanner(System.in);
        List<Card> newCards = repo.loadNewCards(newLimit);
        List<Card> dueCards = repo.loadDueCards(reviewLimit);

        System.out.println("Welcome back! Today you have " + newCards.size() + " new cards to study and " + dueCards.size() + " review cards to study.");
        System.out.println("Press Enter to begin");
        scanner.nextLine();

        List<Card> allCards = new ArrayList<>();
        allCards.addAll(newCards);
        allCards.addAll(dueCards);

        StudySession session = new StudySession(repo, desiredRetention, allCards);

        while (!session.isFinished())
        {
            Card card = session.getCurrentCard();
            if (showReading) { System.out.println(card.question + " (" + card.reading + ")"); }
            else { System.out.println(card.question); }

            scanner.nextLine();
            System.out.println(card.answer);
            int grade = readGrade(scanner);

            session.submitGrade(grade);
            clearScreen();
        }
        System.out.println("Session complete");
        scanner.close();
    }

    private static int readGrade(Scanner scanner)
    {
        while (true)
        {
            System.out.println("A(gain) / H(ard) / G(ood) / E(asy)");
            String input = scanner.nextLine().trim().toUpperCase();

            switch (input)
            {
                case "A": return 1;
                case "H": return 2;
                case "G": return 3;
                case "E": return 4;
                default: System.out.println("Please type A, H, G, or E");
            }
        }
    }

    public static void clearScreen()
    {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
}
