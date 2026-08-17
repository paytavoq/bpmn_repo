package com.example.bpmnrepository.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sachgebiet")
public class Sachgebiet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "abteilung_id", nullable = false)
    private Abteilung abteilung;

    public Sachgebiet() {}

    public Sachgebiet(String name, Abteilung abteilung) {
        this.name = name;
        this.abteilung = abteilung;
    }

    // Getter & Setter
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Abteilung getAbteilung() { return abteilung; }
    public void setAbteilung(Abteilung abteilung) { this.abteilung = abteilung; }
}