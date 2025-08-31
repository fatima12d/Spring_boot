package com.example.gestionlocationimmeuble.controller;

import com.example.gestionlocationimmeuble.entity.Contrat;
import com.example.gestionlocationimmeuble.entity.Paiement;
import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.service.*;
import com.lowagie.text.DocumentException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@Controller
@RequestMapping("/paiements")
public class PaiementController {

    private final PaiementServie paiementService;
    private final ContratService contratService;
    private final PdfService pdfService;
    private final UserService userService;

    public PaiementController(PaiementServie paiementService, ContratService contratService, PdfService pdfService, UserService userService) {
        this.paiementService = paiementService;
        this.contratService = contratService;
        this.pdfService = pdfService;
        this.userService = userService;
    }

    @GetMapping("/contrat/{contratId}")
    public String listByContrat(@PathVariable Long contratId,
                                @RequestParam(required = false) String status, // Added this line
                                Model model) {
        Contrat contrat = contratService.get(contratId);
        if (contrat == null) {
            return "redirect:/contrats";
        }
        List<Paiement> paiements;
        if (status != null && !status.isEmpty() && !status.equalsIgnoreCase("TOUS")) {
            paiements = paiementService.byContratAndStatut(contrat, Paiement.StatutPaiement.valueOf(status.toUpperCase())); // New method
        } else {
            paiements = paiementService.byContrat(contrat);
        }
        model.addAttribute("paiements", paiements);
        model.addAttribute("contrat", contrat);
        model.addAttribute("titre", "Paiements pour le contrat #" + contrat.getId());
        model.addAttribute("fragment", "paiement/liste");
        model.addAttribute("selectedStatus", status); // Added this line to retain selected status in view
        return "layout";
    }

    @GetMapping("/{paiementId}/recu")
    public void downloadReceipt(@PathVariable Long paiementId, HttpServletResponse response) throws IOException, DocumentException {
        Paiement paiement = paiementService.findById(paiementId);
        if (paiement == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        Users locataire = paiement.getContrat().getLocataire();
        Users proprietaire = paiement.getContrat().getUniteLocation().getImmeuble().getProprietaire();

        if (utilisateurConnecte.getRole() != Users.Role.ADMIN &&
            !utilisateurConnecte.equals(locataire) &&
            !utilisateurConnecte.equals(proprietaire)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        ByteArrayOutputStream baos = pdfService.generateReceiptPdf(paiement);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=recu_paiement_" + paiementId + ".pdf");
        response.setContentLength(baos.size());

        OutputStream os = response.getOutputStream();
        baos.writeTo(os);
        os.flush();
        os.close();
    }

    @PostMapping("/{paiementId}/regler")
    public String reglerPaiement(@PathVariable Long paiementId, RedirectAttributes redirectAttributes) {
        Paiement paiement = paiementService.findById(paiementId);
        if (paiement == null) {
            redirectAttributes.addFlashAttribute("error", "Paiement non trouvé.");
            return "redirect:/contrats";
        }

        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        Users proprietaire = paiement.getContrat().getUniteLocation().getImmeuble().getProprietaire();

        // Security check: Only ADMIN or the property owner can mark as paid
        if (utilisateurConnecte.getRole() != Users.Role.ADMIN && !utilisateurConnecte.equals(proprietaire)) {
            redirectAttributes.addFlashAttribute("error", "Action non autorisée.");
            return "redirect:/paiements/contrat/" + paiement.getContrat().getId();
        }

        if (paiement.getStatut() == Paiement.StatutPaiement.EN_ATTENTE) {
            paiementService.regler(paiement);
            redirectAttributes.addFlashAttribute("success", "Paiement marqué comme payé.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Ce paiement a déjà été traité.");
        }
        return "redirect:/paiements/contrat/" + paiement.getContrat().getId();
    }
}

