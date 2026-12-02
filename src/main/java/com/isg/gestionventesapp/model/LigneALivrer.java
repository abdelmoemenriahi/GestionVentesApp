/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.io.Serializable;

public class LigneALivrer implements Serializable {

    private int idLigneCommande;
    private int idProduit;
    private String reference;
    private String designation;
    private int quantiteCommandee;
    private int quantiteLivree;
    private int stock;

    public LigneALivrer() { }

    public int getIdLigneCommande() { return idLigneCommande; }
    public void setIdLigneCommande(int v) { this.idLigneCommande = v; }
    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int v) { this.idProduit = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public String getDesignation() { return designation; }
    public void setDesignation(String v) { this.designation = v; }
    public int getQuantiteCommandee() { return quantiteCommandee; }
    public void setQuantiteCommandee(int v) { this.quantiteCommandee = v; }
    public int getQuantiteLivree() { return quantiteLivree; }
    public void setQuantiteLivree(int v) { this.quantiteLivree = v; }
    public int getStock() { return stock; }
    public void setStock(int v) { this.stock = v; }

    public int getReste() { return quantiteCommandee - quantiteLivree; }
}