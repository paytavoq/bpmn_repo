package com.example.bpmnrepository.repository;

import com.example.bpmnrepository.entity.Abteilung;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AbteilungRepository extends JpaRepository<Abteilung, Long> {
}
