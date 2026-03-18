package com.yukinagato.fptetris;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;

import static com.yukinagato.fptetris.Defines.*;

public class GameView extends View {
    private Paint paint;
    private int[][] blockGrid;
    private int blockSize = 16;
    private boolean isPause = false;
    private int score = 0;
    private int level = 0;
    
    // Block colors
    private ArrayList<BitmapDrawable> block_bmp = new ArrayList<>();
    private ArrayList<BitmapDrawable> num_img = new ArrayList<>();

    private Tetris nextTetris = null;
    
    public GameView(Context context) {
        super(context);
        init();
    }
    
    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        for (int i = 0; i<9; i++){
            String rname = "block_" + i;
            int resId = context.getResources().getIdentifier(rname, "drawable", context.getPackageName());
            BitmapDrawable icon = (BitmapDrawable) context.getResources().getDrawable(resId);
            block_bmp.add(icon);
        }
        for (int i = 0; i<10; i++){
            String rname = "digit" + i;
            int resId = context.getResources().getIdentifier(rname, "drawable", context.getPackageName());
            BitmapDrawable icon = (BitmapDrawable) context.getResources().getDrawable(resId);
            num_img.add(icon);
        }
        init();
    }
    
    private void init() {
        paint = new Paint();
        paint.setStyle(Paint.Style.FILL);
        blockGrid = new int[20][10];
        clearGrid();
    }
    
    public void clearGrid() {
        for (int row = 0; row < blockGrid.length; row++) {
            for (int col = 0; col < blockGrid[row].length; col++) {
                blockGrid[row][col] = 8;
            }
        }
        invalidate(); // Redraw
    }
    
    public void setBlock(int row, int col, int blockType) {
        if (row >= 0 && row < blockGrid.length && col >= 0 && col < blockGrid[0].length) {
            blockGrid[row][col] = blockType;
            invalidate(); // Redraw
        }
    }
    
    public void setBlockSize(int size) {
        this.blockSize = size;
        invalidate();
    }

    public void setPause(boolean p){
        this.isPause = p;
        invalidate();
    }

    public void setScore(int score){
        this.score = score;
        invalidate();
    }

    public void setNextTetris(Tetris tetris){
        this.nextTetris = tetris;
        invalidate();
    }

    public void setLevel(int level){
        this.level = level;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        for (int row = 0; row < blockGrid.length; row++) {
            for (int col = 0; col < blockGrid[row].length; col++) {
                int blockType = blockGrid[row][col];
                
                if (blockType != 8) { // Not empty
                    int left = col * blockSize;
                    int top = row * blockSize;
                    canvas.drawBitmap(block_bmp.get(blockType).getBitmap(), left, top, paint);
                }
            }
        }

        int w_s = 0;
        int n_x = SCORE_X;
        canvas.drawBitmap(num_img.get((this.score/1000)%10).getBitmap(), n_x, SCORE_Y, paint);
        w_s = num_img.get((this.score/1000)%10).getBitmap().getWidth();
        n_x += w_s+1;
        
        canvas.drawBitmap(num_img.get((this.score/100)%10).getBitmap(), n_x, SCORE_Y, paint);
        w_s = num_img.get((this.score/100)%10).getBitmap().getWidth();
        n_x += w_s+1;
        
        canvas.drawBitmap(num_img.get((this.score/10)%10).getBitmap(), n_x, SCORE_Y, paint);
        w_s = num_img.get((this.score/10)%10).getBitmap().getWidth();
        n_x += w_s+1;
        
        canvas.drawBitmap(num_img.get(this.score%10).getBitmap(), n_x, SCORE_Y, paint);

        int l_x = LEVEL_X;
        canvas.drawBitmap(num_img.get((this.level/10)%10).getBitmap(), l_x, LEVEL_Y, paint);
        w_s = num_img.get((this.level/10)%10).getBitmap().getWidth();
        l_x += w_s+1;

        canvas.drawBitmap(num_img.get(this.level%10).getBitmap(), l_x, LEVEL_Y, paint);

        //drawing box of next block
        for (int i = 0; i < 4; i++) {
            int t_x = this.nextTetris.block[i].x;
            int t_y = this.nextTetris.block[i].y;
            if (this.nextTetris.model != 8)
                canvas.drawBitmap(block_bmp.get(this.nextTetris.model).getBitmap(), t_x, t_y, paint);
        }

        if (isPause == true)
        {
            //draw pause bmp
            BitmapDrawable pause_bmp = (BitmapDrawable) getContext().getResources().getDrawable(R.drawable.pause);
            int w = pause_bmp.getBitmap().getWidth();
            int h = pause_bmp.getBitmap().getHeight();
            canvas.drawBitmap(pause_bmp.getBitmap(), (getWidth() - w) / 2, (getHeight() - h) / 2, paint);
        }
    }
}
