package com.apap.cs.ui.midexam.controller;

//silahkan tambahkan import yang diperlukan atau hilangkan jika tidak diperlukan

import com.apap.cs.ui.midexam.model.BranchModel;
import com.apap.cs.ui.midexam.model.CourtModel;
import com.apap.cs.ui.midexam.service.ListService;
import com.apap.cs.ui.midexam.service.BranchService;
import com.apap.cs.ui.midexam.service.CourtService;
import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/branch")
public class BranchController {

    private final BranchService branchService;
    private final CourtService courtService;
    private final ListService listService;


    BranchController(BranchService branchService, CourtService courtService, ListService listService) {
        this.branchService = branchService;
        this.courtService =courtService;
        this.listService = listService;
    }

    @GetMapping("/view-all")
    public String viewAllPage(Model model) {
        log.info("view all courts");
        List<BranchModel> branchModels = branchService.findAll();
        model.addAttribute("branchList", branchModels);
        return "branch/view-all";
    }


    @GetMapping("/add")
    public String addFormPage(Model model) {

        BranchModel branchModel = new BranchModel();

        model.addAttribute("branchModel", branchModel);
        model.addAttribute("listService", listService);

        return "branch/form-add";
    }

    @PostMapping(value = "/add", params = {"save"})
    public String addSubmitPage(@ModelAttribute BranchModel branchModel, BindingResult result,
                                RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            redirectAttrs.addFlashAttribute("error", "The error occurred.");
            return "redirect:/branch/add";
        }
        try{
            branchModel= branchService.createBranchModel(branchModel);
        } catch (Exception e){
            redirectAttrs.addFlashAttribute("error", "The error occurred.");
            return "redirect:/branch";
        }
        
        
        redirectAttrs.addFlashAttribute("success",
                String.format("Lokasi berhasil disimpan dengan id %d", branchModel.getBranchId()));
        return "redirect:/branch/view-all";
    }


    @GetMapping("/{id}/view")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttrs) {
        BranchModel branch = branchService.findById(id);
        if (branch != null){
            List<CourtModel> courtList = courtService.findCourtWithBranch(branch);
            CourtModel courtModel = new CourtModel();
            courtModel.setBranchModel(branch);

            model.addAttribute("branchModel", branch);
            model.addAttribute("courtList", courtList);
            model.addAttribute("courtModel", courtModel);
            model.addAttribute("listService", listService);
            return "branch/detail";
        } else{
            return "redirect:/branch/view-all";
            
        }

    }

    @GetMapping("/search")
    public String searchByName(@RequestParam(name = "name") String name, Model model) {
        List<BranchModel> branchModels = branchService.searchBranchModels(name);
        model.addAttribute("branchList", branchModels);
        return "branch/view-all";
    }

}