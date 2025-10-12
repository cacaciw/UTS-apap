package com.apap.cs.ui.midexam.controller;


// TODO silahkan tambahkan import yang diperlukan
import com.apap.cs.ui.midexam.service.CourtService;
import com.apap.cs.ui.midexam.model.CourtBranchModel;
import com.apap.cs.ui.midexam.model.CourtModel;
import com.apap.cs.ui.midexam.service.BranchService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/api")
public class ApiRestController {

    @Autowired
    BranchService branchService;

    @Autowired
    CourtService courtService;    

    public ApiRestController(BranchService branchService, CourtService courtService){
        this.branchService = branchService;
        this.courtService = courtService;
    }

    @GetMapping("/court/tersedia")
    public ResponseEntity getCourtTersedia() {
        log.info("api get court tersedia");
        List<CourtModel> listCourtTersedia = courtService.tersediaCourt();
        ResponseEntity responseEntity = ResponseEntity.ok(listCourtTersedia);// TODO: Implement this method
        return responseEntity;
    }

    @GetMapping("/statistics")
    public ResponseEntity getLocationStatistics() {
        log.info("api location statistics");
        List<CourtBranchModel> list = courtService.statistiCourtBranchModels();
        ResponseEntity responseEntity = ResponseEntity.ok(list);// TODO: Implement this method
        return responseEntity;
    }
}
