package com.apap.cs.ui.midexam.service;


import com.apap.cs.ui.midexam.model.BranchModel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.apap.cs.ui.midexam.repository.BranchRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class BranchService {
    @Autowired
    private BranchRepository branchRepository;

    public List<BranchModel> findAll() {
        return branchRepository.findAll();
    }

    public BranchModel createBranchModel (BranchModel branch){
        return branchRepository.save(branch);
    }

    public BranchModel findById(long id){
        return branchRepository.findByBranchId(id);
    }

    public List <BranchModel> searchBranchModels (String key){
        return branchRepository.findByKotaContainingIgnoreCase(key);
    }
}
