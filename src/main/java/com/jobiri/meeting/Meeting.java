package com.jobiri.meeting;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

/** An interview with a person from the team. time is HH:mm. status is upcoming, done or cancelled. */
@Getter
@Setter
@Entity
@Table(name = "meeting")
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String candidateId;
    @Column(name = "meeting_date")
    private LocalDate date;
    @Column(name = "meeting_time", length = 5)
    private String time;
    private int minutes;
    @Column(name = "round_name")
    private String round;
    private String interviewer;
    @Column(name = "meeting_mode")
    private String mode;
    @Column(length = 20)
    private String status;
}
