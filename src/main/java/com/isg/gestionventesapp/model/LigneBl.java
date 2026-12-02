/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.io.Serializable;

public class LigneBl implements Serializable {

    private int idLigneBl;
    private int idBl;
    private int idLigneCommande;
    private String reference;
    private String designation;
    private int quantiteLivree;

    public LigneBl() { }

    public int getIdLigneBl() { return idLigneBl; }
    public void setIdLigneBl(int v) { this.idLigneBl = v; }
    public int getIdBl() { return idBl; }
    public void setIdBl(int v) { this.idBl = v; }
    public int getIdLigneCommande() { return idLigneCommande; }
    public void setIdLigneCommande(int v) { this.idLigneCommande = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public String getDesignation() { return designation; }
    public void setDesignation(String v) { this.designation = v; }
    public int getQuantiteLivree() { return quantiteLivree; }
    public void setQuantiteLivree(int v) { this.quantiteLivree = v; }
}
