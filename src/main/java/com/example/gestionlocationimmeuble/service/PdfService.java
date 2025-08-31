package com.example.gestionlocationimmeuble.service;

import com.example.gestionlocationimmeuble.entity.Paiement;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    public ByteArrayOutputStream generateReceiptPdf(Paiement paiement) throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);

        document.open();

        // Title
        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, Color.BLUE);
        Paragraph title = new Paragraph("Reçu de Paiement de Loyer", titleFont);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph("\n"));

        // Details
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        document.add(new Paragraph("Date d'échéance: " + (paiement.getDateEcheance() != null ? paiement.getDateEcheance().format(formatter) : "N/A")));
        document.add(new Paragraph("Date du versement: " + (paiement.getDateVersement() != null ? paiement.getDateVersement().format(formatter) : "N/A")));
        document.add(new Paragraph("Montant payé: " + paiement.getMontant() + " FCFA"));
        document.add(new Paragraph("Statut: " + paiement.getStatut()));
        document.add(new Paragraph("\n"));

        // Contract Info
        document.add(new Paragraph("--- Informations du Contrat ---"));
        document.add(new Paragraph("Contrat ID: " + paiement.getContrat().getId()));
        document.add(new Paragraph("Locataire: " + paiement.getContrat().getLocataire().getPrenom() + " " + paiement.getContrat().getLocataire().getNom()));
        document.add(new Paragraph("Unité de location: " + paiement.getContrat().getUniteLocation().getNumero()));
        document.add(new Paragraph("Immeuble: " + paiement.getContrat().getUniteLocation().getImmeuble().getNom()));
        document.add(new Paragraph("\n"));

        // Footer
        document.add(new Paragraph("Merci pour votre paiement."));

        document.close();
        return out;
    }
}
