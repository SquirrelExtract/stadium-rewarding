package com.example.stadium;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PreferenceController {

    private final PreferenceService service;

    public PreferenceController(PreferenceService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String preference(Model model) {
        model.addAttribute("summary", service.getSummary());
        return "preference";
    }
}
