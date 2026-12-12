package com.flashcards.gui;

import com.flashcards.*;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.awt.Color;
import java.awt.FlowLayout;

import com.formdev.flatlaf.FlatDarkLaf;


public class FlashcardsGUI 
{
    private final Settings settings;
    private final StudySession session;

    private final JLabel label = new JLabel("", SwingConstants.CENTER);
    private final JTextField answerField = new JTextField();
    private final JButton showAnswerButton = new JButton("Show answer");

    private final CardLayout buttonLayout = new CardLayout();
    private final JPanel buttonArea = new JPanel(buttonLayout);
    private final JLabel newCount = new JLabel("0");
    private final JLabel againCount = new JLabel("0");
    private final JLabel reviewCount = new JLabel("0");

    public FlashcardsGUI()
    {
        settings = Settings.load();
        CardRepository repo = new CardRepository();

        List<Card> allCards = new ArrayList<>();
        allCards.addAll(repo.loadNewCards(settings.dailyNewLimit));
        allCards.addAll(repo.loadDueCards(settings.dailyReviewLimit));

        session = new StudySession(repo, settings.desiredRetention, allCards);
    }

    public static void main(String[] args)
    {
        FlatDarkLaf.setup();
        FlashcardsGUI gui = new FlashcardsGUI();
        SwingUtilities.invokeLater(() -> gui.BuildWindow());;
    }

    private void BuildWindow()
    {
        JFrame window = new JFrame("Flashcards");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setSize(450, 630);

        label.setFont(new Font("SansSerif", Font.PLAIN, 40));
        answerField.setFont(new Font("SansSerif", Font.PLAIN, 18));

        showAnswerButton.addActionListener(event -> revealAnswer());
        answerField.addActionListener(event -> revealAnswer());

        JPanel gradePanel = new JPanel(new GridLayout(1, 4));
        gradePanel.add(gradeButton("Again", 1));
        gradePanel.add(gradeButton("Hard", 2));
        gradePanel.add(gradeButton("Good", 3));
        gradePanel.add(gradeButton("Easy", 4));

        buttonArea.add(showAnswerButton, "question");
        buttonArea.add(gradePanel, "grade");

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(answerField, BorderLayout.NORTH);
        bottomPanel.add(buttonArea, BorderLayout.SOUTH);

        Font countFont = new Font("SansSerif", Font.BOLD, 16);
        newCount.setFont(countFont);
        againCount.setFont(countFont);
        reviewCount.setFont(countFont);
        newCount.setForeground(new Color(0x5CC96B));
        againCount.setForeground(new Color(0xF07178));
        reviewCount.setForeground(new Color(0x61AFEF));

        JPanel countsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        countsPanel.add(newCount);
        countsPanel.add(againCount);
        countsPanel.add(reviewCount);

        window.add(label, BorderLayout.CENTER);
        window.add(bottomPanel, BorderLayout.SOUTH);
        JButton settingsButton = new JButton("Settings");
        settingsButton.addActionListener(event -> 
        {
            SettingsDialog.open(window, settings);
            answerField.requestFocusInWindow();
        });
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(settingsButton, BorderLayout.WEST);
        topPanel.add(countsPanel, BorderLayout.EAST);
        window.add(topPanel, BorderLayout.NORTH);
        window.setLocationRelativeTo(null);
        showQuestion();
        window.setVisible(true);
        answerField.requestFocusInWindow();
    }

    private JButton gradeButton(String text, int grade)
    {
        JButton button = new JButton(text);
        button.addActionListener(event -> submitGrade(grade));
        return button;
    }

    private void showQuestion()
    {
        updateCounts();
        
        Card card = session.getCurrentCard();
        if (card == null)
        {
            showFinished();
            return;
        }

        label.setText(cardHtml(card, false));
        answerField.setText("");
        answerField.setEnabled(true);
        buttonLayout.show(buttonArea, "question");
        answerField.requestFocusInWindow();
    }

    private void revealAnswer()
    {
        Card card = session.getCurrentCard();
        if (card == null) { return; }

        label.setText(cardHtml(card, true));
        answerField.setEditable(true);
        buttonLayout.show(buttonArea, "grade");
    }

    private void submitGrade(int grade)
    {
        session.submitGrade(grade);
        showQuestion();
    }

    private void showFinished()
    {
        label.setText("All cards reviewed for today");
        answerField.setText("null");
        answerField.setEnabled(false);
        showAnswerButton.setEnabled(false);
        buttonLayout.show(buttonArea, "question");
    }

    private String cardHtml(Card card, boolean showAnswer)
    {
        StringBuilder html = new StringBuilder("<html><div style='text-align:center'>");

        if (settings.showReading && !card.reading.isEmpty() && !card.reading.equals(card.question))
        {
            html.append("<span style='font-size:18pt'>").append(card.reading).append("</span><br>");
        }

        html.append(card.question);

        if (showAnswer)
        {
            html.append("<br><br><span style='font-size:18pt'>").append(card.answer).append("</span>");
        }

        html.append("</div></html>");
        return html.toString();
    }

    private void updateCounts()
    {
        newCount.setText(String.valueOf(session.newCount()));
        againCount.setText(String.valueOf(session.againCount()));
        reviewCount.setText(String.valueOf(session.reviewCount()));
    }
}
