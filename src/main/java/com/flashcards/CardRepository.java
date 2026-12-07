package com.flashcards;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class CardRepository 
{
    public static final String DB_URL = "jdbc:sqlite:data/japanese.db";

    public List<Card> loadCards(int limit)
    {
        List<Card> cards = new ArrayList<>();
        String sql = "SELECT flds FROM notes ORDER BY RANDOM() LIMIT ?";

        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next())
            {
                String[] fields = rs.getString("flds").split("\u001f");

                Card card = new Card();
                card.question = cleanHtml(fields[0]);
                card.reading = cleanHtml(fields[1]);
                card.answer = fields.length > 2 ? cleanHtml(fields[2]) : "";
                card.rating = 0;

                cards.add(card);
            }
        }
        catch (SQLException e) { System.out.println("Database error: " + e.getMessage()); }

        return cards;
    }

    private String cleanHtml(String text)
    {
        return text.replaceAll("<[^>]*>", "")
                    .replaceAll("\\[sound:[^\\]]*\\]", "")
                    .replace("&nbsp;", " ")
                    .replace("&amp;", "&")
                    .replace("&quot;", "\"")
                    .replace("&#39;", "'")
                    .replaceAll("\\s+", " ")
                    .trim();
    }
}
