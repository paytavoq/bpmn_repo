package com.example.bpmnrepository.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bpmn_document")
public class BpmnDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filename;

    private String description;

    private String contentType;

    // Speichert den Pfad zur Datei auf der Server-Festplatte (z.B. /var/bpmn-storage/...)
    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    // Zuordnung zu Abteilung (Optional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "abteilung_id")
    private Abteilung abteilung;

    // Zuordnung zu Sachgebiet (Optional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sachgebiet_id")
    private Sachgebiet sachgebiet;

    public BpmnDocument() {}

    @PrePersist
    protected void onCreate() {
        this.uploadedAt = LocalDateTime.now();
    }

    // Getter & Setter
    public Long getId() { return id; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }

    public Abteilung getAbteilung() { return abteilung; }
    public void setAbteilung(Abteilung abteilung) { this.abteilung = abteilung; }

    public Sachgebiet getSachgebiet() { return sachgebiet; }
    public void setSachgebiet(Sachgebiet sachgebiet) { this.sachgebiet = sachgebiet; }
}