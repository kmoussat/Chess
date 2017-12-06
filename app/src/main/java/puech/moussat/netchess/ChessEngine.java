package puech.moussat.netchess;

/**
 * Created by Ken on 06/12/2017.
 */
/**
 * Minesweeper
 *
 * This class is the Game Engine for the application
 *
 * @author  Ken Moussat
 * @version 1.0
 * @since   2017-10-22
 */

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import puech.moussat.netchess.views.Board.Square;

import puech.moussat.netchess.utilities.GenerateBoard;
import puech.moussat.netchess.utilities.DisplayBoard;


public class ChessEngine {
    private static ChessEngine instance;

    public static final int BOMB_NUMBER = 20;
    public static final int WIDTH = 8;
    public static final int HEIGHT = 8;

    private Context context;

    private Square[][] MinesweeperGrid = new Square[WIDTH][HEIGHT];

    /**
     *
     * @return
     */
    public static ChessEngine getInstance() {
        if( instance == null ){
            instance = new ChessEngine();
        }
        return instance;
    }

    /**
     *
     */
    private ChessEngine(){ }

    /**
     *
     * @param context
     */
    public void createGrid(Context context){
        Log.e("ChessEngine","createGrid is working");
        this.context = context;

        // create the grid and store it
        int[][] GeneratedGrid = GenerateBoard.generate(BOMB_NUMBER,WIDTH, HEIGHT);
        DisplayBoard.print(GeneratedGrid,WIDTH,HEIGHT);
        setGrid(context,GeneratedGrid);
    }

    /**
     *
     * @param context
     * @param grid
     */
    private void setGrid( final Context context, final int[][] grid ){
        for( int x = 0 ; x < WIDTH ; x++ ){
            for( int y = 0 ; y < HEIGHT ; y++ ){
                if( MinesweeperGrid[x][y] == null ){
                    MinesweeperGrid[x][y] = new Square( context , x,y);
                }
                MinesweeperGrid[x][y].setValue(grid[x][y]);
                MinesweeperGrid[x][y].invalidate();
            }
        }
    }

    /**
     *
     * @param position
     * @return
     */
    public Square getCellAt(int position) {
        int x = position % WIDTH;
        int y = position / HEIGHT;

        return MinesweeperGrid[x][y];
    }

    /**
     *
     * @param x
     * @param y
     * @return
     */
    public Square getCellAt(int x , int y ){
        return MinesweeperGrid[x][y];
    }

    /**
     *
     * @param x
     * @param y
     */
    public void click( int x , int y ){
        boolean isFlagged;
        try{
            isFlagged  = getCellAt(x,y).isFlagged();
        }catch (Exception e){
            Log.d("Excception::", String.valueOf(e));
            isFlagged = false;
        }


        if( x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT && !getCellAt(x,y).isClicked() && !isFlagged){
            getCellAt(x,y).setClicked();

            if( getCellAt(x,y).getValue() == 0 ){
                for( int xt = -1 ; xt <= 1 ; xt++ ){
                    for( int yt = -1 ; yt <= 1 ; yt++){
                        if( xt != yt ){
                            click(x + xt , y + yt);
                        }
                    }
                }
            }

            if( getCellAt(x,y).isBomb() && !getCellAt(x,y).isExploded()){
                onGameLost();
            }
        }

        checkFlagCount();
        checkEnd();
    }

    /**
     *
     * @return
     */
    private boolean checkEnd(){
        int bombNotFound = BOMB_NUMBER;
        int notRevealed = WIDTH * HEIGHT;
        for ( int x = 0 ; x < WIDTH ; x++ ){
            for( int y = 0 ; y < HEIGHT ; y++ ){
                if( getCellAt(x,y).isRevealed() || getCellAt(x,y).isFlagged() ){
                    notRevealed--;
                }

                if( getCellAt(x,y).isFlagged() && getCellAt(x,y).isBomb() ){
                    bombNotFound--;
                }
            }
        }

        if( bombNotFound == 0 && notRevealed == 0 ){
            Toast.makeText(context,"Game won", Toast.LENGTH_SHORT).show();
        }
        return false;
    }

    /**
     *
     * @param x
     * @param y
     */
    public void flag( int x , int y ){
        boolean isFlagged = getCellAt(x,y).isFlagged();
        getCellAt(x,y).setFlagged(!isFlagged);
        getCellAt(x,y).invalidate();

        checkFlagCount();


    }

    /**
     *
     */
    public void checkFlagCount(){
        int counter = 0;
        for ( int x = 0 ; x < WIDTH ; x++ ) {
            for (int y = 0; y < HEIGHT; y++) {
                boolean isFlagged = getCellAt(x,y).isFlagged();
                if(isFlagged) {
                    counter += 1;
                }

            }
        }

        MainActivity.setFlags(counter);
    }

    /**
     *
     */
    private void onGameLost(){
        // handle lost game
        Toast.makeText(context,"Game lost", Toast.LENGTH_SHORT).show();

        for ( int x = 0 ; x < WIDTH ; x++ ) {
            for (int y = 0; y < HEIGHT; y++) {
                getCellAt(x,y).setRevealed();
                getCellAt(x,y).setClicked();
            }
        }

        MainActivity.setMarkDisabled();

    }
}

