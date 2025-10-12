package com.apap.cs.ui.midexam.repository;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.apap.cs.ui.midexam.model.BranchModel;
import com.apap.cs.ui.midexam.model.CourtModel;

import java.util.UUID;
import java.util.List;
import java.util.Optional;


public interface CourtRepository extends JpaRepository<CourtModel, Long> {
    //CourtModel findByBranchId(long );
}