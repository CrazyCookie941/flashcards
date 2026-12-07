package com.flashcards;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Card 
{
    public long id;
    public String question;
    public String answer;
    public String reading;
    public int rating;

    public double stability = 0.0;
    public double difficulty = 0.0;
    public LocalDate lastReview = null;
    public LocalDate dueDate = LocalDate.now();

    public void review(int grade, double desiredRetention)
    {
        this.rating = grade;
        LocalDate today = LocalDate.now();

        if (this.lastReview == null)
        {
            this.stability = FSRSScheduler.initStability(grade);
            this.difficulty = FSRSScheduler.initDifficulty(grade);
        }
        else
        {
            long daysElapsed = Math.max(0, ChronoUnit.DAYS.between(this.lastReview, today));
            double r = FSRSScheduler.retrievability(daysElapsed, this.stability);

            this.stability = FSRSScheduler.nextStability(this.difficulty, this.stability, r, grade);
            this.difficulty = FSRSScheduler.nextDifficulty(this.difficulty, grade);
        }

        int intervalDays = FSRSScheduler.nextInterval(this.stability, desiredRetention);
        this.lastReview = today;
        this.dueDate = today.plusDays(intervalDays);
    }
}
