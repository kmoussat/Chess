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

import java.util.List;

import puech.moussat.netchess.utilities.DisplayBoard;
import puech.moussat.netchess.utilities.GenerateBoard;
import puech.moussat.netchess.utilities.Positions;
import puech.moussat.netchess.views.Board.Square;


public class ChessEngine {
    private static ChessEngine instance;

    public static final int WIDTH = 8;
    public static final int HEIGHT = 8;

    private Context context;

    private Square[][] chessGrid = new Square[WIDTH][HEIGHT];

    private int roundCount = 1;

    public int getRoundCount() {
        return roundCount;
    }
    public void setRoundCount(int roundCount) {
        this.roundCount = roundCount;
    }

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
        int[][] GeneratedGrid = GenerateBoard.generate(WIDTH, HEIGHT);
        DisplayBoard.print(GeneratedGrid,WIDTH,HEIGHT);
        setGrid(context,GeneratedGrid);
    }

    /**
     *
     * @param context
     * @param grid
     */
    private void setGrid( final Context context, final int[][] grid ){
        int posIndicator = 0;
        for( int x = 0 ; x < WIDTH ; x++ ){
            for( int y = 0 ; y < HEIGHT ; y++ ){
                if( chessGrid[x][y] == null ){
                    chessGrid[x][y] = new Square(context, x, y, posIndicator);
                }
                /// A ETE COMMENT PAR PAUL JEUDI MIDI
//                chessGrid[x][y].setValue(grid[x][y]);

//                chessGrid[x][y].invalidate();

                posIndicator++;
            }
            posIndicator++;
        }

        setPawns();
    }

    private void setPawns(){
        /*
        * Value Table
        *
        *   BLACK SIDE
        *   0 : pawn
        *   1 : rook
        *   2 : bishop
        *   3 : knight
        *   4 : queen
        *   5 : king
        *
        *   WHITE SIDE
        *   6 : pawn
        *   7 : rook
        *   8 : bishop
        *   9 : knight
        *   10 : queen
        *   11 : king
        *
        *   ELSE
        *
        *   12 : EMPTY
        *
        * */

        //Order of pawns
        int[] pawnListB = {1,3,2,4,5,2,3,1};
        int[] pawnListW = {7,9,8,10,11,8,9,7};

        for (int i = 0; i<8;i++){
            chessGrid[i][0].setValue(pawnListB[i]);
            chessGrid[i][7].setValue(pawnListW[i]);
        }
        for (int i = 0; i<8;i++){
            chessGrid[i][1].setValue(0);
            chessGrid[i][6].setValue(6);
        }
        for (int i = 0; i<8;i++){
            chessGrid[i][2].setValue(12);
            chessGrid[i][3].setValue(12);
            chessGrid[i][4].setValue(12);
            chessGrid[i][5].setValue(12);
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

        return chessGrid[x][y];
    }

    /**
     *
     * @param x
     * @param y
     * @return
     */
    public Square getCellAt(int x , int y ){
        return chessGrid[x][y];
    }

    /**
     *  @param x
     * @param y
     */
    public void click(int x , int y, boolean val) {
        //to reimplement
        getCellAt(x, y).setClicked();

        Positions positions = new Positions(chessGrid);
        List<int[]> moveList = Positions.getMoveList(chessGrid[x][y]);

            if(val) {

                Log.e("InnerLength:", String.valueOf(moveList.size()));
                for (int i = 0; i < moveList.size(); i++) {
                    int[] possible = moveList.get(i);

                    Log.e("posssss",String.valueOf(possible[0]));
                    Log.e("posssss",String.valueOf(possible[1]));

                    getCellAt(possible[0], possible[1]).setPossible(true);


                }


                for (int i = 0; i <= 7; i++) {
                    for (int j = 0; j <= 7; j++) {
                        if (getCellAt(i, j).getPossible()) {
                            click(i, j, false);
                        }
                    }

                }
            }




        //from here we do have a new list of possibilities


        //check game status
    }


    /**
     *
     * @return
     */
    private boolean checkEnd(){
        //TO REIMPLEMENT
        return false;
    }

    public String whosTurn(){
        if (roundCount%2 == 0){
            return "black";
        }else{
            return "white";
        }
    }

}

