package com.jobiri.content;

import com.jobiri.common.ConstantExtension;
import com.jobiri.common.HelperService;
import com.jobiri.job.IntegrityCheck;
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
        return contentRepository.findAll().stream().collect(Collectors.toMap(StaticContent::getName, this::withCodeLookups));
    }

    public JsonNode find(String name) {
        return contentRepository.findById(name).map(this::withCodeLookups).orElseThrow(() -> helper.notFound("Missing content: " + name));
    }

    /** Job levels and cheating checks come from code, because the code depends on them. So older databases get them too. */
    private JsonNode withCodeLookups(StaticContent content) {
        if (!ConstantExtension.CONTENT_LOOKUPS.equals(content.getName()) || !content.getContent().isObject()) {
            return content.getContent();
        }
        ObjectNode lookups = content.getContent().deepCopy().asObject();
        lookups.set(ConstantExtension.LOOKUP_JOB_LEVEL, jsonMapper.valueToTree(Arrays.stream(JobLevel.values())
                .map(level -> Map.of("label", level.getLabel(), "value", level.getValue())).toList()));
        lookups.set(ConstantExtension.LOOKUP_INTEGRITY_CHECK, jsonMapper.valueToTree(Arrays.stream(IntegrityCheck.values())
                .map(check -> Map.of("label", check.getLabel(), "value", check.getValue())).toList()));
        return lookups;
    }
}
