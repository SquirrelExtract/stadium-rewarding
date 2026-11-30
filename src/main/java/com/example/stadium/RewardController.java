package com.example.stadium;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RewardController {

    private final RewardService service;

    public RewardController(RewardService service) {
        this.service = service;
    }

    /** The Reward button: run the process, then show the Reward Page. */
    @PostMapping("/reward")
    public String reward() {
        service.runRewardingProcess();
        return "redirect:/reward";
    }

    @GetMapping("/reward")
    public String rewardPage(Model model) {
        model.addAttribute("results", service.getResults());
        return "reward";
    }
}
