package com.aicontrolplane.mapper;

import com.aicontrolplane.domain.entity.Prompt;
import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.dto.prompt.PromptRequest;
import com.aicontrolplane.dto.prompt.PromptResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-26T15:36:32+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class PromptMapperImpl implements PromptMapper {

    @Override
    public PromptResponse toResponse(Prompt prompt) {
        if ( prompt == null ) {
            return null;
        }

        PromptResponse.PromptResponseBuilder promptResponse = PromptResponse.builder();

        promptResponse.createdBy( promptCreatedByUsername( prompt ) );
        promptResponse.id( prompt.getId() );
        promptResponse.key( prompt.getKey() );
        promptResponse.name( prompt.getName() );
        promptResponse.description( prompt.getDescription() );
        promptResponse.category( prompt.getCategory() );
        promptResponse.createdAt( prompt.getCreatedAt() );
        promptResponse.updatedAt( prompt.getUpdatedAt() );

        return promptResponse.build();
    }

    @Override
    public Prompt toEntity(PromptRequest request) {
        if ( request == null ) {
            return null;
        }

        Prompt.PromptBuilder prompt = Prompt.builder();

        prompt.key( request.getKey() );
        prompt.name( request.getName() );
        prompt.description( request.getDescription() );
        prompt.category( request.getCategory() );

        return prompt.build();
    }

    private String promptCreatedByUsername(Prompt prompt) {
        if ( prompt == null ) {
            return null;
        }
        User createdBy = prompt.getCreatedBy();
        if ( createdBy == null ) {
            return null;
        }
        String username = createdBy.getUsername();
        if ( username == null ) {
            return null;
        }
        return username;
    }
}
