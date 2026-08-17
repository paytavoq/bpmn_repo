package com.example.bpmnrepository.repository;

import com.example.bpmnrepository.entity.BpmnDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BpmnDocumentRepository extends JpaRepository<BpmnDocument, Long> {

    // Einfache Abfragen für Direktfilter
    List<BpmnDocument> findByAbteilungId(Long abteilungId);

    List<BpmnDocument> findBySachgebietId(Long sachgebietId);

    // Erweiterte Suche: Unterstützt Filterung nach Abteilung, Sachgebiet und Suchbegriff
    @Query("SELECT b FROM BpmnDocument b WHERE " +
            "(:abteilungId IS NULL OR b.abteilung.id = :abteilungId) AND " +
            "(:sachgebietId IS NULL OR b.sachgebiet.id = :sachgebietId) AND " +
            "(:search IS NULL OR LOWER(b.filename) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(b.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<BpmnDocument> searchDocuments(
            @Param("abteilungId") Long abteilungId,
            @Param("sachgebietId") Long sachgebietId,
            @Param("search") String search
    );
}