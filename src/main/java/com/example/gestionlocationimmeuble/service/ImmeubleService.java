package com.example.gestionlocationimmeuble.service;

import com.example.gestionlocationimmeuble.entity.Immeuble;
import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.ImmeubleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ImmeubleService {
    private final ImmeubleRepository repository;
    public ImmeubleService(ImmeubleRepository repo){
        this.repository = repo;
    }
    public Page<Immeuble> findAll(int page, int size){ return repository.findAll(PageRequest.of(page, size)); }
    public Immeuble findById(Long id){ return repository.findById(id).orElse(null); }
    public Immeuble save(Immeuble i){ return repository.save(i); }
    public void delete(Long id){ repository.deleteById(id); }
    public Page<Immeuble> getImmeublesByProprietaire(Users proprietaire, int page, int size) {
        return repository.findByProprietaire(proprietaire, PageRequest.of(page, size));
    }
    public List<Immeuble> findByProprietaire(Users proprietaire) {
        return repository.findByProprietaire(proprietaire);
    }

    public List<Immeuble> findAll(){ return repository.findAll(); }



}
