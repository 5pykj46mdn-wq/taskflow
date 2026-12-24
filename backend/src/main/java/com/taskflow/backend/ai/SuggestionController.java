package com.taskflow.backend.ai;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class SuggestionController {

    private final GeminiService gemini;

    public SuggestionController(GeminiService gemini) {
        this.gemini = gemini;
    }

    @PostMapping("/suggestions")
    public List<String> suggest(@Valid @RequestBody SuggestionRequest request) {
        return gemini.suggestTasks(request.goal());
    }
}