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

import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/court")
public class CourtController {

    private final CourtService courtService;
    private final ListService listService;


    CourtController(CourtService courtService, ListService listService) {
        this.courtService = courtService;
        this.listService = listService;
    }


    @GetMapping("/view-all")
    public String viewAllCourt(@RequestParam(required = false) String status,
    Model model) {

        if (status == null || status.isEmpty()){
            List<CourtModel> courtModels = courtService.findAll();
            model.addAttribute("courtList", courtModels);
            log.info("view all court");
            return "court/view-all";
        }
        
        List<CourtModel> filteredStatus = courtService.filterStatus(status);
        model.addAttribute("courtList", filteredStatus);
        model.addAttribute(status, filteredStatus);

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
        courtModel = courtService.addCourt(courtModel);
        redirectAttrs.addFlashAttribute("success",
                String.format("Court berhasil disimpan dengan id %d", courtModel.getCourtId()));
        return "redirect:/court/view-all";
    }


    @GetMapping(value = "/{id}/update")
    public String updateStatus(@PathVariable Long id, Model model) {
        CourtModel courtModel = courtService.findCourtById(id);
        model .addAttribute("courtModel", courtModel);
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
        CourtModel uptCourt = courtService.updateCourt(courtModel);
        redirectAttrs.addFlashAttribute("success",
                "Status berhasil di update");
        return "redirect:/court/view-all";
    }

    @GetMapping("/tersedia")
    public String viewCourtTersedia(Model model) {
        log.info("view court tersedia");
        List<CourtModel> listTersedia = courtService.tersediaCourt();
        model.addAttribute("courtList", listTersedia);
        return "court/view-all";
    }
}