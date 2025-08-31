package com.example.gestionlocationimmeuble.repository;

import com.example.gestionlocationimmeuble.entity.Contrat;
import com.example.gestionlocationimmeuble.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findByLocataire(Users locataire);
    Page<Contrat> findByLocataire(Users locataire, Pageable pageable);

    @Query("SELECT c FROM Contrat c LEFT JOIN FETCH c.locataire LEFT JOIN FETCH c.uniteLocation ul LEFT JOIN FETCH ul.immeuble WHERE c.id = :id")
    Optional<Contrat> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT c FROM Contrat c WHERE c.dateFin IS NULL OR c.dateFin >= CURRENT_DATE")
    List<Contrat> findActifs();

}
