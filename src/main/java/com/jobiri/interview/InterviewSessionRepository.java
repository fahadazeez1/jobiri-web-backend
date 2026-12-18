package com.jobiri.interview;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, String> {

    long countByCandidateIdAndPhoneCallAndStatusIn(String candidateId, boolean phoneCall, Collection<InterviewStatus> statuses);

    List<InterviewSession> findByCandidateId(String candidateId);

    Optional<InterviewSession> findFirstByCandidateIdAndPhoneCallTrueOrderByCreatedAtDesc(String candidateId);

    List<InterviewSession> findByCandidateIdAndPhoneCallTrueOrderByCreatedAtDesc(String candidateId);

    List<InterviewSession> findByRetryAtLessThanEqual(Instant now);

    @Modifying
    @Query(value = """
            UPDATE interview_session
            SET retry_at = NULL
            WHERE candidate_id = :candidateId AND retry_at IS NOT NULL
            """, nativeQuery = true)
    void stopRetries(String candidateId);

    /** Adds in the database, so two events at the same moment are both counted. */
    @Modifying
    @Query(value = """
            UPDATE interview_session
            SET left_window_count = left_window_count + :leftWindow,
                no_face_count = no_face_count + :noFace,
                many_faces_count = many_faces_count + :manyFaces,
                face_check_count = face_check_count + :faceCheck
            WHERE id = :sessionId AND status IN ('WAITING', 'LIVE')
            """, nativeQuery = true)
    void addEvent(String sessionId, int leftWindow, int noFace, int manyFaces, int faceCheck);

    /** The limit stops a broken browser from filling the row. */
    @Modifying
    @Query(value = """
            UPDATE interview_session
            SET moments = JSON_ARRAY_APPEND(IF(COALESCE(JSON_TYPE(moments), 'NULL') = 'ARRAY', moments, JSON_ARRAY()), '$', JSON_OBJECT('type', :type, 'at', :at))
            WHERE id = :sessionId AND status IN ('WAITING', 'LIVE') AND COALESCE(JSON_LENGTH(moments), 0) < 300
            """, nativeQuery = true)
    void addMoment(String sessionId, String type, int at);
}
