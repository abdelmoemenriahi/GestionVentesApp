/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Produit implements Serializable {

    private int idProduit;
    private String reference;
    private String designation;
    private BigDecimal prixHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = new BigDecimal("19");
    private int quantiteStock;
    private boolean actif = true;

    public Produit() { }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public BigDecimal getPrixHt() { return prixHt; }
    public void setPrixHt(BigDecimal prixHt) { this.prixHt = prixHt; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    // Calculated getter: price including VAT (used by the JSP as ${p.prixTtc})
    public BigDecimal getPrixTtc() {
        return prixHt.add(prixHt.multiply(tauxTva).divide(new BigDecimal("100")))
                     .setScale(3, java.math.RoundingMode.HALF_UP);
    }
}
