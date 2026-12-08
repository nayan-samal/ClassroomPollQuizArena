package com.example.poll.controller;

import com.example.poll.model.Poll;
import com.example.poll.model.PollOption;
import com.example.poll.service.PollService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
public class PollController {

    private final PollService pollService;

    // Constructor-based Dependency Injection of PollService
    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    // 1. DISPLAY: Home page showing active voting box & all MySQL database records
    @GetMapping("/")
    public String home(@RequestParam(value = "pollId", required = false) Integer pollId, Model model) {
        List<Poll> allPolls = pollService.getAllPolls();
        Poll activePoll = pollService.getActiveOrFirstPoll(pollId);

        model.addAttribute("polls", allPolls);
        model.addAttribute("activePoll", activePoll);
        return "index";
    }

    // 2. UPDATE (Votes): Record a student's vote in MySQL
    @PostMapping("/vote")
    public String submitVote(@RequestParam("pollId") int pollId,
                             @RequestParam(value = "optionId", required = false) Integer optionId,
                             RedirectAttributes redirectAttributes) {
        Poll poll = pollService.getPollById(pollId);
        if (poll == null) {
            redirectAttributes.addFlashAttribute("error", "Poll not found.");
            return "redirect:/";
        }
        if (!poll.isOpen()) {
            redirectAttributes.addFlashAttribute("error", "Voting is closed for this poll.");
            return "redirect:/?pollId=" + pollId;
        }
        if (optionId == null) {
            redirectAttributes.addFlashAttribute("error", "Please select an option before voting.");
            return "redirect:/?pollId=" + pollId;
        }

        PollOption votedOption = pollService.castVote(pollId, optionId);
        if (votedOption == null) {
            redirectAttributes.addFlashAttribute("error", "Could not record vote.");
            return "redirect:/?pollId=" + pollId;
        }

        redirectAttributes.addFlashAttribute("votedOptionId", votedOption.getId());
        redirectAttributes.addFlashAttribute("votedOptionText", votedOption.getText());
        redirectAttributes.addFlashAttribute("votedCorrect", votedOption.isCorrect());
        return "redirect:/results/" + pollId;
    }

    // 3. DISPLAY: Show live results & percentages for a poll
    @GetMapping("/results/{id}")
    public String viewResults(@PathVariable("id") int id, Model model, RedirectAttributes redirectAttributes) {
        Poll poll = pollService.getPollById(id);
        if (poll == null) {
            redirectAttributes.addFlashAttribute("error", "Poll not found.");
            return "redirect:/";
        }
        model.addAttribute("poll", poll);
        return "results";
    }

    // 4. INSERT (Form): Show Create Poll / Quiz page
    @GetMapping("/create")
    public String showCreateForm() {
        return "create-poll";
    }

    // 5. INSERT (Submit): Save new Poll / Quiz to MySQL
    @PostMapping("/create")
    public String createPoll(@RequestParam("question") String question,
                             @RequestParam(value = "createdBy", required = false) String createdBy,
                             @RequestParam(value = "quiz", defaultValue = "false") boolean quiz,
                             @RequestParam(value = "option1", required = false) String option1,
                             @RequestParam(value = "option2", required = false) String option2,
                             @RequestParam(value = "option3", required = false) String option3,
                             @RequestParam(value = "option4", required = false) String option4,
                             @RequestParam(value = "correctSlot", required = false) Integer correctSlot,
                             RedirectAttributes redirectAttributes) {
        try {
            List<String> options = Arrays.asList(option1, option2, option3, option4);
            int newPollId = pollService.createPoll(question, createdBy, quiz, options, correctSlot);
            redirectAttributes.addFlashAttribute("success", "New poll inserted into MySQL database!");
            return "redirect:/?pollId=" + newPollId;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/create";
        }
    }

    // 6. UPDATE (Form): Show Edit Poll page
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") int id, Model model, RedirectAttributes redirectAttributes) {
        Poll poll = pollService.getPollById(id);
        if (poll == null) {
            redirectAttributes.addFlashAttribute("error", "Poll not found.");
            return "redirect:/";
        }
        model.addAttribute("poll", poll);
        return "edit-poll";
    }

    // 7. UPDATE (Submit): Update existing poll & options in MySQL
    @PostMapping("/update")
    public String updatePoll(@RequestParam("id") int id,
                             @RequestParam("question") String question,
                             @RequestParam(value = "createdBy", required = false) String createdBy,
                             @RequestParam("open") boolean open,
                             @RequestParam("optionIds") List<Integer> optionIds,
                             @RequestParam("optionTexts") List<String> optionTexts,
                             RedirectAttributes redirectAttributes) {
        try {
            pollService.updatePoll(id, question, createdBy, open, optionIds, optionTexts);
            redirectAttributes.addFlashAttribute("success", "Poll updated successfully in MySQL!");
            return "redirect:/?pollId=" + id;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/edit/" + id;
        }
    }

    // 8. UPDATE: Toggle Open / Closed status
    @PostMapping("/poll/{id}/toggle")
    public String togglePollStatus(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
        pollService.toggleStatus(id);
        redirectAttributes.addFlashAttribute("success", "Poll status updated.");
        return "redirect:/?pollId=" + id;
    }

    // 9. UPDATE: Reset vote counts to 0
    @PostMapping("/poll/{id}/reset")
    public String resetPollVotes(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
        pollService.resetVotes(id);
        redirectAttributes.addFlashAttribute("success", "Vote counts reset to 0.");
        return "redirect:/?pollId=" + id;
    }

    // 10. DELETE: Remove a poll record from MySQL
    @PostMapping("/delete/{id}")
    public String deletePoll(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
        pollService.deletePoll(id);
        redirectAttributes.addFlashAttribute("success", "Poll deleted from MySQL database.");
        return "redirect:/";
    }
}
