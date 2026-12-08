package com.example.poll.repository;

import com.example.poll.model.Poll;
import com.example.poll.model.PollOption;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

@Repository
public class PollRepository {

    private final JdbcTemplate jdbcTemplate;

    // Spring Boot automatically injects JdbcTemplate connected to MySQL
    public PollRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Maps a database row from 'polls' table into a Poll Java object
    private final RowMapper<Poll> pollRowMapper = (rs, rowNum) -> {
        Poll poll = new Poll();
        poll.setId(rs.getInt("id"));
        poll.setQuestion(rs.getString("question"));
        poll.setCreatedBy(rs.getString("created_by"));
        poll.setQuiz(rs.getBoolean("is_quiz"));
        poll.setOpen(rs.getBoolean("is_open"));
        return poll;
    };

    // Maps a database row from 'poll_options' table into a PollOption Java object
    private final RowMapper<PollOption> optionRowMapper = (rs, rowNum) -> {
        PollOption option = new PollOption();
        option.setId(rs.getInt("id"));
        option.setPollId(rs.getInt("poll_id"));
        option.setText(rs.getString("option_text"));
        option.setVotes(rs.getInt("votes"));
        option.setCorrect(rs.getBoolean("is_correct"));
        return option;
    };

    // Seeds 3 sample records only if the 'polls' table is empty
    @PostConstruct
    public void seedSampleDataIfEmpty() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM polls", Integer.class);
        if (count != null && count == 0) {
            Poll p1 = new Poll(0, "Which Java topic took the longest to understand?", "Group Demo", false, true);
            p1.setOptions(Arrays.asList(
                    new PollOption(0, 0, "Spring Boot & Dependency Injection", 5, false),
                    new PollOption(0, 0, "JDBC & SQL Queries", 4, false),
                    new PollOption(0, 0, "Multithreading & Synchronization", 3, false),
                    new PollOption(0, 0, "Collections & Generics", 2, false)
            ));
            insertPoll(p1);

            Poll p2 = new Poll(0, "Quick Quiz: Which Spring annotation marks the Data Access (DAO) layer?", "Group Demo", true, true);
            p2.setOptions(Arrays.asList(
                    new PollOption(0, 0, "@Repository", 6, true),
                    new PollOption(0, 0, "@Controller", 1, false),
                    new PollOption(0, 0, "@RequestMapping", 2, false),
                    new PollOption(0, 0, "@ResponseBody", 0, false)
            ));
            insertPoll(p2);

            Poll p3 = new Poll(0, "Best snack during late-night coding and exam prep?", "Group Demo", false, true);
            p3.setOptions(Arrays.asList(
                    new PollOption(0, 0, "Masala Chai & Samosa", 7, false),
                    new PollOption(0, 0, "Cold Coffee", 4, false),
                    new PollOption(0, 0, "Maggi", 5, false),
                    new PollOption(0, 0, "Pizza", 2, false)
            ));
            insertPoll(p3);
        }
    }

    // ==================== CREATE (INSERT) ====================

    public int insertPoll(Poll poll) {
        String insertPollSql = "INSERT INTO polls (question, created_by, is_quiz, is_open) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(insertPollSql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, poll.getQuestion());
            ps.setString(2, poll.getCreatedBy());
            ps.setBoolean(3, poll.isQuiz());
            ps.setBoolean(4, poll.isOpen());
            return ps;
        }, keyHolder);

        int generatedPollId = keyHolder.getKey().intValue();

        String insertOptionSql = "INSERT INTO poll_options (poll_id, option_text, votes, is_correct) VALUES (?, ?, ?, ?)";
        for (PollOption option : poll.getOptions()) {
            jdbcTemplate.update(
                    insertOptionSql,
                    generatedPollId,
                    option.getText(),
                    option.getVotes(),
                    option.isCorrect()
            );
        }
        return generatedPollId;
    }

    // ==================== READ (DISPLAY) ====================

    public List<Poll> findAllPolls() {
        String sql = "SELECT * FROM polls ORDER BY id ASC";
        List<Poll> polls = jdbcTemplate.query(sql, pollRowMapper);
        for (Poll poll : polls) {
            poll.setOptions(findOptionsByPollId(poll.getId()));
        }
        return polls;
    }

    public Poll findPollById(int id) {
        String sql = "SELECT * FROM polls WHERE id = ?";
        List<Poll> results = jdbcTemplate.query(sql, pollRowMapper, id);
        if (results.isEmpty()) {
            return null;
        }
        Poll poll = results.get(0);
        poll.setOptions(findOptionsByPollId(poll.getId()));
        return poll;
    }

    public List<PollOption> findOptionsByPollId(int pollId) {
        String sql = "SELECT * FROM poll_options WHERE poll_id = ? ORDER BY id ASC";
        return jdbcTemplate.query(sql, optionRowMapper, pollId);
    }

    public PollOption findOptionById(int optionId) {
        String sql = "SELECT * FROM poll_options WHERE id = ?";
        List<PollOption> results = jdbcTemplate.query(sql, optionRowMapper, optionId);
        return results.isEmpty() ? null : results.get(0);
    }

    // ==================== UPDATE ====================

    public void incrementVote(int optionId) {
        String sql = "UPDATE poll_options SET votes = votes + 1 WHERE id = ?";
        jdbcTemplate.update(sql, optionId);
    }

    public void updatePollDetails(int pollId, String question, String createdBy, boolean open) {
        String sql = "UPDATE polls SET question = ?, created_by = ?, is_open = ? WHERE id = ?";
        jdbcTemplate.update(sql, question, createdBy, open, pollId);
    }

    public void updateOptionText(int optionId, String optionText) {
        String sql = "UPDATE poll_options SET option_text = ? WHERE id = ?";
        jdbcTemplate.update(sql, optionText, optionId);
    }

    public void updatePollStatus(int pollId, boolean open) {
        String sql = "UPDATE polls SET is_open = ? WHERE id = ?";
        jdbcTemplate.update(sql, open, pollId);
    }

    public void resetVotesByPollId(int pollId) {
        String sql = "UPDATE poll_options SET votes = 0 WHERE poll_id = ?";
        jdbcTemplate.update(sql, pollId);
    }

    // ==================== DELETE ====================

    public void deletePollById(int pollId) {
        jdbcTemplate.update("DELETE FROM poll_options WHERE poll_id = ?", pollId);
        jdbcTemplate.update("DELETE FROM polls WHERE id = ?", pollId);
    }
}
