package com.aicontrolplane.dto.publication;

import lombok.Data;

import java.util.Map;

@Data
public class RenderRequest {

    private Map<String, String> variables;
}
