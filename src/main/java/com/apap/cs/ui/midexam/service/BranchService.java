package com.apap.cs.ui.midexam.service;


import com.apap.cs.ui.midexam.model.BranchModel;
import com.apap.cs.ui.midexam.model.CourtModel;
import com.apap.cs.ui.midexam.repository.BranchRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BranchService {

    // @Autowired
    BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository){
        this.branchRepository = branchRepository;
    }


    public List<BranchModel> findAll() {
        return branchRepository.findAll();
    }

    public BranchModel findById(long id) {
        return branchRepository.findById(id);
    }

    public BranchModel addBranch(BranchModel branch) {
        return branchRepository.save(branch);
    }

    public List<BranchModel> searchBranch(String status) {
        List<BranchModel> result = branchRepository.findByNamaBranchContainingIgnoreCase(status);
        return result;
    }

    
}