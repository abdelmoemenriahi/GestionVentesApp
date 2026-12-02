/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.isg.gestionventesapp.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class LigneFacture implements Serializable {

    private int idLigneFacture;
    private int idLigneBl;
    private String numeroBl;
    private String reference;
    private String designation;
    private int quantiteFacturee;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;

    public LigneFacture() { }

    public int getIdLigneFacture() { return idLigneFacture; }
    public void setIdLigneFacture(int v) { this.idLigneFacture = v; }
    public int getIdLigneBl() { return idLigneBl; }
    public void setIdLigneBl(int v) { this.idLigneBl = v; }
    public String getNumeroBl() { return numeroBl; }
    public void setNumeroBl(String v) { this.numeroBl = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public String getDesignation() { return designation; }
    public void setDesignation(String v) { this.designation = v; }
    public int getQuantiteFacturee() { return quantiteFacturee; }
    public void setQuantiteFacturee(int v) { this.quantiteFacturee = v; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal v) { this.prixUnitaireHt = v; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal v) { this.tauxTva = v; }

    // Calculated getters
    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(BigDecimal.valueOf(quantiteFacturee)).setScale(3, RoundingMode.HALF_UP);
    }
    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(tauxTva).divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }
    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }
}
