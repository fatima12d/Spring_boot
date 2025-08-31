package com.example.gestionlocationimmeuble.repository;

import com.example.gestionlocationimmeuble.entity.Immeuble;
import com.example.gestionlocationimmeuble.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImmeubleRepository extends JpaRepository<Immeuble, Long> {
    Page<Immeuble> findAll(Pageable pageable);
    Page<Immeuble> findByProprietaire(Users proprietaire, Pageable pageable);
    List<Immeuble> findByProprietaire(Users proprietaire);
    Page<Immeuble> findByNomContainingIgnoreCase(String nom, Pageable pageable);



}
