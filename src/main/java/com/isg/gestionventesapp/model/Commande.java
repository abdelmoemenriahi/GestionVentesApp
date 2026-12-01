/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Commande implements Serializable {

    private int idCommande;
    private String numero;
    private LocalDate dateCommande;
    private String statut;
    private int idClient;
    private String clientNom;      // from CLIENT (display only)
    private int idUtilisateur;
    private List<LigneCommande> lignes = new ArrayList<>();

    public Commande() { }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public List<LigneCommande> getLignes() { return lignes; }
    public void setLignes(List<LigneCommande> lignes) { this.lignes = lignes; }

    // Totals computed from the lines
    public BigDecimal getTotalHt() {
        BigDecimal t = BigDecimal.ZERO;
        for (LigneCommande l : lignes) t = t.add(l.getMontantHt());
        return t;
    }
    public BigDecimal getTotalTva() {
        BigDecimal t = BigDecimal.ZERO;
        for (LigneCommande l : lignes) t = t.add(l.getMontantTva());
        return t;
    }
    public BigDecimal getTotalTtc() {
        return getTotalHt().add(getTotalTva());
    }
}
