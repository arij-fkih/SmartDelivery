package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Livraison {
    private final int id;
    private final String reference, livreur;
    private final LocalDate datePrevue;
    private final LocalDateTime dateLivraison;
    private final StatutLivraison statut;

    public Livraison(int id, String reference, String livreur, LocalDate datePrevue,
                     LocalDateTime dateLivraison, StatutLivraison statut) {
        this.id = id;
        this.reference = reference;
        this.livreur = livreur;
        this.datePrevue = datePrevue;
        this.dateLivraison = dateLivraison;
        this.statut = statut;
    }

    public int getId() { return id; }
    public String getReference() { return reference; }
    public String getLivreur() { return livreur; }
    public LocalDate getDatePrevue() { return datePrevue; }
    public LocalDateTime getDateLivraison() { return dateLivraison; }
    public StatutLivraison getStatut() { return statut; }
}
