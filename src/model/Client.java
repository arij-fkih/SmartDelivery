package model;

public class Client {
    private int id;
    private String nom;
    private String prenom;
    private String telephone;
    private String adresse;

    public Client(int id, String nom, String prenom, String telephone, String adresse) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }

    @Override
    public String toString() { return nom + " " + prenom; }
}
