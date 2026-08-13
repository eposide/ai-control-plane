package com.aicontrolplane.mapper;

import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.dto.prompt.VersionResponse;
import com.aicontrolplane.dto.prompt.VersionSummaryResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.Map;

@Mapper(componentModel = "spring")
public abstract class VersionMapper {

    @Autowired
    protected ObjectMapper objectMapper;

    @Mapping(target = "createdBy", source = "createdBy.username")
    @Mapping(target = "variableDefinitions", source = "variableDefinitions", qualifiedByName = "jsonToMap")
    public abstract VersionResponse toResponse(PromptVersion version);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "versionNumber", source = "versionNumber")
    @Mapping(target = "status", source = "status")
    public abstract VersionSummaryResponse toSummary(PromptVersion version);

    @Named("jsonToMap")
    protected Map<String, String> jsonToMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
}
