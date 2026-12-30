package model;

import java.time.LocalDateTime;

public class HistoriqueStatut {
    private final StatutLivraison statut;
    private final LocalDateTime date;

    public HistoriqueStatut(StatutLivraison statut, LocalDateTime date) {
        this.statut = statut;
        this.date = date;
    }

    public StatutLivraison getStatut() { return statut; }
    public LocalDateTime getDate() { return date; }
}
