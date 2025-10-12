package com.apap.cs.ui.midexam.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name= "court_branch")
public class CourtBranchModel implements Serializable {
    @Column(name = "nama_branch")
    private String namaBranch;
    @Column(name = "courtDisewakan")
    private long courtDisewakan;
    @Column(name = "totalUangSewa")
    private long totalUangSewa;
    

}
