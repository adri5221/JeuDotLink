package com.example.dotlink;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameView extends View {

    private int gridSize = 5;
    private Paint gridPaint, pointPaint, linePaint;
    private List<PairPoint> paires;
    private Map<PairPoint, List<int[]>> paths;
    private int[] currentPathStart = null;
    private PairPoint currentPair = null;
    private Map<PairPoint, Integer> pairColors;
    private boolean achromateMode = false;

    private static final int[] COLORS = {
            Color.parseColor("#FF0000"), // Rouge
            Color.parseColor("#0000FF"), // Bleu
            Color.parseColor("#008000"), // Vert
            Color.parseColor("#FFFF00"), // Jaune
            Color.parseColor("#00FFFF"), // Cyan
            Color.parseColor("#FF00FF"), // Magenta
            Color.parseColor("#FFA500"), // Orange
            Color.parseColor("#B6FBA0"), // Vert pastel
            Color.parseColor("#511b2e"), // Violet foncé
            Color.parseColor("#FFC0CB"), // Rose
            Color.parseColor("#6A0DAD"), // Violet
            Color.parseColor("#8B4513")  // Marron
    };


    private static final int[] ACHROMATE_COLORS = {
            0xFFE0E0E0, 0xFFC0C0C0, 0xFFA0A0A0,
            0xFF808080, 0xFF606060, 0xFF404040,
            0xFF202020, 0xFF303030, 0xFF505050,
            0xFF707070, 0xFF909090, 0xFFB0B0B0
    };

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint = new Paint();
        gridPaint.setColor(Color.BLACK);
        gridPaint.setStrokeWidth(5);
        gridPaint.setStyle(Paint.Style.STROKE);

        pointPaint = new Paint();
        pointPaint.setStyle(Paint.Style.FILL);

        linePaint = new Paint();
        linePaint.setStrokeWidth(10);
        linePaint.setStyle(Paint.Style.STROKE);

        paths = new HashMap<>();
        pairColors = new HashMap<>();
    }

    public void setPuzzle(Puzzle puzzle) {
        this.gridSize = puzzle.getTaille();
        this.paires = puzzle.getPaires();
        paths.clear();
        pairColors.clear();

        // Charger le mode achromate avec false par défaut
        SharedPreferences prefs = getContext().getSharedPreferences("game_prefs", Context.MODE_PRIVATE);
        achromateMode = prefs.getBoolean("achromate_mode", false);
        gridPaint.setColor(achromateMode ? 0xFF606060 : Color.BLACK);

        for (int i = 0; i < paires.size(); i++) {
            int color = achromateMode
                    ? ACHROMATE_COLORS[i % ACHROMATE_COLORS.length]
                    : COLORS[i % COLORS.length];
            pairColors.put(paires.get(i), color);
            paths.put(paires.get(i), new ArrayList<>());
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int cellSize = Math.min(width, height) / gridSize;

        // Dessiner la grille
        for (int i = 0; i <= gridSize; i++) {
            canvas.drawLine(i * cellSize, 0, i * cellSize, gridSize * cellSize, gridPaint);
            canvas.drawLine(0, i * cellSize, gridSize * cellSize, i * cellSize, gridPaint);
        }

        // Dessiner les chemins
        for (Map.Entry<PairPoint, List<int[]>> entry : paths.entrySet()) {
            List<int[]> path = entry.getValue();
            linePaint.setColor(pairColors.get(entry.getKey()));
            if (path.size() > 1) {
                for (int i = 0; i < path.size() - 1; i++) {
                    int[] p1 = path.get(i);
                    int[] p2 = path.get(i + 1);
                    canvas.drawLine(
                            p1[1] * cellSize + cellSize / 2f, p1[0] * cellSize + cellSize / 2f,
                            p2[1] * cellSize + cellSize / 2f, p2[0] * cellSize + cellSize / 2f,
                            linePaint
                    );
                }
            }
        }

        // Dessiner les points
        if (paires != null) {
            for (PairPoint paire : paires) {
                pointPaint.setColor(pairColors.get(paire));
                drawPoint(canvas, paire.getPoint1(), cellSize);
                drawPoint(canvas, paire.getPoint2(), cellSize);
            }
        }
    }

    private void drawPoint(Canvas canvas, Point point, int cellSize) {
        float cx = point.getColonne() * cellSize + cellSize / 2f;
        float cy = point.getLigne() * cellSize + cellSize / 2f;
        canvas.drawCircle(cx, cy, cellSize / 3f, pointPaint);
    }

    private boolean isPuzzleCompleted() {
        // Création d'une grille de suivi des cases occupées
        boolean[][] filledGrid = new boolean[gridSize][gridSize];

        // Vérifier que toutes les paires sont correctement reliées
        for (PairPoint paire : paires) {
            List<int[]> path = paths.get(paire);
            if (path == null || path.isEmpty()) {
                return false; // Une paire n'est pas reliée
            }

            // Vérifier que le chemin commence et finit bien aux deux points de la paire
            int[] first = path.get(0);
            int[] last = path.get(path.size() - 1);
            if (!((first[0] == paire.getPoint1().getLigne() && first[1] == paire.getPoint1().getColonne() &&
                    last[0] == paire.getPoint2().getLigne() && last[1] == paire.getPoint2().getColonne()) ||
                    (first[0] == paire.getPoint2().getLigne() && first[1] == paire.getPoint2().getColonne() &&
                            last[0] == paire.getPoint1().getLigne() && last[1] == paire.getPoint1().getColonne()))) {
                return false;
            }

            // Marquer toutes les cases du chemin comme remplies
            for (int[] point : path) {
                filledGrid[point[0]][point[1]] = true;
            }
        }

        // Vérifier que toutes les cases du plateau sont occupées par un trait ou un point
        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                boolean isPoint = false;

                // Vérifier si cette case contient un point de paire
                for (PairPoint paire : paires) {
                    if ((paire.getPoint1().getLigne() == row && paire.getPoint1().getColonne() == col) ||
                            (paire.getPoint2().getLigne() == row && paire.getPoint2().getColonne() == col)) {
                        isPoint = true;
                        break;
                    }
                }

                // Si la case n'est pas un point et qu'elle est vide, le puzzle n'est pas terminé
                if (!isPoint && !filledGrid[row][col]) {
                    return false;
                }
            }
        }

        return true; // Toutes les cases sont remplies correctement
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int cellSize = Math.min(getWidth(), getHeight()) / gridSize;
        int row = (int) (event.getY() / cellSize);
        int col = (int) (event.getX() / cellSize);

        // Si le doigt sort de la grille, annuler le tracé immédiatement
        if (row < 0 || row >= gridSize || col < 0 || col >= gridSize) {
            if (currentPair != null) {
                paths.get(currentPair).clear();
                currentPair = null;
                invalidate();
            }
            return true;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                for (PairPoint paire : paires) {
                    if ((paire.getPoint1().getLigne() == row && paire.getPoint1().getColonne() == col) ||
                            (paire.getPoint2().getLigne() == row && paire.getPoint2().getColonne() == col)) {

                        // Commencer un nouveau tracé pour cette paire
                        currentPathStart = new int[]{row, col};
                        currentPair = paire;
                        paths.get(paire).clear();
                        paths.get(paire).add(currentPathStart);
                        invalidate();
                        return true;
                    }
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (currentPair != null) {
                    int[] newPoint = new int[]{row, col};
                    List<int[]> currentPath = paths.get(currentPair);

                    if (!currentPath.isEmpty()) {
                        int[] lastPoint = currentPath.get(currentPath.size() - 1);

                        // Vérifier si le mouvement est valide (pas de diagonale)
                        if ((newPoint[0] == lastPoint[0] && Math.abs(newPoint[1] - lastPoint[1]) == 1) ||
                                (newPoint[1] == lastPoint[1] && Math.abs(newPoint[0] - lastPoint[0]) == 1)) {

                            // Vérifier si on traverse un chemin d'une autre paire
                            for (Map.Entry<PairPoint, List<int[]>> entry : paths.entrySet()) {
                                if (entry.getKey() != currentPair) { // Si ce n'est pas la même paire
                                    for (int[] existingPoint : entry.getValue()) {
                                        if (existingPoint[0] == newPoint[0] && existingPoint[1] == newPoint[1]) {
                                            // Annuler le tracé et quitter
                                            paths.get(currentPair).clear();
                                            currentPair = null;
                                            invalidate();
                                            return true;
                                        }
                                    }
                                }
                            }

                            // Vérifier si on essaie de se connecter à un point d'une autre paire
                            for (PairPoint paire : paires) {
                                if (paire != currentPair) {
                                    if ((paire.getPoint1().getLigne() == row && paire.getPoint1().getColonne() == col) ||
                                            (paire.getPoint2().getLigne() == row && paire.getPoint2().getColonne() == col)) {
                                        // Annuler le tracé et quitter
                                        paths.get(currentPair).clear();
                                        currentPair = null;
                                        invalidate();
                                        return true;
                                    }
                                }
                            }

                            // Vérifier si on revient sur soi-même
                            for (int[] existingPoint : currentPath) {
                                if (existingPoint[0] == newPoint[0] && existingPoint[1] == newPoint[1]) {
                                    // Annuler le tracé et quitter
                                    paths.get(currentPair).clear();
                                    currentPair = null;
                                    invalidate();
                                    return true;
                                }
                            }

                            // Vérifier si on atteint le deuxième point de la paire
                            if ((newPoint[0] == currentPair.getPoint1().getLigne() && newPoint[1] == currentPair.getPoint1().getColonne()) ||
                                    (newPoint[0] == currentPair.getPoint2().getLigne() && newPoint[1] == currentPair.getPoint2().getColonne())) {

                                currentPath.add(newPoint); // Ajouter le dernier point
                                currentPair = null; // Bloquer la paire une fois connectée
                                currentPathStart = null;
                                invalidate();
                                return true;
                            }

                            // Ajouter normalement le point au chemin
                            currentPath.add(newPoint);
                            invalidate();
                        }
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
                // Annuler le tracé si le joueur n'a pas relié les deux points
                if (currentPair != null) {
                    paths.get(currentPair).clear();
                    currentPair = null;
                    invalidate();
                }

                currentPathStart = null; // Réinitialisation
                if (isPuzzleCompleted()) {
                    ((GameActivity) getContext()).onPuzzleCompleted();
                }
                break;
        }
        return true;
    }

}