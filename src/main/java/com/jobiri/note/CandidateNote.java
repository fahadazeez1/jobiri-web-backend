package com.jobiri.note;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "candidate_note", indexes = @Index(columnList = "candidate_id"))
public class CandidateNote {

    @Id
    @JsonIgnore
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "candidate_id", length = 120, nullable = false)
    private String candidateId;
    private String author;
    @Column(name = "body", columnDefinition = "text")
    private String text;
    @Column(name = "created_at")
    private Instant at;
}
