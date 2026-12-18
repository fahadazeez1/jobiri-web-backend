package com.jobiri.note;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateNoteRepository extends JpaRepository<CandidateNote, Long> {

    List<CandidateNote> findByOrderByAtDesc();
}
