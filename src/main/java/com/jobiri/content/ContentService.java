package com.jobiri.content;

import com.jobiri.common.ConstantExtension;
import com.jobiri.common.HelperService;
import com.jobiri.job.JobLevel;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
@RequiredArgsConstructor
public class ContentService {

    private final StaticContentRepository contentRepository;
    private final HelperService helper;
    private final JsonMapper jsonMapper;

    public Map<String, JsonNode> findAll() {
        return contentRepository.findAll().stream().collect(Collectors.toMap(StaticContent::getName, this::withLevels));
    }

    public JsonNode find(String name) {
        return contentRepository.findById(name).map(this::withLevels).orElseThrow(() -> helper.notFound("Missing content: " + name));
    }

    /** Job levels come from code, because the AI's difficulty depends on them. So older databases get them too. */
    private JsonNode withLevels(StaticContent content) {
        if (!ConstantExtension.CONTENT_LOOKUPS.equals(content.getName()) || !content.getContent().isObject()) {
            return content.getContent();
        }
        ObjectNode lookups = content.getContent().deepCopy().asObject();
        lookups.set(ConstantExtension.LOOKUP_JOB_LEVEL, jsonMapper.valueToTree(Arrays.stream(JobLevel.values())
                .map(level -> Map.of("label", level.getLabel(), "value", level.getValue())).toList()));
        return lookups;
    }
}
