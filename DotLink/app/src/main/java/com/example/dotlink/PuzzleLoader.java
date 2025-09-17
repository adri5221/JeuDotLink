package com.example.dotlink;

import android.content.Context;
import android.content.res.XmlResourceParser;

import org.xmlpull.v1.XmlPullParser;

import java.util.ArrayList;
import java.util.List;

public class PuzzleLoader {
    public static List<Puzzle> loadPuzzles(Context context) {
        List<Puzzle> puzzles = new ArrayList<>();

        try {
            String[] files = context.getAssets().list("puzzles");
            if (files != null) {
                for (String filename : files) {
                    puzzles.add(parsePuzzle(context, filename));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return puzzles;
    }

    private static Puzzle parsePuzzle(Context context, String filename) {
        List<PairPoint> paires = new ArrayList<>();
        String nom = filename.replace(".xml", "");
        int taille = 0;

        try {
            XmlResourceParser parser = context.getAssets().openXmlResourceParser("puzzles/" + filename);
            int eventType = parser.getEventType();

            Point p1 = null, p2 = null;
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    if (tagName.equals("puzzle")) {
                        taille = Integer.parseInt(parser.getAttributeValue(null, "size"));
                        if (parser.getAttributeValue(null, "nom") != null) {
                            nom = parser.getAttributeValue(null, "nom");
                        }
                    } else if (tagName.equals("point")) {
                        int ligne = Integer.parseInt(parser.getAttributeValue(null, "ligne"));
                        int colonne = Integer.parseInt(parser.getAttributeValue(null, "colonne"));
                        if (p1 == null) {
                            p1 = new Point(colonne, ligne);
                        } else {
                            p2 = new Point(colonne, ligne);
                            paires.add(new PairPoint(p1, p2));
                            p1 = null;
                            p2 = null;
                        }
                    }
                }
                eventType = parser.next();
            }
            parser.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new Puzzle(nom, taille, paires);
    }
}
