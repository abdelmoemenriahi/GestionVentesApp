/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.model;

import java.math.BigDecimal;

public class DashboardStats {

    private int clientsActifs;
    private int produitsActifs;
    private int produitsStockFaible;
    private int commandesTotal;
    private int commandesEnCours;
    private int livraisonsEmises;
    private int facturesEnAttente;

    private BigDecimal totalEncaisse = BigDecimal.ZERO;
    private BigDecimal resteAEncaisser = BigDecimal.ZERO;
    private BigDecimal totalFacture = BigDecimal.ZERO;

    public int getClientsActifs() {
        return clientsActifs;
    }

    public void setClientsActifs(int clientsActifs) {
        this.clientsActifs = clientsActifs;
    }

    public int getProduitsActifs() {
        return produitsActifs;
    }

    public void setProduitsActifs(int produitsActifs) {
        this.produitsActifs = produitsActifs;
    }

    public int getProduitsStockFaible() {
        return produitsStockFaible;
    }

    public void setProduitsStockFaible(int produitsStockFaible) {
        this.produitsStockFaible = produitsStockFaible;
    }

    public int getCommandesTotal() {
        return commandesTotal;
    }

    public void setCommandesTotal(int commandesTotal) {
        this.commandesTotal = commandesTotal;
    }

    public int getCommandesEnCours() {
        return commandesEnCours;
    }

    public void setCommandesEnCours(int commandesEnCours) {
        this.commandesEnCours = commandesEnCours;
    }

    public int getLivraisonsEmises() {
        return livraisonsEmises;
    }

    public void setLivraisonsEmises(int livraisonsEmises) {
        this.livraisonsEmises = livraisonsEmises;
    }

    public int getFacturesEnAttente() {
        return facturesEnAttente;
    }

    public void setFacturesEnAttente(int facturesEnAttente) {
        this.facturesEnAttente = facturesEnAttente;
    }

    public BigDecimal getTotalEncaisse() {
        return totalEncaisse;
    }

    public void setTotalEncaisse(BigDecimal totalEncaisse) {
        this.totalEncaisse = totalEncaisse;
    }

    public BigDecimal getResteAEncaisser() {
        return resteAEncaisser;
    }

    public void setResteAEncaisser(BigDecimal resteAEncaisser) {
        this.resteAEncaisser = resteAEncaisser;
    }
    public BigDecimal getTotalFacture() {
        return totalFacture;
    }

    public void setTotalFacture(BigDecimal totalFacture) {
        this.totalFacture = totalFacture;
    }
}