package com.apap.cs.ui.midexam.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ListService {

    public List<String> getStatusOptionsList() {
        List<String> optionList = new ArrayList<>(List.of("tersedia", "disewakan", "perbaikan"));
        return optionList;
    }

    public List<String> getKotaOptionsList() {
        List<String> optionList = new ArrayList<>(List.of("Depok", "Jakarta Selatan", "Jakarta Utara", "Bekasi", "Tangerang", "Bogor"));
        return optionList;
    }
}
