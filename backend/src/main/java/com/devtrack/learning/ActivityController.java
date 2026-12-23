package com.devtrack.learning;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/activity")
public class ActivityController {

    private final LearningService service;

    public ActivityController(LearningService service) {
        this.service = service;
    }

    @GetMapping
    List<DayActivityResponse> activity(@RequestParam(defaultValue = "14") int days) {
        return service.activity(days);
    }
}