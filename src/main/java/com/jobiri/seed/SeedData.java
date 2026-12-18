package com.jobiri.seed;

import com.jobiri.activity.Activity;
import com.jobiri.candidate.Candidate;
import com.jobiri.conversation.Conversation;
import com.jobiri.job.Job;
import com.jobiri.job.JobSetup;
import com.jobiri.meeting.Meeting;
import com.jobiri.note.CandidateNote;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;

public record SeedData(
        LocalDate exportedOn, List<Job> jobs, List<JobSetup> setups, List<Candidate> candidates, List<Activity> activities,
        List<Conversation> conversations, List<Meeting> meetings, List<CandidateNote> notes, Map<String, JsonNode> content) {
}
