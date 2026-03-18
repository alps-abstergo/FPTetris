package com.yukinagato.fptetris;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.app.Activity;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class RankActivity extends Activity
{
    private int position = 0; //pos of rank, can change by up.down key
    private int rows_db = 0;
    private ContentResolver resolver;
    private Uri uri;
    private Cursor cursor;
    private List<RankClass> ranklist = new ArrayList<>();
    private ArrayList<String> rank_names = new ArrayList<>();
    private ArrayList<String> rank_scores = new ArrayList<>();

    private static String ellipsizeLine(String line, TextPaint paint, int width) {
        return TextUtils.ellipsize(
                line,
                paint,
                width,
                TextUtils.TruncateAt.END
        ).toString();
    }

    public static String ellipsizePerLine(TextView textView, String input) {
        int availableWidth = textView.getWidth()
                - textView.getPaddingLeft()
                - textView.getPaddingRight();

        TextPaint paint = textView.getPaint();
        StringBuilder result = new StringBuilder();

        String[] lines = input.split("\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];

            if (paint.measureText(line) <= availableWidth) {
                result.append(line);
            } else {
                String ellipsized = ellipsizeLine(line, paint, availableWidth);
                result.append(ellipsized);
            }

            if (i < lines.length - 1) {
                result.append("\n");
            }
        }

        return result.toString();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.rank_screen);
        resolver = this.getContentResolver();
        cursor = getContentResolver().query(
                RankProvider.CONTENT_URI,
                null,   // all columns
                null,
                null,
                "score DESC"
        );
        if(cursor != null)
            rows_db = cursor.getCount();
        updateRankData();
        updateRankView();
    }

    private void updateRankData(){
        int initialized = position;
        if(cursor != null) {
            while(cursor.moveToNext()) {
                ranklist.add(new RankClass(cursor.getInt(0), cursor.getString(2), cursor.getInt(3), cursor.getInt(1)));
            }
            //sort by score descending, cnanot use sort func from list due to java.lang.NoSuchMethodError
            //so do manual sort
            for (int i = 0; i < ranklist.size(); i++) {
                for (int j = i + 1; j < ranklist.size(); j++) {
                    if (ranklist.get(i).getScore() < ranklist.get(j).getScore()) {
                        RankClass temp = ranklist.get(i);
                        ranklist.set(i, ranklist.get(j));
                        ranklist.set(j, temp);
                    }
                }
            }
        }
        //initialize
        int end = Math.min(position + 8, ranklist.size());
        for (int i = 0; i < ranklist.size(); i++) {
            rank_names.add(ranklist.get(i).getName());
            rank_scores.add(String.valueOf(ranklist.get(i).getScore()));
        }
    }

    private  void  updateRankView(){
        String rank_view_names = "";
        String rank_view_scores = "";
        for (int i = 0; i < 8; i++) {
            if (position+i > rank_names.size())
                break;
            rank_view_names += (position+i+1) + ". " + rank_names.get(i+position) + "\n";
            rank_view_scores += rank_scores.get(i+position) + "\n";
        }
        //view must be rank_screen
        TextView names_cont = findViewById(R.id.names_cont);
        TextView scores_cont = findViewById(R.id.scores_cont);
        String finalRank_view_names = rank_view_names;
        names_cont.post(() -> {
            String processed = ellipsizePerLine(names_cont, finalRank_view_names);
            names_cont.setText(processed);
        });
        scores_cont.setText(rank_view_scores);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP){
            position--;
            if (position < 0)
                position = 0;
            updateRankView();
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN){
            position++;
            if (position > rows_db-8)
                position = rows_db-8;
            updateRankView();
        }
        if (keyCode == KeyEvent.KEYCODE_BACK){
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
        return false;
    }
}
