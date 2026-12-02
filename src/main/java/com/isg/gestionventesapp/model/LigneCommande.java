/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class LigneCommande implements Serializable {

    private int idLigne;
    private int idCommande;
    private int idProduit;
    private String reference;      // from PRODUIT (display only)
    private String designation;    // from PRODUIT (display only)
    private int quantite;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;

    public LigneCommande() { }

    public int getIdLigne() { return idLigne; }
    public void setIdLigne(int idLigne) { this.idLigne = idLigne; }
    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }
    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }

    // Calculated getters
    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(BigDecimal.valueOf(quantite)).setScale(3, RoundingMode.HALF_UP);
    }
    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(tauxTva).divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }
    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }
    private int quantiteLivree;

    public int getQuantiteLivree() { return quantiteLivree; }
    public void setQuantiteLivree(int quantiteLivree) { this.quantiteLivree = quantiteLivree; }
    public int getResteALivrer() { return quantite - quantiteLivree; }
}