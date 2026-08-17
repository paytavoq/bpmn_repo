package com.example.bpmnrepository.service;

import com.example.bpmnrepository.entity.Abteilung;
import com.example.bpmnrepository.entity.BpmnDocument;
import com.example.bpmnrepository.entity.Sachgebiet;
import com.example.bpmnrepository.repository.AbteilungRepository;
import com.example.bpmnrepository.repository.BpmnDocumentRepository;
import com.example.bpmnrepository.repository.SachgebietRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class BpmnService {

    private final BpmnDocumentRepository documentRepository;
    private final AbteilungRepository abteilungRepository;
    private final SachgebietRepository sachgebietRepository;

    // Speicherpfad auf dem Server (wird aus application.properties gelesen oder nutzt Standard /var/bpmn-storage)
    @Value("${bpmn.storage.location:/var/bpmn-storage}")
    private String storageLocation;

    public BpmnService(BpmnDocumentRepository documentRepository,
                       AbteilungRepository abteilungRepository,
                       SachgebietRepository sachgebietRepository) {
        this.documentRepository = documentRepository;
        this.abteilungRepository = abteilungRepository;
        this.sachgebietRepository = sachgebietRepository;
    }

    public List<BpmnDocument> search(Long abteilungId, Long sachgebietId, String query) {
        String searchParam = (query != null && query.isBlank()) ? null : query;
        return documentRepository.searchDocuments(abteilungId, sachgebietId, searchParam);
    }

    public void saveFiles(Long abteilungId, Long sachgebietId, MultipartFile[] files, String description) throws IOException {
        Abteilung abteilung = null;
        Sachgebiet sachgebiet = null;

        if (sachgebietId != null) {
            sachgebiet = sachgebietRepository.findById(sachgebietId)
                    .orElseThrow(() -> new IllegalArgumentException("Sachgebiet nicht gefunden: " + sachgebietId));
            abteilung = sachgebiet.getAbteilung();
        } else if (abteilungId != null) {
            abteilung = abteilungRepository.findById(abteilungId)
                    .orElseThrow(() -> new IllegalArgumentException("Abteilung nicht gefunden: " + abteilungId));
        }

        // Zielordner im Dateisystem vorbereiten
        Path uploadPath = Paths.get(storageLocation);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                String originalFilename = file.getOriginalFilename();

                // Einzigartigen Dateinamen generieren, um Überschreiben bei gleichen Namen zu verhindern
                String uniqueFilename = UUID.randomUUID().toString() + "_" + originalFilename;
                Path destinationFile = uploadPath.resolve(uniqueFilename).normalize().toAbsolutePath();

                // Datei auf die Festplatte schreiben
                Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

                // Entity für PostgreSQL erstellen
                BpmnDocument doc = new BpmnDocument();
                doc.setFilename(originalFilename);
                doc.setFilePath(destinationFile.toString());
                doc.setContentType(file.getContentType());
                doc.setDescription(description);
                doc.setAbteilung(abteilung);
                doc.setSachgebiet(sachgebiet);

                documentRepository.save(doc);
            }
        }
    }

    public void deleteDocument(Long id) {
        BpmnDocument doc = getDocument(id);

        // 1. Datei von der Festplatte löschen
        try {
            Path path = Paths.get(doc.getFilePath());
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // Loggen oder Fehler behandeln (Eintrag in DB wird trotzdem gelöscht)
            System.err.println("Fehler beim Löschen der Datei im Dateisystem: " + e.getMessage());
        }

        // 2. Datenbank-Eintrag löschen
        documentRepository.deleteById(id);
    }

    public BpmnDocument getDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dokument nicht gefunden mit ID: " + id));
    }
}