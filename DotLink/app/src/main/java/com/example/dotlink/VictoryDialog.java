package com.example.dotlink;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;

public class VictoryDialog {

    public static void show(Context context) {
        new AlertDialog.Builder(context)
                .setTitle("Félicitations !")
                .setMessage("Vous avez complété le puzzle !")
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        if (context instanceof GameActivity) {
                            ((GameActivity) context).finish(); // Fermer l'activité après la victoire
                        }
                    }
                })
                .setCancelable(false)
                .show();
    }
}

