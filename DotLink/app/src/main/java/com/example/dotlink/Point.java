package com.example.dotlink;

public class Point {
    private int ligne;  // Y d'abord
    private int colonne; // X ensuite

    public Point(int ligne, int colonne) {
        this.ligne = ligne;
        this.colonne = colonne;
    }

    public int getLigne() { return ligne; }
    public int getColonne() { return colonne; }
}
