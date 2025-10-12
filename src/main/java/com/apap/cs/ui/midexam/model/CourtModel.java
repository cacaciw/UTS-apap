package com.apap.cs.ui.midexam.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.io.Serializable;
//import java.sql.Date;
//import java.time.LocalDate;
//import java.time.temporal.ChronoUnit;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "court")
public class CourtModel implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "court_seq")
    @SequenceGenerator(name = "court_seq", sequenceName = "court_seq", allocationSize = 1, initialValue = 1000)
    @Column(name = "court_id")
    private long courtId;
    @Column(name = "nomor_court")
    private String nomorCourt;
    @Column(name = "harga_sewa")
    private int hargaSewa;
    @Column(name = "insiden")
    private String insiden;
    @Column(name = "status")
    private String status;
    @Column(name = "coach")
    private String coach;
   

    // Relasi dengan LokasiModel
    @ManyToOne
    @JoinColumn(name = "branch_lokasi_id", referencedColumnName = "branch_id", nullable = false)
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    BranchModel BranchModel;
}
