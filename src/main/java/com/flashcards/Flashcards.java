package com.flashcards;

import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Flashcards 
{
    public static List<Card> newCards = new ArrayList<>();
    public static List<Card> reviewCards = new ArrayList<>();

    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);
        CardRepository repo = new CardRepository();

        newCards.addAll(repo.loadCards(10));

        List<Card> studyQueue = new ArrayList<>(newCards);

        while (!studyQueue.isEmpty())
        {
            List<Card> againCards = new ArrayList<>();

            for (Card currentCard : studyQueue)
            {
                System.out.println(currentCard.question + " (" + currentCard.reading + ")");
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

                currentCard.review(grade);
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
