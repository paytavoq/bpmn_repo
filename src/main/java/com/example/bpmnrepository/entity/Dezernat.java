package com.example.bpmnrepository.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dezernat")
public class Dezernat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @OneToMany(mappedBy = "dezernat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Amt> aemter = new ArrayList<>();

    public Dezernat() {}

    public Dezernat(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getter & Setter
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Amt> getAemter() { return aemter; }
    public void setAemter(List<Amt> aemter) { this.aemter = aemter; }
}