package com.apap.cs.ui.midexam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.apap.cs.ui.midexam.model.BranchModel;

@Repository
public interface BranchRepository extends JpaRepository<BranchModel, Long> {
    BranchModel findById(long id);
    List<BranchModel> findByNamaBranchContainingIgnoreCase(String searchBranch);
}