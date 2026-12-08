package com.example.poll.model;

public class PollOption {

    private int id;
    private int pollId;
    private String text;
    private int votes;
    private boolean correct;

    public PollOption() {
    }

    public PollOption(int id, int pollId, String text, int votes, boolean correct) {
        this.id = id;
        this.pollId = pollId;
        this.text = text;
        this.votes = votes;
        this.correct = correct;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPollId() {
        return pollId;
    }

    public void setPollId(int pollId) {
        this.pollId = pollId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getVotes() {
        return votes;
    }

    public void setVotes(int votes) {
        this.votes = votes;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}
