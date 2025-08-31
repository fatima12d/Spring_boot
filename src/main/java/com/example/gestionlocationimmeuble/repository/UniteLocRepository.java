package com.example.gestionlocationimmeuble.repository;

import com.example.gestionlocationimmeuble.entity.Immeuble;
import com.example.gestionlocationimmeuble.entity.UniteLocation;
import com.example.gestionlocationimmeuble.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UniteLocRepository extends JpaRepository<UniteLocation,Long> {
    Page<UniteLocation> findByImmeuble(Immeuble immeuble, Pageable pageable);
    Page<UniteLocation> findByNumeroContainingIgnoreCase(String numero, Pageable pageable);
    List<UniteLocation> findByStatut(UniteLocation.Statut statut);
    Page<UniteLocation> findByImmeuble_Proprietaire(Users proprietaire, Pageable pageable);

    @Query("SELECT u FROM UniteLocation u WHERE u.statut = com.example.gestionlocationimmeuble.entity.UniteLocation.Statut.DISPONIBLE " +
            "AND (LOWER(u.immeuble.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.immeuble.adresse) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.numero) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR str(u.nombrePieces) LIKE CONCAT('%', :keyword, '%'))")
    Page<UniteLocation> searchDisponiblesByKeyword(@Param("keyword") String keyword, Pageable pageable);



}
