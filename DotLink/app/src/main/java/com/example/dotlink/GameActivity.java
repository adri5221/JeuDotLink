package com.example.dotlink;

import android.app.Activity;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.util.Xml;
import android.widget.Toast;
import org.xmlpull.v1.XmlPullParser;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class GameActivity extends Activity {

    private GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.plateau);

        gameView = findViewById(R.id.gameView);
        String puzzleFile = getIntent().getStringExtra("puzzleFile");

        if (puzzleFile != null) {
            Puzzle puzzle = loadPuzzleFromXml(puzzleFile);
            if (puzzle != null) {
                gameView.setPuzzle(puzzle);
            } else {
                Toast.makeText(this, "Erreur de chargement du puzzle", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Aucun puzzle sélectionné", Toast.LENGTH_LONG).show();
        }
    }

    public void onPuzzleCompleted() {
        VictoryDialog.show(this);
    }

    private Puzzle loadPuzzleFromXml(String fileName) {
        try {
            AssetManager assetManager = getAssets();
            InputStream inputStream = assetManager.open(fileName);
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(inputStream, null);

            String nom = "Puzzle inconnu";
            int taille = 5;
            List<PairPoint> paires = new ArrayList<>();
            Point point1 = null, point2 = null;

            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    if ("puzzle".equals(tagName)) {
                        taille = Integer.parseInt(parser.getAttributeValue(null, "size"));
                        nom = parser.getAttributeValue(null, "nom");
                    } else if ("point".equals(tagName)) {
                        int ligne = Integer.parseInt(parser.getAttributeValue(null, "ligne"));
                        int colonne = Integer.parseInt(parser.getAttributeValue(null, "colonne"));
                        if (point1 == null) {
                            point1 = new Point(ligne, colonne);
                        } else {
                            point2 = new Point(ligne, colonne);
                            paires.add(new PairPoint(point1, point2));
                            point1 = point2 = null;
                        }
                    }
                }
                eventType = parser.next();
            }
            inputStream.close();
            return new Puzzle(nom, taille, paires);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
