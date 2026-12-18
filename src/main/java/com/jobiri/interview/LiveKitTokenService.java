package com.jobiri.interview;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.jobiri.candidate.Candidate;
import com.jobiri.common.ConstantExtension;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** A LiveKit token is a signed JWT. It lets one person into one room, and asks LiveKit to send our agent there. */
@Service
@RequiredArgsConstructor
public class LiveKitTokenService {

    private static final Duration LIFETIME = Duration.ofHours(1);
    private static final Duration ADMIN_LIFETIME = Duration.ofMinutes(1);

    private final LiveKitProperties properties;

    public void checkReady() {
        if (properties.missing()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The interview is not set up yet. Add the LiveKit keys to the .env file and restart the backend.");
        }
    }

    public InterviewAccess createAccess(InterviewSession session, Candidate candidate) {
        checkReady();
        Instant now = Instant.now();
        Map<String, Object> grant = Map.of(
                "room", session.getId(), "roomJoin", true, "canPublish", true, "canSubscribe", true, "canPublishData", true);
        Map<String, Object> agent = Map.of("agentName", ConstantExtension.AGENT_NAME, "metadata", session.getId());
        String token = JWT.create()
                .withIssuer(properties.apiKey())
                .withSubject("candidate-" + candidate.getId())
                .withNotBefore(now.minusSeconds(10))
                .withExpiresAt(now.plus(LIFETIME))
                .withClaim("name", candidate.getName())
                .withClaim("video", grant)
                .withClaim("roomConfig", Map.of("agents", List.of(agent)))
                .sign(Algorithm.HMAC256(properties.apiSecret()));
        return new InterviewAccess(session.getId(), properties.url(), token);
    }

    /** For our own requests to LiveKit. It never leaves the backend. */
    public String createAdminToken(String room) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(properties.apiKey())
                .withNotBefore(now.minusSeconds(10))
                .withExpiresAt(now.plus(ADMIN_LIFETIME))
                .withClaim("video", Map.of("room", room, "roomAdmin", true))
                .sign(Algorithm.HMAC256(properties.apiSecret()));
    }
}
