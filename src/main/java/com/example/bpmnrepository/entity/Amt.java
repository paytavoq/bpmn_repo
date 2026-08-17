package com.example.bpmnrepository.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "amt")
public class Amt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dezernat_id", nullable = false)
    private Dezernat dezernat;

    @OneToMany(mappedBy = "amt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Abteilung> abteilungen = new ArrayList<>();

    public Amt() {}

    public Amt(String name, Dezernat dezernat) {
        this.name = name;
        this.dezernat = dezernat;
    }

    // Getter & Setter
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Dezernat getDezernat() { return dezernat; }
    public void setDezernat(Dezernat dezernat) { this.dezernat = dezernat; }
    public List<Abteilung> getAbteilungen() { return abteilungen; }
    public void setAbteilungen(List<Abteilung> abteilungen) { this.abteilungen = abteilungen; }
}