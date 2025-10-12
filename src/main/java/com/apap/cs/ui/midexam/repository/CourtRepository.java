package com.apap.cs.ui.midexam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.apap.cs.ui.midexam.model.CourtModel;

@Repository
public interface CourtRepository extends JpaRepository<CourtModel, Long> {

}