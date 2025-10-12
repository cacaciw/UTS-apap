package id.ac.ui.cs.eaap.lab.controller;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import id.ac.ui.cs.eaap.lab.model.FacultyCase;
import id.ac.ui.cs.eaap.lab.model.IssueModel;
import id.ac.ui.cs.eaap.lab.service.IssueService;

@Slf4j
@Controller
@RequestMapping("/report")
public class ReportController {

    //@Autowired
    IssueService issueService;

    public ReportController(IssueService issueService){
        this.issueService = issueService;
    }

    @GetMapping(value = "/active")
    public String viewActiveIssueCase(Model model) {
        List<IssueModel> activeIssues = issueService.getActiveIssues();

        model.addAttribute("issueList", activeIssues);
        return "report/report-active-issues";
    }

    @GetMapping(value = "/statistics")
    public String viewStatistics(Model model) {
        List<FacultyCase> activeFaculty = issueService.countFacultyCases();

        List<String> key = new ArrayList<>();
        List<Long> value = new ArrayList<>();

        for (FacultyCase facultyCase : activeFaculty) {
            key.add(facultyCase.getFaculty());
            value.add(facultyCase.getCases());
        }
        model.addAttribute("facultyCaseList", activeFaculty);
        model.addAttribute("key", key);
        model.addAttribute("value", value);
        return "report/report-statistics";
    }

}
