package com.example.dotlink;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.content.Intent;
import android.content.res.AssetManager;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.RelativeLayout;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class MenuActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menu_dot_link);

        ListView listViewPuzzles = findViewById(R.id.listViewPuzzles);

        // Calcul de la marge dynamique (ex: 10% de la largeur de l'écran)
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int margin = (int) (metrics.widthPixels * 0.1); // 10% de la largeur de l'écran

        // Vérifier que le parent est bien un RelativeLayout avant d'appliquer les marges
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) listViewPuzzles.getLayoutParams();
        params.setMargins(margin, margin, margin, margin);
        listViewPuzzles.setLayoutParams(params);

        try {
            AssetManager assetManager = getAssets();
            String[] puzzleFiles = assetManager.list("puzzles");

            if (puzzleFiles != null) {
                // Créer une liste pour stocker les puzzles avec leur vraie taille et leur vrai fichier
                ArrayList<PuzzleItem> puzzleItems = new ArrayList<>();

                for (String puzzleFile : puzzleFiles) {
                    // Extraire la taille de la grille et le nom du puzzle
                    int gridSize = getPuzzleGridSize(puzzleFile);
                    String puzzleName = getPuzzleName(puzzleFile);

                    // Ajouter à la liste avec le vrai nom du fichier
                    puzzleItems.add(new PuzzleItem(puzzleName, gridSize, puzzleFile));
                }

                // Trier la liste par taille de la grille
                Collections.sort(puzzleItems, Comparator.comparingInt(PuzzleItem::getGridSize));

                // Créer un adaptateur pour afficher les puzzles
                ArrayAdapter<PuzzleItem> adapter = new ArrayAdapter<PuzzleItem>(this, android.R.layout.simple_list_item_1, puzzleItems) {
                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        View view = super.getView(position, convertView, parent);
                        TextView textView = view.findViewById(android.R.id.text1);
                        textView.setTextColor(Color.WHITE); // Texte en blanc
                        textView.setTextSize(18); // Augmenter la taille du texte
                        textView.setText(puzzleItems.get(position).getPuzzleName()); // Afficher le nom du puzzle
                        return view;
                    }
                };

                listViewPuzzles.setAdapter(adapter);

                // Gérer le clic sur un puzzle
                listViewPuzzles.setOnItemClickListener((parent, view, position, id) -> {
                    String puzzleFile = "puzzles/" + puzzleItems.get(position).getFileName(); // 🔥 Utilisation du vrai fichier !
                    Intent intent = new Intent(MenuActivity.this, GameActivity.class);
                    intent.putExtra("puzzleFile", puzzleFile);
                    startActivity(intent);
                });
            }

        } catch (IOException e) {
            Toast.makeText(this, "Erreur de chargement des puzzles", Toast.LENGTH_SHORT).show();
        }
    }

    // Méthode pour extraire la taille du puzzle (gridSize) à partir du fichier XML
    private int getPuzzleGridSize(String puzzleFile) {
        try {
            AssetManager assetManager = getAssets();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(assetManager.open("puzzles/" + puzzleFile));

            // Extraire la taille de la grille à partir de la balise <puzzle>
            NodeList nodeList = document.getElementsByTagName("puzzle");
            if (nodeList.getLength() > 0) {
                String sizeAttribute = nodeList.item(0).getAttributes().getNamedItem("size").getNodeValue();
                return Integer.parseInt(sizeAttribute);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0; // Retourner 0 en cas d'erreur, mais cela ne devrait pas arriver
    }

    // Méthode pour récupérer le nom du puzzle à partir du fichier XML
    private String getPuzzleName(String puzzleFile) {
        try {
            AssetManager assetManager = getAssets();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(assetManager.open("puzzles/" + puzzleFile));

            // Extraire le nom du puzzle à partir de la balise <puzzle nom="...">
            NodeList nodeList = document.getElementsByTagName("puzzle");
            if (nodeList.getLength() > 0) {
                String nameAttribute = nodeList.item(0).getAttributes().getNamedItem("nom").getNodeValue();
                if (nameAttribute != null && !nameAttribute.isEmpty()) {
                    return nameAttribute; // Si un nom est spécifié dans le fichier XML, on l'utilise
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Si le nom est vide ou inexistant, retourner le nom du fichier sans l'extension
        return puzzleFile.replace(".xml", "");
    }

    // Classe pour stocker le nom du puzzle, sa taille de grille et son vrai fichier
    static class PuzzleItem {
        private String puzzleName;
        private int gridSize;
        private String fileName;

        public PuzzleItem(String puzzleName, int gridSize, String fileName) {
            this.puzzleName = puzzleName;
            this.gridSize = gridSize;
            this.fileName = fileName;
        }

        public String getPuzzleName() {
            return puzzleName;
        }

        public int getGridSize() {
            return gridSize;
        }

        public String getFileName() {
            return fileName;
        }
    }
}
