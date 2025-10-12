package com.apap.cs.ui.midexam.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "branch")
public class BranchModel implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "branch_seq")
    @SequenceGenerator(name = "branch_seq", sequenceName = "branch_seq", allocationSize = 100, initialValue = 1000)
    @Column(name = "branch_id")
    private long branchId;
    @Column(name = "nama_branch")
    private String namaBranch;
    @Column(name = "alamat")
    private String alamat;
    @Column(name = "kota")
    private String kota;
}