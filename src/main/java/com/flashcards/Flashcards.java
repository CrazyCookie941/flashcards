package com.flashcards;

import java.util.Scanner;
import java.util.List;

public class Flashcards 
{
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);
        CardRepository repo = new CardRepository();

        List<Card> deck = repo.loadCards(10);

        for (Card currentCard : deck)
        {
            System.out.println(currentCard.question);
            scanner.nextLine();

            System.out.println(currentCard.answer);
            System.out.println("H(ard) / M(edium) / E(asy)");
            String difficulty = scanner.nextLine();

            switch (difficulty.toUpperCase())
            {
                case "H":
                    currentCard.rating = 3;
                    break;

                case "M":
                    currentCard.rating = 2;
                    break;

                case "E":
                    currentCard.rating = 1;
                    break;
            }

            System.out.println('\n');
        }

        scanner.close();
    }
}
