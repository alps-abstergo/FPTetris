package com.yukinagato.fptetris;

import android.graphics.Rect;

public class Defines {
    static final int SCREEN_WIDTH     = 240;
    static final int SCREEN_HEIGHT    = 320;
    static final int GRID_WIDTH       = 10;
    static final int GRID_HEIGHT      = 20;
    static final int INFO_BAR_WIDTH   = 80;
    static final int MAX_LEVEL        = 10;  // Max number of levels supported
    static final int MAX_REM_LINES    = 4;  // Max number of lines deleted once
    static final int MAX_FLASH_TIMES  = 6;  // Max flash times when delete a full line
    static final int MAX_BLOCK_KIND   = 7;  // Max number of types supported

    static final int INIT_TIME        = 900;    // The initial time in easy level a block stops
    static final int TIME_SLICE       = 50;     // The time decrement when level adds(ms)
    static final int FLASH_TIME       = 100;    // Used to set timer
    static final int OVER_TIME        = 100;    // Used to set timer when game is over
    static final int LEVEL_SCORE      = 1000;    // Max score in a level
    static final int DROP_ANI_TIME    = 10; 
    static final int TETRIS_BLOCK_SIZE= 16;

    static final int SCORE_X = 175;
    static final int SCORE_Y = 125;

    static final int LEVEL_X = 186;
    static final int LEVEL_Y = 202;

    static final int NEXT_BLOCK_X = 167;
    static final int NEXT_BLOCK_Y = 43;

    public enum GameStateEnum
    {
        GAME_STATE_INIT,
        GAME_STATE_RUNNING,
        GAME_STATE_PAUSED,
        GAME_STATE_NEXTLEVEL,
        GAME_STATE_LASTLEVEL,
        GAME_STATE_OVER,
        GAME_STATE_REPORT
    };                   

    public enum ActionTypeEnum
    {
        ACTION_NONE,
        ACTION_DOWN,
        ACTION_LEFT,
        ACTION_RIGHT,
        ACTION_ROTATE
    };

    public static class Block{
        int x;
        int y;
        
        public Block(int x, int y) {
            this.x = x;
            this.y = y;
        }
    };

    public static class Tetris{
        int axis;
        int model;
        boolean pinned;
        Block[] block;
        
        public Tetris(int axis, int model, boolean pinned, Block[] block) {
            this.axis = axis;
            this.model = model;
            this.pinned = pinned;
            this.block = block;
        }
    };

    public static class Grid{
        boolean dirty;
        int tetrisModel;
        public Grid(boolean dirty, int tetrisModel){
            this.dirty = dirty;
            this.tetrisModel = tetrisModel;
        }
    };

    public static class TetrisContext{
        int				fontHeight;
        int				screenWidth;
        int				screenHeight;

        int				xWhereToLaunchTetris;
        int				yWhereToLaunchTetris;
        int				xWhereToDrawTheNextFallingTetris;
        int				yWhereToDrawTheNextFallingTetris;

        int				gridSideLength;   // grid side length, in pixel
        int				gridColumnNumber; // the playing zone grid column number
        int				gridRowNumber;    // the playing zone grid row number

        int				gameLevel;              // Game level
        int				theTopmostRowOfThePinnedTetrises; // start from 0
        int				gameScore;              // Game score

        int				sleepTime;              // period between two moving downward
        int				gameSpeed;              // Game speed

        boolean			continueGame;           // Can the game be continued
        boolean			moveDownwardAccelerated;

        Rect            playingZone = new Rect();
        Rect			gridToClear = new Rect();

        int[]			dirtyRowIndex = new int[MAX_REM_LINES];
        int				flashCounterWhenDeleteDirtyRows;
        int				dirtyRowNumber;

        Tetris			theFallingTetris = new Tetris(0,0,false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(0, 0), new Defines.Block(0, 0), new Defines.Block(0, 0)});
        Tetris			theNextFallingTetris = new Tetris(0,0,false, new Defines.Block[]{new Defines.Block(0, 0), new Defines.Block(0, 0), new Defines.Block(0, 0), new Defines.Block(0, 0)});
        Grid			gridMatrix[][];
        int				gridRowMap[];
        int				gridRowMask;

        int             gridWidth;
        int             gridHeight;

        GameStateEnum	previousGameState;
        GameStateEnum	gameState;
    }
}