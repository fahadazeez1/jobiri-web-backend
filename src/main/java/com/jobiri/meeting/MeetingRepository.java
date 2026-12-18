package com.jobiri.meeting;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRepository extends JpaRepository<Meeting, String> {

    boolean existsByInterviewerAndDateAndTimeAndStatusNot(String interviewer, LocalDate date, String time, String status);
}
