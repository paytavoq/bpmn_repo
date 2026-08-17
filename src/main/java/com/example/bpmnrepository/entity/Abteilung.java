package com.example.bpmnrepository.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "abteilung")
public class Abteilung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "amt_id", nullable = false)
    private Amt amt;

    @OneToMany(mappedBy = "abteilung", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sachgebiet> sachgebiete = new ArrayList<>();

    public Abteilung() {}

    public Abteilung(String name, Amt amt) {
        this.name = name;
        this.amt = amt;
    }

    // Getter & Setter
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Amt getAmt() { return amt; }
    public void setAmt(Amt amt) { this.amt = amt; }
    public List<Sachgebiet> getSachgebiete() { return sachgebiete; }
    public void setSachgebiete(List<Sachgebiet> sachgebiete) { this.sachgebiete = sachgebiete; }
}