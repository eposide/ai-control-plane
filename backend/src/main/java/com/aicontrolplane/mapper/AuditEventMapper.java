package com.aicontrolplane.mapper;

import com.aicontrolplane.domain.entity.AuditEvent;
import com.aicontrolplane.dto.audit.AuditEventResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditEventMapper {

    AuditEventResponse toResponse(AuditEvent event);
}
