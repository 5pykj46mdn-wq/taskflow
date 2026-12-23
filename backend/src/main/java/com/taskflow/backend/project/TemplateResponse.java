package com.taskflow.backend.project;

import java.util.List;

public record TemplateResponse(ProjectTemplate id, String label, List<String> tasks) {

    static TemplateResponse from(ProjectTemplate template) {
        return new TemplateResponse(template, template.getLabel(), template.getTasks());
    }
}