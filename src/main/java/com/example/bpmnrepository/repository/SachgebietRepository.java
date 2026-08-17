package com.example.bpmnrepository.repository;

import com.example.bpmnrepository.entity.Sachgebiet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SachgebietRepository extends JpaRepository<Sachgebiet, Long> {
    List<Sachgebiet> findByAbteilungId(Long abteilungId);
}