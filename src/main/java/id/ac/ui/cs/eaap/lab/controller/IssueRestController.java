package id.ac.ui.cs.eaap.lab.controller;


import id.ac.ui.cs.eaap.lab.model.FacultyCase;
import id.ac.ui.cs.eaap.lab.service.IssueService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(value = "/api/lapor")
public class IssueRestController {

    //@Autowired
    IssueService issueService;

    public IssueRestController(IssueService issueService){
        this.issueService = issueService;
    }

    @GetMapping("/active")
    public ResponseEntity getActiveIssues() {
        log.info("api get active issues");
        // udah
        var activeIssues = issueService.getActiveIssues();
        return ResponseEntity.ok(activeIssues);
    }

    @GetMapping("/statistics")
    public ResponseEntity getStatisticsIssues() {
        log.info("api statistics");
        // udah
        List<FacultyCase> statistics = issueService.countFacultyCases();
        return ResponseEntity.ok(statistics);
    }
}
