package com.example.gestionlocationimmeuble.controller;

import com.example.gestionlocationimmeuble.entity.Immeuble;
import com.example.gestionlocationimmeuble.entity.UniteLocation;
import com.example.gestionlocationimmeuble.service.ImmeubleService;
import com.example.gestionlocationimmeuble.service.UniteLocationService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;

@Controller
public class OffreController {
    private final UniteLocationService service;
    private final ImmeubleService immeubleService;

    public OffreController(UniteLocationService service, ImmeubleService immeubleService) {
        this.service = service;
        this.immeubleService = immeubleService;
    }

    @GetMapping("/offres")
    public String offres(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(defaultValue = "") String keyword,
                         Model m){
        Page<UniteLocation> p = service.searchDisponibles(keyword, page, size);
        m.addAttribute("page", p);
        m.addAttribute("keyword", keyword);
        m.addAttribute("fragment", "offre/liste");
        m.addAttribute("titre", "Offres de location");
        return "layout";
    }
}
