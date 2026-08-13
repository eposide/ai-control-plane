package com.aicontrolplane.mapper;

import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.dto.prompt.VersionResponse;
import com.aicontrolplane.dto.prompt.VersionSummaryResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-26T15:36:32+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class VersionMapperImpl extends VersionMapper {

    @Override
    public VersionResponse toResponse(PromptVersion version) {
        if ( version == null ) {
            return null;
        }

        VersionResponse.VersionResponseBuilder versionResponse = VersionResponse.builder();

        versionResponse.createdBy( versionCreatedByUsername( version ) );
        versionResponse.variableDefinitions( jsonToMap( version.getVariableDefinitions() ) );
        versionResponse.id( version.getId() );
        versionResponse.versionNumber( version.getVersionNumber() );
        versionResponse.content( version.getContent() );
        versionResponse.status( version.getStatus() );
        versionResponse.createdAt( version.getCreatedAt() );

        return versionResponse.build();
    }

    @Override
    public VersionSummaryResponse toSummary(PromptVersion version) {
        if ( version == null ) {
            return null;
        }

        VersionSummaryResponse.VersionSummaryResponseBuilder versionSummaryResponse = VersionSummaryResponse.builder();

        versionSummaryResponse.id( version.getId() );
        versionSummaryResponse.versionNumber( version.getVersionNumber() );
        versionSummaryResponse.status( version.getStatus() );

        return versionSummaryResponse.build();
    }

    private String versionCreatedByUsername(PromptVersion promptVersion) {
        if ( promptVersion == null ) {
            return null;
        }
        User createdBy = promptVersion.getCreatedBy();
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
