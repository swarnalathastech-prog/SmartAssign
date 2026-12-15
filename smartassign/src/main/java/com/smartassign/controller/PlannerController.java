
package com.smartassign.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PlannerController {

    @GetMapping("/planner")
    public String showPlanner() {
        return "planner";
    }
}

