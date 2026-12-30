package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Colis {
    private int id;
    private String reference;
    private BigDecimal poids;
    private String destination;
    private LocalDate dateExpedition;
    private int clientId;
    private String clientNom; // rempli par la jointure

    public Colis(int id, String reference, BigDecimal poids, String destination,
                 LocalDate dateExpedition, int clientId, String clientNom) {
        this.id = id;
        this.reference = reference;
        this.poids = poids;
        this.destination = destination;
        this.dateExpedition = dateExpedition;
        this.clientId = clientId;
        this.clientNom = clientNom;
    }

    public int getId() { return id; }
    public String getReference() { return reference; }
    public BigDecimal getPoids() { return poids; }
    public String getDestination() { return destination; }
    public LocalDate getDateExpedition() { return dateExpedition; }
    public int getClientId() { return clientId; }
    public String getClientNom() { return clientNom; }
}
