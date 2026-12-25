package com.taskflow.backend.common;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Ces adresses sont des pages Angular : on renvoie index.html
@Controller
public class SpaController {

    @GetMapping({"/login", "/projects", "/projects/{id}", "/account"})
    public String index() {
        return "forward:/index.html";
    }
}