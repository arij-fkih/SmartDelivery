package model;

public class Livreur {
    private final int id;
    private final String matricule, nom, telephone, zone;

    public Livreur(int id, String matricule, String nom, String telephone, String zone) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.telephone = telephone;
        this.zone = zone;
    }

    public int getId() { return id; }
    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getTelephone() { return telephone; }
    public String getZone() { return zone; }

    @Override
    public String toString() { return matricule + " - " + nom; }
}
