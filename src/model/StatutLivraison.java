package model;

public enum StatutLivraison {
    EN_ATTENTE("En attente"), EN_COURS("En cours"), LIVREE("Livrée"), ECHOUEE("Échouée");

    private final String libelle;

    StatutLivraison(String libelle) { this.libelle = libelle; }

    // EN_ATTENTE -> EN_COURS -> LIVREE ou ECHOUEE
    public boolean peutPasserA(StatutLivraison suivant) {
        if (this == EN_ATTENTE) return suivant == EN_COURS;
        if (this == EN_COURS) return suivant == LIVREE || suivant == ECHOUEE;
        return false;
    }

    @Override
    public String toString() { return libelle; }
}
