package com.example.gestionlocationimmeuble.service;

import com.example.gestionlocationimmeuble.entity.Immeuble;
import com.example.gestionlocationimmeuble.entity.UniteLocation;
import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.UniteLocRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UniteLocationService {
    private final UniteLocRepository repository;

    public UniteLocationService(UniteLocRepository repository) {
        this.repository = repository;
    }

    public Page<UniteLocation> findAll(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    public Page<UniteLocation> findByImmeuble(Immeuble immeuble, int page, int size) {
        return repository.findByImmeuble(immeuble, PageRequest.of(page, size));
    }

    public UniteLocation findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void save(UniteLocation uniteLocation) {
        repository.save(uniteLocation);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Page<UniteLocation> searchByNumero(String numero, int page, int size) {
        return repository.findByNumeroContainingIgnoreCase(numero, PageRequest.of(page, size));
    }


    public Page<UniteLocation> searchDisponibles(String keyword, int page, int size){
        return repository.searchDisponiblesByKeyword(keyword == null ? "" : keyword, PageRequest.of(page, size));
    }
    public Page<UniteLocation> findByProprietaire(Users proprietaire, int page, int size) {
        return repository.findByImmeuble_Proprietaire(proprietaire, PageRequest.of(page, size));
    }
    public List<UniteLocation> findByStatut(UniteLocation.Statut statut){ return repository.findByStatut(statut); }

    public List<UniteLocation> findAll(){ return repository.findAll(); }



}
