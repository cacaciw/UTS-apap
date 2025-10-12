package com.apap.cs.ui.midexam.controller;

import com.apap.cs.ui.midexam.model.BranchModel;
import com.apap.cs.ui.midexam.model.CourtModel;
import com.apap.cs.ui.midexam.service.CourtService;
import com.apap.cs.ui.midexam.service.ListService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/court")
public class CourtController {

    // @Autowired
    ListService listService;

    // @Autowired
    CourtService courtService;

    public CourtController(CourtService courtService, ListService listService){
        this.courtService = courtService;
        this.listService = listService;
    }


    @GetMapping("/view-all")
    public String viewAllCourt(@RequestParam(required = false) String status,
    Model model) {
        //udh
        if (status == null || status.isEmpty()) {
            List<CourtModel> courtModels = courtService.findAll();
            model.addAttribute("courtList", courtModels);
            model.addAttribute("selectedStatus", "");
            log.info("view all court");
            return "court/view-all";
        }   
        List<CourtModel> courtModels = courtService.findByStatus(status);
        model.addAttribute("courtList", courtModels);
        model.addAttribute("selectedStatus", status);
        log.info("view all court");
        return "court/view-all";
    }


    @PostMapping(value = "/add", params = {"save"})
    public String addCourtSubmitPage(@ModelAttribute CourtModel courtModel, BindingResult result,
                                     RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            redirectAttrs.addFlashAttribute("error", "The error occurred.");
            return "redirect:/court/view-all";
        }
        //ez
        courtService.addCourt(courtModel);
        redirectAttrs.addFlashAttribute("success",
                String.format("Court berhasil disimpan dengan id %d", courtModel.getCourtId()));
        return "redirect:/court/view-all";
    }


    @GetMapping(value = "/{id}/update")
    public String updateStatus(@PathVariable Long id, Model model) {
        //kelar
        CourtModel courtModel = courtService.findById(id);
        model.addAttribute("courtModel", courtModel);
        
        model.addAttribute("listService", listService);
        return "court/form-update";
    }

    @PostMapping(value = "/update", params = {"save"})
    public String updateStatus(@ModelAttribute CourtModel courtModel, BindingResult result,
                               RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            redirectAttrs.addFlashAttribute("error", "The error occurred.");
            return "redirect:/court/view-all";
        }
        //hmm
        CourtModel existingCourt = courtService.findById(courtModel.getCourtId());
        if (existingCourt != null) {
            existingCourt.setStatus(courtModel.getStatus());
            existingCourt.setHargaSewa(courtModel.getHargaSewa());
            existingCourt.setInsiden(courtModel.getInsiden());
            // existingCourt.setCourtType(courtModel.getCourtType());
            existingCourt.setCoach(courtModel.getCoach());
            courtService.addCourt(existingCourt);
        }

        redirectAttrs.addFlashAttribute("success",
                "Status berhasil di update");
        return "redirect:/court/view-all";
    }

    @GetMapping("/tersedia")
    public String viewCourtTersedia(Model model) {
        log.info("view court tersedia");
        //okeh 
        List<CourtModel> availableCourts = new ArrayList<>();
        List<CourtModel> allCourts = courtService.findAll();

        for (CourtModel court : allCourts) {
            if (court.getStatus().equalsIgnoreCase("tersedia")) {
                availableCourts.add(court);
            }
        }
        model.addAttribute("courtList", availableCourts);

        return "court/view-all";
    }
}