package com.example.dotlink;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class PuzzleAdapter extends BaseAdapter {
    private Activity activity;
    private List<Puzzle> puzzles;

    public PuzzleAdapter(Activity activity, List<Puzzle> puzzles) {
        this.activity = activity;
        this.puzzles = puzzles;
    }

    @Override
    public int getCount() {
        return puzzles.size();
    }

    @Override
    public Object getItem(int position) {
        return puzzles.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TextView textView;
        if (convertView == null) {
            textView = new TextView(activity);
            textView.setPadding(20, 20, 20, 20);
            textView.setTextSize(18);
        } else {
            textView = (TextView) convertView;
        }

        Puzzle puzzle = puzzles.get(position);
        textView.setText(puzzle.getNom());

        return textView;
    }
}
