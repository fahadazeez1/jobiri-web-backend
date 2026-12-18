package com.jobiri.meeting;

import com.jobiri.common.HelperService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MeetingService {

    private static final String UPCOMING = "upcoming";
    private static final String CANCELLED = "cancelled";

    private final MeetingRepository meetingRepository;
    private final HelperService helper;

    public List<Meeting> findAll() {
        return meetingRepository.findAll();
    }

    @Transactional
    public Meeting schedule(MeetingRequest request) {
        if (meetingRepository.existsByInterviewerAndDateAndTimeAndStatusNot(request.interviewer(), request.date(), request.time(), CANCELLED)) {
            throw helper.conflict(request.interviewer() + " already has an interview at that time");
        }
        Meeting meeting = new Meeting();
        meeting.setCandidateId(request.candidateId());
        meeting.setDate(request.date());
        meeting.setTime(request.time());
        meeting.setMinutes(request.minutes());
        meeting.setRound(request.round());
        meeting.setInterviewer(request.interviewer());
        meeting.setMode(request.mode());
        meeting.setStatus(UPCOMING);
        return meetingRepository.save(meeting);
    }

    @Transactional
    public Meeting setStatus(String meetingId, String status) {
        Meeting meeting = meetingRepository.findById(meetingId).orElseThrow(() -> helper.notFound("This interview does not exist"));
        meeting.setStatus(status);
        return meeting;
    }
}
