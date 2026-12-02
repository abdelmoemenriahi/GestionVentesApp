/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class LigneAFacturer implements Serializable {

    private int idLigneBl;
    private String numeroBl;
    private LocalDate dateBl;
    private String reference;
    private String designation;
    private int quantiteLivree;
    private int quantiteFacturee;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;

    public LigneAFacturer() { }

    public int getIdLigneBl() { return idLigneBl; }
    public void setIdLigneBl(int v) { this.idLigneBl = v; }
    public String getNumeroBl() { return numeroBl; }
    public void setNumeroBl(String v) { this.numeroBl = v; }
    public LocalDate getDateBl() { return dateBl; }
    public void setDateBl(LocalDate v) { this.dateBl = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public String getDesignation() { return designation; }
    public void setDesignation(String v) { this.designation = v; }
    public int getQuantiteLivree() { return quantiteLivree; }
    public void setQuantiteLivree(int v) { this.quantiteLivree = v; }
    public int getQuantiteFacturee() { return quantiteFacturee; }
    public void setQuantiteFacturee(int v) { this.quantiteFacturee = v; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal v) { this.prixUnitaireHt = v; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal v) { this.tauxTva = v; }

    // Delivered but not invoiced yet
    public int getReste() { return quantiteLivree - quantiteFacturee; }
}