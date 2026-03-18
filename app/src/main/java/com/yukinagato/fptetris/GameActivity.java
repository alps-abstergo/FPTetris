package com.yukinagato.fptetris;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Rect;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import java.util.Random;

import com.yukinagato.fptetris.Defines.Grid;
import com.yukinagato.fptetris.Defines.Tetris;
import com.yukinagato.fptetris.Defines.TetrisContext;

import static com.yukinagato.fptetris.Defines.*;
import static com.yukinagato.fptetris.Defines.ActionTypeEnum.*;
import static com.yukinagato.fptetris.Defines.GameStateEnum.*;

public class GameActivity extends Activity {
    static final int REQ_GAME_BLOCKER = 1;
    private TetrisContext mGameContext = new TetrisContext();
    private Rect playingZone = new Rect();
    private GameView gameBoard;
    private Context mContext;
    private View gameView;
    private TimerHandler timerHandler;

    private MediaPlayer mMediaPlayer;

    public final Tetris[] Model = new Tetris[]{
            //   * *
            // * *
            // the 1st block is the axis
            new Tetris(0, 0, false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(1, 0), new Defines.Block(-1, 1), new Defines.Block(0, 1)}),

            // * * * *
            // the 2nd block is the axis
            new Tetris(1, 1, false, new Defines.Block[]{new Defines.Block(-1, 0), new Defines.Block(0, 0), new Defines.Block(1, 0), new Defines.Block(2, 0)}),

