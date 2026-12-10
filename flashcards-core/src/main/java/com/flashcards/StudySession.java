package com.flashcards;

import java.util.Deque;
import java.util.ArrayDeque;
import java.util.List;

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
}
