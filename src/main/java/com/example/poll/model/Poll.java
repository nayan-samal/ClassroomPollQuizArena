package com.example.poll.model;

import java.util.ArrayList;
import java.util.List;

public class Poll {

    private int id;
    private String question;
    private String createdBy;
    private boolean quiz;
    private boolean open;
    private List<PollOption> options = new ArrayList<>();

    public Poll() {
    }

    public Poll(int id, String question, String createdBy, boolean quiz, boolean open) {
        this.id = id;
        this.question = question;
        this.createdBy = createdBy;
        this.quiz = quiz;
        this.open = open;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public boolean isQuiz() {
        return quiz;
    }

    public void setQuiz(boolean quiz) {
        this.quiz = quiz;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public List<PollOption> getOptions() {
        return options;
    }

    public void setOptions(List<PollOption> options) {
        this.options = options;
    }

    public int getTotalVotes() {
        int total = 0;
        for (PollOption option : options) {
            total += option.getVotes();
        }
        return total;
    }

    public double getPercentage(PollOption option) {
        int total = getTotalVotes();
        if (total == 0 || option == null) {
            return 0.0;
        }
        double pct = (option.getVotes() * 100.0) / total;
        return Math.round(pct * 10.0) / 10.0;
    }
}
