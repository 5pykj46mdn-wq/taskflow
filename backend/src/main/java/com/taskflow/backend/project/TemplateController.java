package com.taskflow.backend.project;

import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {

    @GetMapping
    public List<TemplateResponse> findAll() {
        return Arrays.stream(ProjectTemplate.values())
                .map(TemplateResponse::from)
                .toList();
    }
}