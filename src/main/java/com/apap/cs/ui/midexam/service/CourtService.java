package com.apap.cs.ui.midexam.service;

import com.apap.cs.ui.midexam.model.BranchModel;
import com.apap.cs.ui.midexam.model.CourtBranchModel;
import com.apap.cs.ui.midexam.model.CourtModel;
import com.apap.cs.ui.midexam.service.BranchService;
import com.apap.cs.ui.midexam.repository.BranchRepository;
import com.apap.cs.ui.midexam.repository.CourtRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CourtService {
    @Autowired
    private CourtRepository courtRepository;

    BranchService branchService;

    public CourtService(CourtRepository courtRepository, BranchService branchService){
        this.courtRepository = courtRepository;
        this.branchService = branchService;
    }
    public List<CourtModel> findAll() {
        return courtRepository.findAll();
    }

    public List<CourtModel> findCourtWithBranch (BranchModel branch){
        List<CourtModel> courtList = new ArrayList<>();
        for (CourtModel court: courtRepository.findAll()){
            if (court.getBranchModel().equals(branch)){
                courtList.add(court);
            }
        }
        return courtList;
    }

    public CourtModel addCourt(CourtModel court) {
        return courtRepository.save(court);
    }

    public CourtModel findCourtById(Long id){
        return courtRepository.findById(id).orElse(null);
    }

    public CourtModel updateCourt(CourtModel court){
        CourtModel courtModel = courtRepository.findById(court.getCourtId()).orElse(null);
        if (courtModel != null){
            courtModel.setStatus(court.getStatus());
            courtModel.setHargaSewa(court.getHargaSewa());
            courtModel.setInsiden(court.getInsiden());
            courtModel.setCoach(court.getCoach());
            
        }
        return courtRepository.save(courtModel);
    }

    public List<CourtModel> tersediaCourt(){
        List<CourtModel> listCourt = courtRepository.findAll();
        List<CourtModel> listTersedia = new ArrayList<>();
        for (CourtModel court : listCourt){
            if(court.getStatus().equalsIgnoreCase("tersedia")){
                listTersedia.add(court);
            }
        }
        return listTersedia;
    }

    public List<CourtModel> filterStatus(String filter){
        List<CourtModel> listCourt = courtRepository.findAll();
        List<CourtModel> filtered = new ArrayList<>();
        for (CourtModel court : listCourt){
            if( court.getStatus().equalsIgnoreCase(filter)){
                filtered.add(court);
            }
        }
        return filtered;
    }

    public List<CourtBranchModel> statistiCourtBranchModels(){
        List<BranchModel> listModels = branchService.findAll();
        List<CourtBranchModel> listCourtBranch = new ArrayList<>();

        for (BranchModel branch : listModels){
            CourtBranchModel courtBranch = new CourtBranchModel();
            courtBranch.setNamaBranch(branch.getNamaBranch());
            List<CourtModel> listCourt = findCourtWithBranch(branch);
            courtBranch.setCourtDisewakan(listCourt.size());
            long totalCourt = 0;
            for ( CourtModel court : listCourt){
                long harga = court.getHargaSewa();
                totalCourt += harga;
            }
            courtBranch.setTotalUangSewa(totalCourt);
            listCourtBranch.add(courtBranch);
        }
        return listCourtBranch;
    }
}