            // * *
            //   * *
            // the 2nd block is the axis
            new Tetris(1, 1, false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(1, 0), new Defines.Block(1, 1), new Defines.Block(2, 1)}),

            // *
            // * * *
            // the 2nd block is the axis
            new Tetris(1, 1, false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(0, 1), new Defines.Block(1, 1), new Defines.Block(2, 1)}),

            //   *
            // * * *
            // the 3rd block is the axis
            new Tetris(2, 2, false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(-1, 1), new Defines.Block(0, 1), new Defines.Block(1, 1)}),

            //     *
            // * * *
            // the 4th block is the axis
            new Tetris(3, 3, false, new Defines.Block[]{new Defines.Block(1, 0), new Defines.Block(-1, 1), new Defines.Block(0, 1), new Defines.Block(1, 1)}),

            // * *
            // * *
            // no rotation operation
            new Tetris(1, 0, false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(1, 0), new Defines.Block(0, 1), new Defines.Block(1, 1)})
    };

    private void playMusic(String name) {
        int resID = getResources().getIdentifier(name, "raw", getPackageName());
        if (mMediaPlayer != null) {
            if (mMediaPlayer.isPlaying())
                mMediaPlayer.reset();
        };
        mMediaPlayer = MediaPlayer.create(this, resID);
        mMediaPlayer.start();
    }
    private void initGameData() {
        mGameContext.sleepTime       = INIT_TIME;
        mGameContext.gameSpeed       = 0;
        mGameContext.gameLevel       = 0;

        mGameContext.previousGameState   = GameStateEnum.GAME_STATE_INIT;
        mGameContext.gameState           = GameStateEnum.GAME_STATE_INIT;
        mGameContext.gridSideLength      = TETRIS_BLOCK_SIZE;
        
        if( mGameContext.gameLevel == 0 || mGameContext.gameLevel > MAX_LEVEL)
        {
            mGameContext.gameLevel = 1;
        }

        mGameContext.continueGame                = false;
        mGameContext.flashCounterWhenDeleteDirtyRows = 0;
        mGameContext.dirtyRowNumber          = 0;
        mGameContext.gameScore                   = 0;

        mGameContext.theTopmostRowOfThePinnedTetrises = GRID_HEIGHT - 1;
        mGameContext.sleepTime   = ( MAX_LEVEL - mGameContext.gameLevel + 1) * INIT_TIME / MAX_LEVEL;
        mGameContext.gameSpeed   = ( INIT_TIME - mGameContext.sleepTime) / TIME_SLICE;

        mGameContext.playingZone.left = 0;
        mGameContext.playingZone.top = 0;
        mGameContext.playingZone.right = GRID_WIDTH*mGameContext.gridSideLength;
        mGameContext.playingZone.bottom = GRID_HEIGHT*mGameContext.gridSideLength;

        mGameContext.gridToClear.left  = mGameContext.playingZone.left;
        mGameContext.gridToClear.top  = mGameContext.playingZone.bottom - mGameContext.gridSideLength;
        mGameContext.gridToClear.right = mGameContext.gridToClear.left + mGameContext.gridSideLength - 1;
        mGameContext.gridToClear.bottom = mGameContext.gridToClear.top + mGameContext.gridSideLength - 1;

        for(int i = 0; i < MAX_REM_LINES; i++)
        {
            mGameContext.dirtyRowIndex[i]  = 0;
        }

        for( int i = 0; i < mGameContext.gridRowNumber; i++)
        {
            for( int j = 0; j < mGameContext.gridColumnNumber; j++)
            {
                mGameContext.gridMatrix[i][j].dirty      = false;
                mGameContext.gridMatrix[i][j].tetrisModel = MAX_BLOCK_KIND;
            }
            mGameContext.gridRowMap[i] = 0;
        }
    }

    private boolean initGameView() {
        int i=0;
        mGameContext.screenWidth = SCREEN_WIDTH;
        mGameContext.screenHeight = SCREEN_HEIGHT;
        Log.d("Tetris->GameActivity", String.format("screen, cx = %d, cy = %d", mGameContext.screenWidth, mGameContext.screenHeight));
        mGameContext.gridColumnNumber = GRID_WIDTH;
        mGameContext.gridRowNumber = GRID_HEIGHT;
        Log.d("Tetris->GameActivity", String.format("grid, column = %d, row = %d", mGameContext.gridColumnNumber, mGameContext.gridRowNumber));

        mGameContext.gridWidth = (mGameContext.screenWidth - INFO_BAR_WIDTH) / mGameContext.gridColumnNumber;
        mGameContext.gridHeight = mGameContext.screenHeight / mGameContext.gridRowNumber;
        Log.d("Tetris->GameActivity", String.format("grid, width = %d, height = %d", mGameContext.gridWidth, mGameContext.gridHeight));

        playingZone = new Rect(0, 0, mGameContext.screenWidth - INFO_BAR_WIDTH, mGameContext.screenHeight);
        Log.d("Tetris->GameActivity", String.format("playing zone, left = %d, top = %d, right = %d, bottom = %d", playingZone.left, playingZone.top, playingZone.right, playingZone.bottom));

        mGameContext.xWhereToDrawTheNextFallingTetris = NEXT_BLOCK_X+mGameContext.gridSideLength;
        mGameContext.yWhereToDrawTheNextFallingTetris = NEXT_BLOCK_Y;
            
        mGameContext.yWhereToLaunchTetris = playingZone.top;
        mGameContext.xWhereToLaunchTetris = playingZone.left +
                (  (playingZone.width() - mGameContext.gridWidth * (mGameContext.gridColumnNumber % 2)) >> 1);
        
        mGameContext.gridMatrix = new Grid[mGameContext.gridRowNumber][mGameContext.gridColumnNumber];
        mGameContext.gridRowMask = 0;
        mGameContext.gridRowMap = new int[mGameContext.gridRowNumber];
        for( i = 0; i < mGameContext.gridColumnNumber; i ++)
        {
            mGameContext.gridRowMask |= 1 << i;
        }
        for( i = 0; i < mGameContext.gridRowNumber; i ++)
        {
            mGameContext.gridRowMap[i] = 0;
        }
        Log.d("Tetris->GameActivity", String.format("rows = %d, gridRowMask = 0x%x", mGameContext.gridRowNumber, mGameContext.gridRowMask));
        mGameContext.gridMatrix = new Grid[mGameContext.gridRowNumber][mGameContext.gridColumnNumber];

        for(i = 0; i<mGameContext.gridRowNumber;i++)
        {
            for(int j = 0; j<mGameContext.gridColumnNumber;j++)
            {
                mGameContext.gridMatrix[i][j] = new Grid(false,0);
            }
        }
        return true;
    }

    private int generateRandomTetrisModel()
    {
        Random r= new Random();
        return r.nextInt(MAX_BLOCK_KIND);
    }

    private void calculateAbsoluteCoordinates( Tetris tetris, int model, int xOrigin, int yOrigin)
    {

        int i = 0;

        tetris.model = model;
        for( i = 0; i < 4; i ++)
        {
            tetris.block[i].x = xOrigin + Model[model].block[i].x * mGameContext.gridSideLength;
            tetris.block[i].y = yOrigin + Model[model].block[i].y * mGameContext.gridSideLength;
        }
    }
    private void setGameState(GameStateEnum gameState)
    {
        mGameContext.previousGameState   = mGameContext.gameState;
        mGameContext.gameState           = gameState;
    }

    private boolean pinTheFallingTetrisIf()
    {

        if( mGameContext.theFallingTetris.pinned)
        {
            int i   = 0;
            int row = 0;
            int col = 0;

            for( i = 0; i < 4; i ++)
            {
                row = ( mGameContext.theFallingTetris.block[i].y - mGameContext.playingZone.top) / mGameContext.gridSideLength;
                col = ( mGameContext.theFallingTetris.block[i].x - mGameContext.playingZone.left) / mGameContext.gridSideLength;

                mGameContext.gridMatrix[row][col].dirty       = true;
                mGameContext.gridMatrix[row][col].tetrisModel = mGameContext.theFallingTetris.model;
                mGameContext.gridRowMap[row] |= 1 << ( mGameContext.gridColumnNumber - 1 - col);
                Log.d("GameActivity->pinTheFallingTetrisIf->pinned", "row="+row+",col="+col + "gridrowmap=" + mGameContext.gridRowMap[row]);

                if( row < mGameContext.theTopmostRowOfThePinnedTetrises)
                {
                    mGameContext.theTopmostRowOfThePinnedTetrises = row;
                }
            }
        } // if( pinned)

        return mGameContext.theFallingTetris.pinned;
    } //pinTheFallingTetrisIf

    private void drawTetris(Tetris tetris, boolean bOverDraw) {
        int blockID = bOverDraw ? 8 : tetris.model;
        
        for (int i = 0; i < 4; i++) {
            int gridX = (tetris.block[i].x - mGameContext.playingZone.left) / mGameContext.gridSideLength;
            int gridY = (tetris.block[i].y - mGameContext.playingZone.top) / mGameContext.gridSideLength;
            
            gameBoard.setBlock(gridY, gridX, blockID);
        }
    }

    private void drawTheFallingTetris()
    {

        drawTetris(mGameContext.theFallingTetris, false);
    }

    private void clearTheFallingTetris()
    {

        drawTetris(mGameContext.theFallingTetris, true);
    }

    private void drawTheNextFallingTetris()
    {
        if (mGameContext.theNextFallingTetris != null) {
            gameBoard.setNextTetris(mGameContext.theNextFallingTetris);
        }
    }

    private void clearTheNextFallingTetris()
    {
        gameBoard.setNextTetris(null);
    }

    private int getTheBottomMostYCoordinateOfTheFallingTetris()
    {

        int i = 0;
        int y = 0;

        for( i = 0; i < 4; i ++)
        {
            if( y < mGameContext.theFallingTetris.block[i].y)
            {
                y = mGameContext.theFallingTetris.block[i].y;
            }
        }

        return y;
    }
    private boolean deleteDirtyRowsIf()
    {

        int i = 0;
        int j = 0;
        int k = 0;

        int row                             = 0;
        int yOfTheFallingTetrisBottomMost   = 0;

        yOfTheFallingTetrisBottomMost = getTheBottomMostYCoordinateOfTheFallingTetris();
        row = ( yOfTheFallingTetrisBottomMost - mGameContext.playingZone.top) / mGameContext.gridSideLength;

        for( i = 0; row >= 0 && i < 4; i ++)
        {

            Log.d("GameActivity", "mGameContext.gridRowMap["+row+"]="+mGameContext.gridRowMap[row]+"," + "mGameContext.gridRowMask=" + mGameContext.gridRowMask);
            if( !( mGameContext.gridRowMap[row] == mGameContext.gridRowMask))
            {
                row --;
                continue;
            }

            mGameContext.dirtyRowIndex[mGameContext.dirtyRowNumber] = row - mGameContext.dirtyRowNumber;
            mGameContext.dirtyRowNumber += 1;

            for(j = row; j >= mGameContext.theTopmostRowOfThePinnedTetrises-1; j--)
            {
                for( k = 0; k < mGameContext.gridColumnNumber; k ++)
                {
                    mGameContext.gridMatrix[j][k].dirty       = mGameContext.gridMatrix[j-1][k].dirty;
                    mGameContext.gridMatrix[j][k].tetrisModel = mGameContext.gridMatrix[j-1][k].tetrisModel;
                    mGameContext.gridRowMap[j]                = mGameContext.gridRowMap[j-1];
                }
            }

        } // for( i = 0; row >= 0 && i < 4; i ++)

        if( mGameContext.dirtyRowNumber != 0)
        {

            playMusic("clear_row");
            timerHandler.stopTimer("moveDownwardsIf");
            drawTheFallingTetris();
            flashWhenDeleteDirtyRows();
        }
        else
        {
            playMusic("put");
        }

        return mGameContext.dirtyRowNumber > 0;
    } //deleteDirtyRowsIf

    private void flashWhenDeleteDirtyRows()
    {
        int     i       = 0;
        int     j       = 0;
        int     dcolor;

        if( mGameContext.flashCounterWhenDeleteDirtyRows % 2 == 0)
        {
            dcolor = 7;
        }
        else
        {
            dcolor = 8;
        }

        for( i = 0; i < mGameContext.dirtyRowNumber; i++)
        {
            for( j = 0; j < mGameContext.gridColumnNumber; j++)
            {
                gameBoard.setBlock(mGameContext.dirtyRowIndex[i],j,dcolor);
            }
        }

        if(mGameContext.flashCounterWhenDeleteDirtyRows < MAX_FLASH_TIMES)
        {
            mGameContext.flashCounterWhenDeleteDirtyRows += 1;
            timerHandler.startTimer(FLASH_TIME, "flashWhenDeleteDirtyRows");
        }
        else
        {
            refreshPlayingZoneAfterDeleteDirtyRows();
            mGameContext.flashCounterWhenDeleteDirtyRows = 0;
            mGameContext.dirtyRowNumber = 0;
            drawTheFallingTetris();
            timerHandler.startTimer(mGameContext.sleepTime, "moveDownwardsIf");
        }


    } // flashWhenDeleteDirtyRows
    private void launchOneTetris()
    {
        int  i;

        if( pinTheFallingTetrisIf())
        {
            if( deleteDirtyRowsIf() && !updateGameScoreAndgotoEndOfGameIf())
            {
                return;
            }
        }

        calculateAbsoluteCoordinates(mGameContext.theFallingTetris,
                mGameContext.theNextFallingTetris.model,
                mGameContext.xWhereToLaunchTetris,
                mGameContext.yWhereToLaunchTetris
        );
        for( i = 0; i < 4; i ++)
        {
            if(theGridIsDirtyOrInvalid(mGameContext.theFallingTetris.block[i].x, mGameContext.theFallingTetris.block[i].y))
            {
                drawTheFinalTetrisWhichFillupThePlayingZone(mGameContext.theFallingTetris.block[i].y);

                playMusic("game_over");
                timerHandler.startTimer(OVER_TIME, "gameOver");
                return;
            }
        }
        drawTheFallingTetris();
        mGameContext.theFallingTetris.pinned = false;

        clearTheNextFallingTetris();
        calculateAbsoluteCoordinates(mGameContext.theNextFallingTetris,
                generateRandomTetrisModel(),
                mGameContext.xWhereToDrawTheNextFallingTetris,
                mGameContext.yWhereToDrawTheNextFallingTetris);
        drawTheNextFallingTetris();

        mGameContext.moveDownwardAccelerated = false;
        timerHandler.startTimer(mGameContext.sleepTime, "moveDownwardsIf");
    } // launchOneTetris

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);


        setContentView(R.layout.game_screen);
        gameView = findViewById(R.id.game_view);
        gameBoard = findViewById(R.id.game_board);

        timerHandler = new TimerHandler();
        registerTimerTasks();

        initGameData();
        initGameView();
        setGameState(GAME_STATE_RUNNING);
        mGameContext.theFallingTetris.pinned = false;
        
        gameBoard.setBlockSize(mGameContext.gridSideLength);
        gameBoard.clearGrid();
        
        calculateAbsoluteCoordinates( mGameContext.theNextFallingTetris,
                generateRandomTetrisModel(),
                mGameContext.xWhereToDrawTheNextFallingTetris,
                mGameContext.yWhereToDrawTheNextFallingTetris);
        gameBoard.setScore(mGameContext.gameScore);
        gameBoard.setLevel(mGameContext.gameLevel);
        launchOneTetris();
    }
    
    private void registerTimerTasks() {
        timerHandler.registerTimer("flashWhenDeleteDirtyRows", this::flashWhenDeleteDirtyRows);
        timerHandler.registerTimer("moveDownwardsIf", this::moveDownwardsIf);
        timerHandler.registerTimer("gameOver", this::gameOver);
        timerHandler.registerTimer("clearPlayingZoneAfterGameOver", this::clearPlayingZoneAfterGameOver);
    }

    private boolean theGridIsDirty(int x, int y){
        int row       = (y - mGameContext.playingZone.top) / mGameContext.gridSideLength;
        int column    = (x - mGameContext.playingZone.left) / mGameContext.gridSideLength;

        if( row < 0     || row >= mGameContext.gridRowNumber         ||
                column < 0  || column >= mGameContext.gridColumnNumber
        )
        {
            return false;
        }
        else
        {
            return mGameContext.gridMatrix[row][column].dirty;
        }
    }
    
    private boolean canDoAction(Tetris tetris, Defines.ActionTypeEnum action)
    {

        int    i = 0;
        int    x = 0;
        int    y = 0;
        boolean returnValue = false;

        switch( action)
        {

            case ACTION_DOWN:
            {

                for( i = 0; i < 4; i ++)
                {
                    x = tetris.block[i].x;
                    y = tetris.block[i].y + mGameContext.gridSideLength;

                    if( theGridIsDirtyOrInvalid( x, y) ||
                        ( y + mGameContext.gridSideLength > mGameContext.playingZone.bottom)
                    )
                    {
                        return false;
                    }

                    tetris.block[i].y = y;
                }
                return true;
            }

            case ACTION_LEFT:
            {

                for( i = 0; i < 4; i ++)
                {
                    x = tetris.block[i].x - mGameContext.gridSideLength;
                    y = tetris.block[i].y;

                    if( theGridIsDirtyOrInvalid( x, y) || ( x < mGameContext.playingZone.left))
                    {
                        return false;
                    }

                    tetris.block[i].x = x;
                }
                return true;
            }

            case ACTION_RIGHT:
            {

                for( i = 0; i < 4; i ++)
                {
                    x = tetris.block[i].x + mGameContext.gridSideLength;
                    y = tetris.block[i].y;

                    if( theGridIsDirtyOrInvalid( x, y) ||
                        ( x + mGameContext.gridSideLength > mGameContext.playingZone.right)
                    )
                    {
                        return false;
                    }

                    tetris.block[i].x = x;
                }
                return true;
            }

            case ACTION_ROTATE:
            {

                int xAxis = tetris.block[tetris.axis].x;
                int yAxis = tetris.block[tetris.axis].y;
                int   xMin  =  3000;
                int   xMax  = -3000;
                int   yMin  =  3000;
                int   yMax  = -3000;

                for( i = 0; i < 4; i ++)
                {
                    x = xAxis + yAxis - tetris.block[i].y;
                    y = yAxis + tetris.block[i].x - xAxis;

                    if( theGridIsDirty( x, y) ||
                        y + mGameContext.gridSideLength > mGameContext.playingZone.bottom
                    )
                    {

                        Log.d("GameActivity", ";rotate, grid[" + (x - mGameContext.playingZone.left) / mGameContext.gridSideLength + "][" + (y - mGameContext.playingZone.top) / mGameContext.gridSideLength + "] is dirty");
                        return false;
                    }

                    tetris.block[i].x = x;
                    tetris.block[i].y = y;

                    if( xMax < x)
                    {
                        xMax = x;
                    }
                    if( yMax < y)
                    {
                        yMax = y;
                    }
                    if( xMin > x)
                    {
                        xMin = x;
                    }
                    if( yMin > y)
                    {
                        yMin = y;
                    }
                }
                Log.d("GameActivity", ";xMin: " + xMin + ", xMax: " + xMax + ", yMin: " + yMin + ", yMax: " + yMax);

                // left blocked
                if( xMin < mGameContext.playingZone.left)
                {
                    int distance = mGameContext.playingZone.left - xMin;

                    for( i = 0; i < 4; i ++)
                    {
                        tetris.block[i].x += distance;

                        if( theGridIsDirty( tetris.block[i].x, tetris.block[i].y) ||
                            tetris.block[i].y + mGameContext.gridSideLength > mGameContext.playingZone.bottom
                        )
                        {
                            Log.d("GameActivity", ";rotate, moveRight " + distance + ", grid[" + (tetris.block[i].x - mGameContext.playingZone.left) / mGameContext.gridSideLength + "][" + (tetris.block[i].y - mGameContext.playingZone.top) / mGameContext.gridSideLength + "] is dirty");

                            return false;
                        }
                    }
                }
                // right blocked
                if( xMax + mGameContext.gridSideLength > mGameContext.playingZone.right)
                {
                    int distance = ( xMax + mGameContext.gridSideLength) - ( mGameContext.playingZone.right);

                    for( i = 0; i < 4; i ++)
                    {
                        tetris.block[i].x -= distance;

                        if( theGridIsDirty( tetris.block[i].x, tetris.block[i].y) ||
                            tetris.block[i].y + mGameContext.gridSideLength > mGameContext.playingZone.bottom
                        )
                        {
                            Log.d("GameActivity", ";rotate, moveLeft " + distance + ", grid[" + (tetris.block[i].x - mGameContext.playingZone.left) / mGameContext.gridSideLength + "][" + (tetris.block[i].y - mGameContext.playingZone.top) / mGameContext.gridSideLength + "] is dirty");

                            return false;
                        }
                    }
                }
                // top blocked
                if( yMin < mGameContext.playingZone.top)
                {
                    int distance = mGameContext.playingZone.top - yMin;

                    for( i = 0; i < 4; i ++)
                    {
                        tetris.block[i].y += distance;

                        if( theGridIsDirty( tetris.block[i].x, tetris.block[i].y) ||
                            tetris.block[i].y + mGameContext.gridSideLength > mGameContext.playingZone.bottom
                        )
                        {
                            Log.d("GameActivity", ";rotate, moveDown " + distance + ", grid[" + (tetris.block[i].x - mGameContext.playingZone.left) / mGameContext.gridSideLength + "][" + (tetris.block[i].y - mGameContext.playingZone.top) / mGameContext.gridSideLength + "] is dirty");

                            return false;
                        }
                    }
                }

                return true;
            }

        } // switch( action)
        return false;
    } // canDoAction

    private void moveDownwardsIf()
    {
        boolean returnValue = true;
        Tetris tetris;

        //clone
        tetris = CloneTetris(mGameContext.theFallingTetris);
        clearTheFallingTetris();

        if( mGameContext.moveDownwardAccelerated)
        {
            if( canDoAction( tetris, ACTION_DOWN))
            {
                mGameContext.theFallingTetris = CloneTetris(tetris);
                drawTheFallingTetris();
                timerHandler.startTimer(DROP_ANI_TIME, "moveDownwardsIf");
                return;
            }
            else
            {
                mGameContext.theFallingTetris.pinned = true;
            }
        }
        else
        {
            if( canDoAction( tetris, ACTION_DOWN))
            {
                mGameContext.theFallingTetris = CloneTetris(tetris);
            }
            else
            {
                mGameContext.theFallingTetris.pinned = true;
            }
        }
        drawTheFallingTetris();

        if(mGameContext.theFallingTetris.pinned  || !canDoAction(tetris, ACTION_DOWN) )
        {
            mGameContext.theFallingTetris.pinned = true;

            launchOneTetris();
        }

        timerHandler.startTimer(mGameContext.sleepTime, "moveDownwardsIf");
    }
    
    private void gameOver() {
        setGameState(GameStateEnum.GAME_STATE_OVER);
        timerHandler.stopAllTimers();
        clearPlayingZoneAfterGameOver();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_GAME_BLOCKER) {
            if(resultCode == Activity.RESULT_OK){
                Cursor cursor;
                ContentResolver resolver;
                int id = 1;
                String name = data.getStringExtra("RESULT_STRING");
                
                resolver = this.getContentResolver();
                cursor = resolver.query(
                        RankProvider.CONTENT_URI,
                        null,   // all columns
                        null,
                        null,
                        "score DESC"
                );
                if(cursor != null)
                {
                    id = cursor.getCount();
                    cursor.close();
                }
                ContentValues values = new ContentValues();
                values.put("num", id);
                values.put("name", name);
                values.put("score", mGameContext.gameScore);

                resolver.insert(RankProvider.CONTENT_URI, values);
            }
            timerHandler.stopAllTimers();
            setGameState(GAME_STATE_OVER);
            freeGameDataMemory();
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void gotoEndOfGame() {
        timerHandler.stopAllTimers();
        Intent intent = new Intent(this, BlockScreenActivity.class);
        intent.putExtra("RESULT_STRING", ""); //user must fill this in
        intent.putExtra("CONTEXT_STRING_ID", R.string.end_level);
        intent.putExtra("RESULT_SCORE", mGameContext.gameScore);
        setGameState(GAME_STATE_LASTLEVEL);
        startActivityForResult(intent, REQ_GAME_BLOCKER);
    }

    private void gotoGameOver() {
        timerHandler.stopAllTimers();
        Intent intent = new Intent(this, BlockScreenActivity.class);
        intent.putExtra("RESULT_STRING", ""); //user must fill this in
        intent.putExtra("CONTEXT_STRING_ID", R.string.game_over);
        intent.putExtra("RESULT_SCORE", mGameContext.gameScore);
        startActivityForResult(intent, REQ_GAME_BLOCKER);
    }
    
    private void clearPlayingZoneAfterGameOver()
    {
        int column = 0;

        if( mGameContext.gridToClear.top < mGameContext.playingZone.top)
        {
            gotoGameOver();
            return;
        }

        mGameContext.gridToClear.left = mGameContext.playingZone.left;
        for( column = 0; column < mGameContext.gridColumnNumber; column++)
        {
            gameBoard.setBlock((int)mGameContext.gridToClear.top/mGameContext.gridSideLength, column, 7);
            mGameContext.gridToClear.left += mGameContext.gridSideLength;
        }

        mGameContext.gridToClear.top -= mGameContext.gridSideLength;

        timerHandler.startTimer(OVER_TIME, "clearPlayingZoneAfterGameOver");
    }

    public Tetris CloneTetris(Tetris src)
    {
        Tetris clone = new Tetris(0,0,false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(0, 0), new Defines.Block(0, 0), new Defines.Block(0, 0)});
        clone.axis = src.axis;
        clone.model = src.model;
        clone.pinned = src.pinned;
        for(int i = 0; i < 4; i++)
        {
            clone.block[i].x = src.block[i].x;
            clone.block[i].y = src.block[i].y;
        }
        return clone;
    }

    private void refreshPlayingZoneAfterDeleteDirtyRows() {
        int i = 0;
        int j = 0;
        int tetrisModel;

        for( i = mGameContext.theTopmostRowOfThePinnedTetrises; i <= mGameContext.dirtyRowIndex[0]; i++)
        {
            for(j = 0; j < mGameContext.gridColumnNumber; j++)
            {
                if( !mGameContext.gridMatrix[i][j].dirty)
                {
                    //set to 8
                    gameBoard.setBlock(i, j, 8);
                }
                else 
                {
                    tetrisModel = mGameContext.gridMatrix[i][j].tetrisModel;
                    gameBoard.setBlock(i, j, tetrisModel);
                }
            }
        }
        mGameContext.theTopmostRowOfThePinnedTetrises += mGameContext.dirtyRowNumber;
    }
    
    private boolean updateGameScoreAndgotoEndOfGameIf() {
        switch( mGameContext.dirtyRowNumber)
        {
            case 1:
                mGameContext.gameScore += 50;
                break;

            case 2:
                mGameContext.gameScore += 100;
                break;

            case 3:
                mGameContext.gameScore += 150;
                break;

            case 4:
                mGameContext.gameScore += 200;
                break;
        }

        if( (mGameContext.gameScore % LEVEL_SCORE)==0)
        {
            mGameContext.gameSpeed += 1;
            mGameContext.gameLevel += 1;
            mGameContext.sleepTime -= TIME_SLICE*2;
            drawGameScoreAndGameSpeed();
            
            if(mGameContext.sleepTime <= FLASH_TIME)
            {
                playMusic("end");
                timerHandler.stopAllTimers();
                gotoEndOfGame();
                return false;
            }
            else
            {
                playMusic("speed_up");
            }
        }

        drawGameScoreAndGameSpeed();
        return true;
    }

    private void drawGameScoreAndGameSpeed()
    {
        gameBoard.setScore(mGameContext.gameScore);
        gameBoard.setLevel(mGameContext.gameLevel);
        gameView.invalidate();
    }
    private void drawTheFinalTetrisWhichFillupThePlayingZone(int yPosition)
    {
        if( yPosition <= mGameContext.playingZone.top)
        {
            return;
        }
        else
        {

            int i       = 0;
            int height  = 0;
            int row     = 0;
            int col     = 0;
            Rect rect = new Rect();

            height  = yPosition - mGameContext.playingZone.top;
            row     = 0;
            col     = 0;

            for( i = 0; i < 4; i++)
            {

                rect.left = mGameContext.theFallingTetris.block[i].x;
                rect.top = mGameContext.theFallingTetris.block[i].y - height;

                if( rect.top < mGameContext.playingZone.top)
                {
                    continue;
                }


                row = (rect.top - mGameContext.playingZone.top) / mGameContext.gridSideLength;
                col = (rect.left - mGameContext.playingZone.left) / mGameContext.gridSideLength;

                gameBoard.setBlock(row, col, mGameContext.theFallingTetris.model);

                mGameContext.gridMatrix[row][col].dirty      = true;
                mGameContext.gridMatrix[row][col].tetrisModel = mGameContext.theFallingTetris.model;
            }
        }
    }
    
    private boolean theGridIsDirtyOrInvalid(int x, int y) {
        int gridX = (x - mGameContext.playingZone.left) / mGameContext.gridSideLength;
        int gridY = (y - mGameContext.playingZone.top) / mGameContext.gridSideLength;
        
        if (gridX < 0 || gridX >= mGameContext.gridColumnNumber || 
            gridY < 0 || gridY >= mGameContext.gridRowNumber) {
            return true;
        }
        
        return mGameContext.gridMatrix[gridY][gridX].dirty;
    }

    private void doLeftRightRotateAction( Defines.ActionTypeEnum action)
    {
        if( action == ACTION_LEFT || action == ACTION_RIGHT || action == ACTION_ROTATE)
        {
            Tetris tetris;
            tetris = CloneTetris(mGameContext.theFallingTetris);
            if( canDoAction(tetris, action))
            {
                clearTheFallingTetris();
                mGameContext.theFallingTetris = CloneTetris(tetris);
                drawTheFallingTetris();
            }
        }
    }

    private void moveLeftwardsIf()
    {
        doLeftRightRotateAction( ACTION_LEFT);
    }

    private void moveRightwardsIf()
    {
        doLeftRightRotateAction( ACTION_RIGHT);
    }

    private void rotateIf()
    {
        doLeftRightRotateAction( ACTION_ROTATE);
    }

    private void redrawTheScreen()
    {
        drawGameScoreAndGameSpeed();

        mGameContext.flashCounterWhenDeleteDirtyRows = 0;
        mGameContext.dirtyRowNumber                  = 0;

        drawTheFallingTetris();
        drawTheNextFallingTetris();

        if(mGameContext.gameState == GAME_STATE_RUNNING)
        {
            moveDownwardsIf();
        }
    }


    private boolean pauseOrResumeGame()
    {
        if(mGameContext.gameState == GAME_STATE_RUNNING)
        {

            if( mGameContext.flashCounterWhenDeleteDirtyRows != 0)
            {

                refreshPlayingZoneAfterDeleteDirtyRows();

                drawTheFallingTetris();
                mGameContext.flashCounterWhenDeleteDirtyRows = 0;
                mGameContext.dirtyRowNumber = 0;
            }

            timerHandler.stopAllTimers();
            setGameState(GAME_STATE_PAUSED);

            gameBoard.setPause(true);
            return true;
        }
        else if(mGameContext.gameState == GAME_STATE_PAUSED)
        {

            setGameState(GAME_STATE_RUNNING);

            gameBoard.setPause(false);

            redrawTheScreen();
            return true;
        }

        return false;
    } // pauseOrResume

    private void freeGameDataMemory()
    {
        int i;

        for( i = 0; i < mGameContext.gridRowNumber; i ++)
        {
            mGameContext.gridMatrix[i] = null;
            System.gc();
        }
        mGameContext.gridMatrix = null;
        System.gc();
        mGameContext.gridRowMap = null;
        System.gc();
        Log.d("GameActivity", "data free");
        mGameContext = null;
        System.gc();
    }
    
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP){
            if(mGameContext.gameState == GAME_STATE_RUNNING && mGameContext.theFallingTetris.model != 6 &&
                    !mGameContext.theFallingTetris.pinned && mGameContext.flashCounterWhenDeleteDirtyRows == 0)
            {
                rotateIf();
            }
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN){
            if(mGameContext.gameState == GAME_STATE_RUNNING &&
                    !mGameContext.theFallingTetris.pinned && mGameContext.flashCounterWhenDeleteDirtyRows == 0)
            {
                timerHandler.stopTimer("moveDownwardsIf");
                mGameContext.moveDownwardAccelerated = true;
                moveDownwardsIf();
            }
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT){
            if(mGameContext.gameState == GAME_STATE_RUNNING &&
                    !mGameContext.theFallingTetris.pinned && mGameContext.flashCounterWhenDeleteDirtyRows == 0)
            {
                moveLeftwardsIf();
            }
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT){
            if(mGameContext.gameState == GAME_STATE_RUNNING &&
                    !mGameContext.theFallingTetris.pinned && mGameContext.flashCounterWhenDeleteDirtyRows == 0)
            {
                moveRightwardsIf();
            }
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_ENTER){
            pauseOrResumeGame();
        }
        if (keyCode == KeyEvent.KEYCODE_BACK){
            timerHandler.stopAllTimers();
            mGameContext.gameState = GAME_STATE_OVER;
            freeGameDataMemory();
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
        return false;
    }
}
