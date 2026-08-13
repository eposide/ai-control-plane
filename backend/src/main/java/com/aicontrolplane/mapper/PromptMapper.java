package com.aicontrolplane.mapper;

import com.aicontrolplane.domain.entity.Prompt;
import com.aicontrolplane.dto.prompt.PromptRequest;
import com.aicontrolplane.dto.prompt.PromptResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PromptMapper {

    @Mapping(target = "createdBy", source = "createdBy.username")
    @Mapping(target = "latestVersion", ignore = true)
    PromptResponse toResponse(Prompt prompt);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Prompt toEntity(PromptRequest request);
}
