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

public class Facture implements Serializable {

    private int idFacture;
    private String numero;
    private LocalDate dateFacture;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private String statut;
    private int idClient;
    private String clientNom;       // display only
    private List<LigneFacture> lignes = new ArrayList<>();

    public Facture() { }

    public int getIdFacture() { return idFacture; }
    public void setIdFacture(int v) { this.idFacture = v; }
    public String getNumero() { return numero; }
    public void setNumero(String v) { this.numero = v; }
    public LocalDate getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDate v) { this.dateFacture = v; }
    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal v) { this.montantHt = v; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal v) { this.montantTva = v; }
    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal v) { this.montantTtc = v; }
    public String getStatut() { return statut; }
    public void setStatut(String v) { this.statut = v; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int v) { this.idClient = v; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String v) { this.clientNom = v; }
    public List<LigneFacture> getLignes() { return lignes; }
    public void setLignes(List<LigneFacture> v) { this.lignes = v; }
}
