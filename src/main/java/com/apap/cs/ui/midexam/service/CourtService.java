package com.apap.cs.ui.midexam.service;

import com.apap.cs.ui.midexam.model.BranchModel;
import com.apap.cs.ui.midexam.model.CourtBranch;
import com.apap.cs.ui.midexam.model.CourtModel;
import com.apap.cs.ui.midexam.repository.BranchRepository;
import com.apap.cs.ui.midexam.repository.CourtRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CourtService {

    // @Autowired
    CourtRepository courtRepository;
    
    // @Autowired
    BranchService branchService;

    public CourtService(CourtRepository courtRepository, BranchService branchService){
        this.courtRepository = courtRepository;
        this.branchService = branchService;
    }

    public List<CourtModel> findAll() {
        return courtRepository.findAll();
    }

    public List<CourtModel> getCourtsByBranch(BranchModel branch) {
        List<CourtModel> result = new ArrayList<>();
        for (CourtModel court : courtRepository.findAll()) {
            if (court.getBranchModel().equals(branch)) {
                result.add(court);
            }
        }
        return result;
    }
    public CourtModel findById(long id) {
        return courtRepository.findById(id).orElse(null);
    }
    
    public CourtModel addCourt(CourtModel court) {
        return courtRepository.save(court);
    }

    public List<CourtModel> findByStatus(String status) {
        List<CourtModel> result = new ArrayList<>();
        for (CourtModel court : courtRepository.findAll()) {
            if (court.getStatus().equalsIgnoreCase(status)) {
                result.add(court);
            }
        }
        return result;
    }

    public List<CourtBranch> getStatistics(){
        List<BranchModel> branchList = branchService.findAll();

        List<CourtBranch> courtBranchList = new ArrayList<>();

         for (BranchModel branch : branchList){
            CourtBranch courtBranch = new CourtBranch();
            courtBranch.setNamaBranch(branch.getNamaBranch());

            long totalHarga = 0;
            List<CourtModel> courtInBranch = getCourtsByBranch(branch);

            for (CourtModel court : courtInBranch){
                if (court.getStatus().equals("disewakan")) {
                    totalHarga += court.getHargaSewa();
                }
            }

            courtBranch.setTotalUangSewa(totalHarga);
            courtBranch.setCourtDisewakan(countCourtDisewakan(branch));

            courtBranchList.add(courtBranch);
        }

        return courtBranchList;
    }

    public long countCourtDisewakan(BranchModel branch) {
        List<CourtModel> courtInBranch = getCourtsByBranch(branch);

        long count = 0;

        for (CourtModel court : courtInBranch) {
            if (court.getStatus().equals("disewakan")) {
                count++;
            }
        }
        return count;
    }
    
}