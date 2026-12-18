package com.jobiri.content;

import com.jobiri.common.HelperService;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

@Service
@RequiredArgsConstructor
public class ContentService {

    private final StaticContentRepository contentRepository;
    private final HelperService helper;

    public Map<String, JsonNode> findAll() {
        return contentRepository.findAll().stream().collect(Collectors.toMap(StaticContent::getName, StaticContent::getContent));
    }

    public JsonNode find(String name) {
        return contentRepository.findById(name).map(StaticContent::getContent).orElseThrow(() -> helper.notFound("Missing content: " + name));
    }
}
