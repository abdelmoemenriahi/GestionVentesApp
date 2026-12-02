/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BonLivraison implements Serializable {

    private int idBl;
    private String numero;
    private LocalDate dateBl;
    private String statut;
    private int idCommande;
    private String numeroCommande;   // display only
    private String clientNom;        // display only
    private List<LigneBl> lignes = new ArrayList<>();

    public BonLivraison() { }

    public int getIdBl() { return idBl; }
    public void setIdBl(int v) { this.idBl = v; }
    public String getNumero() { return numero; }
    public void setNumero(String v) { this.numero = v; }
    public LocalDate getDateBl() { return dateBl; }
    public void setDateBl(LocalDate v) { this.dateBl = v; }
    public String getStatut() { return statut; }
    public void setStatut(String v) { this.statut = v; }
    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int v) { this.idCommande = v; }
    public String getNumeroCommande() { return numeroCommande; }
    public void setNumeroCommande(String v) { this.numeroCommande = v; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String v) { this.clientNom = v; }
    public List<LigneBl> getLignes() { return lignes; }
    public void setLignes(List<LigneBl> v) { this.lignes = v; }
}