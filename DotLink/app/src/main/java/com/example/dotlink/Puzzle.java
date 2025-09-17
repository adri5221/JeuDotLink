package com.example.dotlink;

import java.util.List;

public class Puzzle {
    private String nom;
    private int taille;
    private List<PairPoint> paires;

    public Puzzle(String nom, int taille, List<PairPoint> paires) {
        this.nom = nom;
        this.taille = taille;
        this.paires = paires;
    }

    public String getNom() { return nom; }
    public int getTaille() { return taille; }
    public List<PairPoint> getPaires() { return paires; }
}
