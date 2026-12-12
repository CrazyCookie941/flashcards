package com.flashcards;

import java.util.Deque;
import java.util.ArrayDeque;
import java.util.List;
import java.time.LocalDate;
import java.util.function.Predicate;

public class StudySession 
{
    private final Deque<Card> studyQueue = new ArrayDeque<>();
    private final double desiredRetention;
    private final CardRepository repo;

    public StudySession(CardRepository repo, double desiredRetention, List<Card> cards)
    {
        this.repo = repo;
        this.desiredRetention = desiredRetention;
        this.studyQueue.addAll(cards);
    }

    public Card getCurrentCard() { return studyQueue.peekFirst(); }

    public void submitGrade(int grade)
    {
        if (grade < 1 || grade > 4) { throw new IllegalArgumentException("Grade must be 1-4, got" + grade); }
        if (studyQueue.isEmpty()) { throw new IllegalArgumentException("No cards left in the study session"); }

        Card card = studyQueue.pollFirst();
        card.review(grade, desiredRetention);
        repo.saveProgrss(card);

        if (grade == 1) { studyQueue.addLast(card); }
    }

    public int remaining() { return studyQueue.size(); }
    public boolean isFinished() { return studyQueue.isEmpty(); }
    public int newCount() { return count(card -> card.lastReview == null); }
    public int againCount() { return count(card -> card.lastReview != null && card.lastReview.equals(LocalDate.now())); }
    public int reviewCount() { return count(card -> card.lastReview != null && !card.lastReview.equals(LocalDate.now())); }

    private int count(Predicate<Card> test)
    {
        int total = 0;
        for (Card card : studyQueue)
        {
            if (test.test(card)) { total++; }
        }
        return total;
    }
}
