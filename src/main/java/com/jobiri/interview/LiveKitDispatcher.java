package com.jobiri.interview;

import com.jobiri.common.ConstantExtension;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Sends our agent to a room where nobody is waiting yet. For video, the candidate's token does this. */
@Component
public class LiveKitDispatcher {

    private static final Duration LIMIT = Duration.ofSeconds(10);

    private final LiveKitProperties properties;
    private final LiveKitTokenService tokenService;
    private final RestClient restClient;

    public LiveKitDispatcher(LiveKitProperties properties, LiveKitTokenService tokenService) {
        this.properties = properties;
        this.tokenService = tokenService;
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(LIMIT).build());
        requests.setReadTimeout(LIMIT);
        this.restClient = RestClient.builder().requestFactory(requests).build();
    }

    public void sendAgent(String interviewId) {
        // The same server answers wss:// for calls and https:// for requests.
        String url = properties.url().replaceFirst("^ws", "http").replaceFirst("/+$", "");
        restClient.post().uri(url + "/twirp/livekit.AgentDispatchService/CreateDispatch")
                .headers(headers -> headers.setBearerAuth(tokenService.createAdminToken(interviewId)))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("room", interviewId, "agent_name", ConstantExtension.AGENT_NAME, "metadata", interviewId))
                .retrieve().toBodilessEntity();
    }
}
