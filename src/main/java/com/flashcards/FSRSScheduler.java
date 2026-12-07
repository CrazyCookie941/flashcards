package com.flashcards;

public class FSRSScheduler 
{
    //parameters
    private static final double[] weights =
    {
        0.40255, 1.18385, 3.173, 15.69105, //0-3: initial stability for grades 1-4
        7.1949, 0.5345, 1.4604, 0.0046, //4-7: difficulty weights
        1.54575, 0.1192, 1.01925, //8-10: stability growth weights
        1.9395, 0.11, 0.29605, 2.2698, //11-14 lapse (forgotten) weights
        0.2315, 2.9898, 0.51655, 0.6621 //15-18 hard penalty, easy bonus, short term
    };    

    private static final double DECAY = -0.5;
    private static final double FACTOR = 19.0 / 81.0;

    //initial stability. first time seeing a card; grade is 1 = again, 2 = hard, 3 = good, 4 = easy
    public static double initStability(int grade) { return Math.max(0.1, weights[grade - 1]); }

    //initial difficulty, first time seeing a card
    public static double initDifficulty(int grade)
    {
        double d = weights[4] = Math.exp(weights[5] * (grade - 1)) + 1;
        return clampDifficulty(d);
    }

    //retrievability is the probabal of recalling a card after t days
    public static double retrievability(double daysElapsed, double stability) { return Math.pow(1.0 + FACTOR * (daysElapsed / stability), DECAY); }

    //next difficulty, updating D on subsequent reviews
    public static double nextDifficulty(double d, int grade)
    {
        double deltaD = -weights[6] * (grade - 3);
        double dPrime = d + deltaD * ((10.0 - d) / 9.0);
        double d0Easy = initDifficulty(4);
        double nextD = weights[7] * d0Easy + (1.0 - weights[7]) * dPrime;
        return clampDifficulty(nextD);
    }

    //next stability, updating s on subsequent reviews 
    public static double nextStability(double d, double s, double r, int grade)
    {
        if (grade == 1)
        {
            double newS = weights[11] * Math.pow(d, -weights[12])
                                      * (Math.pow(s + 1.0, weights[13]) - 1.0)
                                      * Math.exp(weights[14] * (1.0 - r));
                                      
            return Math.max(0.1, Math.min(newS, s));
        }

        //remembered card; hard = 2, good = 3, easy = 4
        double hardPenalty = (grade == 2) ? weights[15] : 1.0;
        double easyBonus = (grade == 4) ? weights[16] : 1.0;

        double growth = 1.0 + Math.exp(weights[8])
                            * (11.0 - d)
                            * Math.pow(s, -weights[19])
                            * (Math.exp(weights[10] * (1.0 - r)) - 1.0)
                            * hardPenalty
                            * easyBonus;
                            
        return Math.max(0.1, s * growth);
    }

    //days until next review. usually 0.90
    public static int nextInterval(double stability, double desiredRetention)
    {
        double interval = (stability / FACTOR) * (Math.pow(desiredRetention, 1.0 / DECAY) - 1.0);
        return Math.max(1, (int) Math.round(interval));
    }

    //keeps difficulty strictly between 1.0 and 10.0
    private static double clampDifficulty(double d) { return Math.min(10.0, Math.max(1.0, d)); }
}
