package com.example.poll.service;

import com.example.poll.model.Poll;
import com.example.poll.model.PollOption;
import com.example.poll.repository.PollRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PollService {

    private final PollRepository pollRepository;

    // Constructor-based Dependency Injection of PollRepository
    public PollService(PollRepository pollRepository) {
        this.pollRepository = pollRepository;
    }

    public List<Poll> getAllPolls() {
        return pollRepository.findAllPolls();
    }

    public Poll getPollById(int id) {
        return pollRepository.findPollById(id);
    }

    public Poll getActiveOrFirstPoll(Integer requestedId) {
        if (requestedId != null) {
            Poll found = pollRepository.findPollById(requestedId);
            if (found != null) {
                return found;
            }
        }
        List<Poll> all = pollRepository.findAllPolls();
        return all.isEmpty() ? null : all.get(0);
    }

    // CREATE operation
    public int createPoll(String question, String createdBy, boolean quiz,
                          List<String> rawOptions, Integer correctSlot) {
        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Question cannot be empty.");
        }

        String author = (createdBy == null || createdBy.trim().isEmpty())
                ? "Student Presenter"
                : createdBy.trim();

        List<PollOption> validOptions = new ArrayList<>();
        if (rawOptions != null) {
            for (int i = 0; i < rawOptions.size(); i++) {
                String text = rawOptions.get(i);
                if (text != null && !text.trim().isEmpty()) {
                    boolean isCorrect = quiz && (correctSlot != null) && (correctSlot == (i + 1));
                    validOptions.add(new PollOption(0, 0, text.trim(), 0, isCorrect));
                }
            }
        }

        if (validOptions.size() < 2) {
            throw new IllegalArgumentException("Please enter at least 2 options.");
        }

        // Ensure at least one option is marked correct if it is a quiz
        if (quiz) {
            boolean hasCorrect = false;
            for (PollOption opt : validOptions) {
                if (opt.isCorrect()) {
                    hasCorrect = true;
                    break;
                }
            }
            if (!hasCorrect) {
                validOptions.get(0).setCorrect(true);
            }
        }

        Poll poll = new Poll(0, question.trim(), author, quiz, true);
        poll.setOptions(validOptions);
        return pollRepository.insertPoll(poll);
    }

    // UPDATE operation: Cast a vote
    public PollOption castVote(int pollId, int optionId) {
        Poll poll = pollRepository.findPollById(pollId);
        if (poll == null || !poll.isOpen()) {
            return null;
        }
        PollOption option = pollRepository.findOptionById(optionId);
        if (option == null || option.getPollId() != pollId) {
            return null;
        }
        pollRepository.incrementVote(optionId);
        return option;
    }

    // UPDATE operation: Edit poll question, author, status, and option texts
    public void updatePoll(int pollId, String question, String createdBy, boolean open,
                           List<Integer> optionIds, List<String> optionTexts) {
        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Question cannot be empty.");
        }
        String author = (createdBy == null || createdBy.trim().isEmpty())
                ? "Student Presenter"
                : createdBy.trim();

        pollRepository.updatePollDetails(pollId, question.trim(), author, open);

        if (optionIds != null && optionTexts != null && optionIds.size() == optionTexts.size()) {
            for (int i = 0; i < optionIds.size(); i++) {
                String text = optionTexts.get(i);
                if (text == null || text.trim().isEmpty()) {
                    throw new IllegalArgumentException("Option text cannot be left blank.");
                }
                pollRepository.updateOptionText(optionIds.get(i), text.trim());
            }
        }
    }

    // UPDATE operation: Toggle open/closed
    public void toggleStatus(int pollId) {
        Poll poll = pollRepository.findPollById(pollId);
        if (poll != null) {
            pollRepository.updatePollStatus(pollId, !poll.isOpen());
        }
    }

    // UPDATE operation: Reset vote counts to zero
    public void resetVotes(int pollId) {
        pollRepository.resetVotesByPollId(pollId);
    }

    // DELETE operation: Delete poll and its options
    public void deletePoll(int pollId) {
        pollRepository.deletePollById(pollId);
    }
}
