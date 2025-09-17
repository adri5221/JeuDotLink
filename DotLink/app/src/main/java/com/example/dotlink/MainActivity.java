package com.example.dotlink;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.app.AlertDialog;
import android.widget.TextView;
import android.content.SharedPreferences;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnJouer = findViewById(R.id.startButton);
        btnJouer.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MenuActivity.class);
            startActivity(intent);
        });

        Button btnQuitter = findViewById(R.id.quitButton);
        btnQuitter.setOnClickListener(v -> afficherConfirmationQuitter());

        Button btnCredits = findViewById(R.id.creditButton);
        btnCredits.setOnClickListener(v -> afficherCredits());

        Button btnOption = findViewById(R.id.optionButton);
        btnOption.setOnClickListener(v -> afficherOption());

        TextView textView = findViewById(R.id.textView);
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        float textSize = screenWidth * 0.26f / getResources().getDisplayMetrics().density;
        textView.setTextSize(textSize);
    }

    private void afficherConfirmationQuitter() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Voulez-vous vraiment quitter l'application ?")
                .setPositiveButton("Oui", (dialog, which) -> finishAffinity())
                .setNegativeButton("Non", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void afficherCredits() {
        new AlertDialog.Builder(this)
                .setTitle("Crédits")
                .setMessage("Développé par :\n- Hugo Raban\n- Adrian Pourchot\n- ARCHIDEMON SEEBULON\n- Hollywood Hootsman\n- Un stagiaire lambda\n- Skaw!\n- Angus McFife le deuxième\n- Haldor\n- Freddie Mercury\n- Ancestral Laserdragon\n- Kaptain Skurvy\n\n\nAvec les financements de Odin\n© 2025 MonApplication")
                .setPositiveButton("OK", null)
                .show();
    }

    private void afficherOption() {
        CheckBox checkBoxAchromate = new CheckBox(this);
        checkBoxAchromate.setText("Mode Achromate (Nuances de gris)");

        SharedPreferences prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        checkBoxAchromate.setChecked(prefs.getBoolean("achromate_mode", false));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(checkBoxAchromate);

        new AlertDialog.Builder(this)
                .setTitle("Options")
                .setView(layout)
                .setPositiveButton("OK", (dialog, which) -> {
                    boolean newMode = checkBoxAchromate.isChecked();
                    prefs.edit().putBoolean("achromate_mode", newMode).apply();
                    Toast.makeText(this, "Mode achromate " + (newMode ? "activé" : "désactivé"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Retour", (dialog, which) -> dialog.dismiss())
                .show();
    }

    public void nextPage(View view) {
        startActivity(new Intent(this, MenuActivity.class));
    }
}