package com.flashcards;

import java.util.Scanner;

public class Flashcards 
{
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        Card testCard = new Card();

        testCard.question = "こんにちは";
        testCard.answer = "hello";
        testCard.rating = 0;

        System.out.println(testCard.question);
        String answer = scanner.nextLine();

        System.out.println(testCard.answer);

        System.out.println("H(ard) / M(edium) / E(asy)");
        String difficulty = scanner.nextLine();

        switch (difficulty)
        {
            case "H":
                testCard.rating = 3;

            case "M":
                testCard.rating = 2;

            case "E":
                testCard.rating = 1;
        }

        scanner.close();
    }

    public static void clearScreen() 
    {  
        System.out.print("\033[H\033[2J");  
        System.out.flush();  
    }
}
