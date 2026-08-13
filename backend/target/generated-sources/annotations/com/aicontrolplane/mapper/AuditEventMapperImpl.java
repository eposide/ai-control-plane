package com.aicontrolplane.mapper;

import com.aicontrolplane.domain.entity.AuditEvent;
import com.aicontrolplane.dto.audit.AuditEventResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-26T15:36:32+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class AuditEventMapperImpl implements AuditEventMapper {

    @Override
    public AuditEventResponse toResponse(AuditEvent event) {
        if ( event == null ) {
            return null;
        }

        AuditEventResponse.AuditEventResponseBuilder auditEventResponse = AuditEventResponse.builder();

        auditEventResponse.id( event.getId() );
        auditEventResponse.entityType( event.getEntityType() );
        auditEventResponse.entityId( event.getEntityId() );
        auditEventResponse.action( event.getAction() );
        auditEventResponse.userId( event.getUserId() );
        auditEventResponse.oldValue( event.getOldValue() );
        auditEventResponse.newValue( event.getNewValue() );
        auditEventResponse.timestamp( event.getTimestamp() );

        return auditEventResponse.build();
    }
}
