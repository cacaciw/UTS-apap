package com.apap.cs.ui.midexam.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.apap.cs.ui.midexam.service.CourtService;


@Slf4j
@Controller
@RequestMapping("/report")
public class ReportController {

    private final CourtService courtService;

    public ReportController(CourtService courtService) {
        this.courtService = courtService;
    }


    @GetMapping(value = "/statistics")
    public String viewStatistics(Model model) {
        //model.addAttribute("display", courtService.statistiCourtBranchModels());
        return "report/report-statistics";
    }

}
