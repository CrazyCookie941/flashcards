package com.flashcards;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class CardRepository 
{
    public static final String DB_URL = "jdbc:sqlite:data/japanese.db";

    public CardRepository() { initProgressTable(); }

    private void initProgressTable()
    {
        String sql = "CREATE TABLE IF NOT EXISTS progress (" +
                     "note_id INTEGER PRIMARY KEY, " +
                     "stability REAL, " +
                     "difficulty REAL, " +
                     "last_review TEXT, " +
                     "due_date TEXT)";

        try (Connection conn = DriverManager.getConnection(DB_URL); Statement stmt = conn.createStatement()) { stmt.executeUpdate(sql); }
        catch (SQLException e) { System.out.println("Error initialising progress table: " + e.getMessage()); }
    }

    public List<Card> loadNewCards(int limit)
    {
        String sql = "SELECT n.id, n.flds FROM notes n " +
                     "LEFT JOIN progress p ON n.id = p.note_id " +
                     "WHERE p.note_id IS NULL " +
                     "ORDER BY RANDOM() LIMIT ?";
        
        return queryCards(sql, limit, null);
    }

    public List<Card> loadDueCards(int limit)
    {
        String sql = "SELECT n.id, n.flds, p.stability, p.difficulty, p.last_review, p.due_date " +
                     "FROM notes n " +
                     "JOIN progress p ON n.id = p.note_id " +
                     "WHERE p.due_date <= ? " +
                     "ORDER BY p.due_date ASC LIMIT ?";

        return queryCards(sql, limit, LocalDate.now().toString());
    }

    public void saveProgrss(Card card)
    {
        String sql = "INSERT OR REPLACE INTO progress (note_id, stability, difficulty, last_review, due_date) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            pstmt.setLong(1, card.id);
            pstmt.setDouble(2, card.stability);
            pstmt.setDouble(3, card.difficulty);
            pstmt.setString(4, card.lastReview.toString());
            pstmt.setString(5, card.dueDate.toString());
            pstmt.executeUpdate();
        }
        catch (SQLException e) { System.out.println("Error saving progress: " + e.getMessage()); }
    }

    private List<Card> queryCards(String sql, int limit, String dateParam)
    {
        List<Card> cards = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement pstmt = conn.prepareStatement(sql))
        {
            if (dateParam != null)
            {
                pstmt.setString(1, dateParam);
                pstmt.setInt(2, limit);
            }
            else { pstmt.setInt(1, limit); }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next())
            {
                String[] fields = rs.getString("flds").split("\u001f");

                Card card = new Card();
                card.id = rs.getLong("id");
                card.question = cleanHtml(fields[0]);
                card.reading = fields.length > 1 ? cleanHtml(fields[1]) : "";
                card.answer = fields.length > 2 ? cleanHtml(fields[2]) : "";

                if (dateParam != null)
                {
                    card.stability = rs.getDouble("stability");
                    card.difficulty = rs.getDouble("difficulty");
                    card.lastReview = LocalDate.parse(rs.getString("last_review"));
                    card.dueDate = LocalDate.parse(rs.getString("due_date"));
                }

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
