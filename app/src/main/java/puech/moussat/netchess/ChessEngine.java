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

import java.util.ArrayList;
import java.util.List;

import puech.moussat.netchess.utilities.Chrono;
import puech.moussat.netchess.utilities.DisplayBoard;
import puech.moussat.netchess.utilities.GenerateBoard;
import puech.moussat.netchess.utilities.Pieces;
import puech.moussat.netchess.utilities.Pos;
import puech.moussat.netchess.views.Board.Square;

import static puech.moussat.netchess.MainActivity.setCurrentPlayer;


public class ChessEngine {
    private static ChessEngine instance;

    public static final int WIDTH = 8;
    public static final int HEIGHT = 8;

    private static Chrono chrono_P1;
    private static Chrono chrono_P2;

    // Player 1 is White / Player 2 is Black
    private int player = 1;

    private Context context;

    private static Square[][] chessGrid = new Square[WIDTH][HEIGHT];

    private static  int roundCount = 1;

    private static boolean canChangeRound = false;

    private int getRoundCount() {
        return roundCount;
    }
    public static void setRoundCount(int rC) {
        roundCount = rC;
    }

    /**
     *
     * @return
     */
    public static ChessEngine getInstance() {
        if( instance == null ){
            instance = new ChessEngine();
            setRoundCount(1);

            puech.moussat.netchess.utilities.Pos.setIsFirstRound(true);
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
                chessGrid[x][y].setValue(grid[x][y]);

//                chessGrid[x][y].invalidate();

                posIndicator++;
            }
            posIndicator++;
        }

        setPawns();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {

                click(i, j, false);

            }

        }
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
    public static Square getCellAt(int position) {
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
    public static Square getCellAt(int x , int y ){
        return chessGrid[x][y];
    }

    /**
     *  @param x
     * @param y
     */
    public void click(int x , int y, boolean val) {
        //to reimplement

        try {
            puech.moussat.netchess.MainActivity.setTNumber("Turn number: " + getRoundCount());
        }catch (Exception e){
            Log.e("Error",String.valueOf(e));
        }
        // Black and White
        int[] pawnList;
        boolean proceed = false;

        //Log.e("turn", String.valueOf(roundCount));
        if (roundCount%2 == 0){


            puech.moussat.netchess.MainActivity.setCurrentPlayer("black ");
            //Log.e("Black","Black");
            if(val){
                try{
                    if(getRoundCount() == 2){
                        chrono_P2 = new Chrono();
                        chrono_P2.start();
                        chrono_P1.pause();
                        puech.moussat.netchess.MainActivity.setT1("Time white: " + chrono_P1.getElapsedTimeTxt());
                        Log.e("Time White: ",chrono_P1.getElapsedTimeTxt());
                    }else{
                        chrono_P2.resume();
                        chrono_P1.pause();
                        puech.moussat.netchess.MainActivity.setT1("Time white: " + chrono_P1.getElapsedTimeTxt());
                        Log.e("Time White: ",chrono_P1.getElapsedTimeTxt());
                    }
                }catch (Exception e){
                    Log.e("Error",String.valueOf(e));
                }
            }



            player = 2;
            pawnList = new int[]{0, 1, 2, 3, 4, 5};
        }else{

            if(val) {
                try {
                    if (getRoundCount() == 1) {
                        chrono_P1 = new Chrono();
                        chrono_P1.start();
                    } else {
                        chrono_P1.resume();
                        chrono_P2.pause();
                        puech.moussat.netchess.MainActivity.setT2("Time black: " + chrono_P2.getElapsedTimeTxt());
                        Log.e("Time Black: ", chrono_P2.getElapsedTimeTxt());

                    }
                } catch (Exception e) {
                    Log.e("Error", String.valueOf(e));
                }
            }

            try{
                puech.moussat.netchess.MainActivity.setCurrentPlayer("white ");
            }catch (Exception e){
                Log.e("Error",String.valueOf(e));
            }
            player = 1;
            pawnList = new int[]{6, 7, 8, 9, 10, 11};

           // Log.e("White","White");
        }



        //Log.e("RoundCount",String.valueOf(roundCount));

        getCellAt(x, y).setClicked();




        boolean source_detected = false;
        boolean possible_detected = false;
        boolean destination_detected = false;
        Pieces src = new Pieces(-1,-1);


            if (val) {

                // check First Click
                for (int i = 0; i <= 7; i++) {
                    for (int j = 0; j <= 7; j++) {
                        if (getCellAt(i, j).getSource()) {
                            source_detected = true;
                            src = new Pieces(i, j);
                        }
                        if (getCellAt(i, j).getPossible()) {
                            possible_detected = true;
                        }
                    }

                }
                Log.e("================", "============");

                Log.e("sx", String.valueOf(x));
                Log.e("sy", String.valueOf(y));
                Log.e("SquareID", String.valueOf(getCellAt(x, y).getIdSquare()));
                Log.e("source", String.valueOf(source_detected));
                Log.e("possible", String.valueOf(possible_detected));


                if (source_detected && possible_detected) {
                    Log.e("First","OPTION");
                    if (!getCellAt(x, y).getSource() && getCellAt(x, y).getPossible()) {
                        destination_detected = true;
                        getCellAt(x, y).setDestination(true);
                        int id = getCellAt(src.getPieceX(), src.getPieceY()).getIdSquare();
                        getCellAt(x, y).setIdSquare(id);
                        getCellAt(src.getPieceX(), src.getPieceY()).setIdSquare(12);

                        for (int i = 0; i <= 7; i++) {
                            for (int j = 0; j <= 7; j++) {
                                getCellAt(i, j).setSource(false);
                                getCellAt(i, j).setPossible(false);
                                getCellAt(i, j).setDestination(false);
                            }

                        }

                        roundCount = roundCount + 1;

                        if(roundCount > 2){
                            puech.moussat.netchess.utilities.Pos.setIsFirstRound(false);
                        }

                    }
                } else{

                    Log.e("Second","OPTION");

                    for(int pl = 0; pl < pawnList.length; pl++){
                        if(getCellAt(x,y).getIdSquare() == pawnList[pl]){
                            proceed = true;
                        }
                    }

                    Log.e("Proceed",String.valueOf(proceed));
                    if(proceed) {

                        Pos positions = new Pos(chessGrid);
                        List<int[]> moveList = Pos.getMoveList(chessGrid[x][y]);

                        Log.e("InnerLength:", String.valueOf(moveList.size()));

                        if (moveList.size() > 0) {
                            getCellAt(x, y).setSource(true);

                            Log.e("InnerLength:", String.valueOf(moveList.size()));
                            for (int i = 0; i < moveList.size(); i++) {
                                int[] possible = moveList.get(i);

                                Log.e("posssss", String.valueOf(possible[0]));
                                Log.e("posssss", String.valueOf(possible[1]));

                                getCellAt(possible[0], possible[1]).setPossible(true);


                            }
                        }
                    }


                }

                Log.e("destination", String.valueOf(destination_detected));


                for (int i = 0; i <= 7; i++) {
                    for (int j = 0; j <= 7; j++) {
                        click(i, j, false);
                    }

                }


            }


            if(getRoundCount() > 2 && val == true) {


                boolean stalemate = isPat(chessGrid);

                if(stalemate){
                    Toast.makeText(context, "Stalemate! No winners!",
                            Toast.LENGTH_LONG).show();

                    for (int i = 0; i <= 7; i++) {
                        for (int j = 0; j <= 7; j++) {
                            getCellAt(i, j).invalidate();
                        }

                    }
                }else{
                    Log.e("StalemateCheck","Nothing to declare");
                }
                // Check and CheckMate Checks
                try {
                    int checkendblack = checkEndBlack();
                    int checkendwhite = checkEndWhite();

                    if (checkendblack == 1) {
                        Toast.makeText(context, "Black checked!",
                                Toast.LENGTH_LONG).show();
                    } else if (checkendblack == 2) {
                        Toast.makeText(context, "Black checkmated! White wins!",
                                Toast.LENGTH_LONG).show();
                        for (int i = 0; i <= 7; i++) {
                            for (int j = 0; j <= 7; j++) {
                                getCellAt(i, j).invalidate();
                            }

                        }
                    } else{
                        Log.e("BlackCheck","Nothing to declare");
                    }

                    if (checkendwhite == 1) {
                        Toast.makeText(context, "White checked!",
                                Toast.LENGTH_LONG).show();
                    } else if (checkendwhite == 2) {
                        Toast.makeText(context, "White checkmated! Black wins!",
                                Toast.LENGTH_LONG).show();
                        for (int i = 0; i <= 7; i++) {
                            for (int j = 0; j <= 7; j++) {
                                getCellAt(i, j).invalidate();
                            }

                        }
                    }
                    else{
                        Log.e("WhiteCheck","Nothing to declare");
                    }
                }catch(Exception e){
                    Log.e("Error",String.valueOf(e));
                }
            }


    }



    /**
     *
     * @return
     */
    private static int checkEndBlack() {

        /**
         * Method to call in beginning of each turn
         *
         * return 0 if no end
         * return 1 if chec
         * return 2 if checkmate
         *
         */
        int x_black_king = -1;
        int y_black_king = -1;


        for (int i = 0; i <= 7; i++) {
            for (int j = 0; j <= 7; j++) {
                if(getCellAt(i,j).getIdSquare() == 5){
                    x_black_king = i;
                    y_black_king = j;
                }
            }
        }

        for (int i = 0; i <= 7; i++) {
            for (int j = 0; j <= 7; j++) {
                if(getCellAt(i,j).getIdSquare() > 5 && getCellAt(i,j).getIdSquare() != 12){
                    List<int[]> moveList = Pos.getMoveList(chessGrid[i][j]);
                    if(moveList.size() > 0) {
                        for (int k = 0; k < moveList.size(); k++) {
                            int[] pos = moveList.get(k);
                            if (pos[0] == x_black_king && pos[1] == y_black_king) {
                                if (whosTurn().equals("black")) {
                                    //check

                                    return 1;
                                } else {
                                    //check mate
                                    return 2;
                                }
                            }
                        }
                    }
                }

            }

        }

        return 0;
    }


    /**
     *
     * @return
     */
    private static int checkEndWhite() {

        /**
         * Method to call in beginning of each turn
         *
         * return 0 if no end
         * return 1 if chec
         * return 2 if checkmate
         *
         */
        int x_white_king = -1;
        int y_white_king = -1;


        for (int i = 0; i <= 7; i++) {
            for (int j = 0; j <= 7; j++) {
                if(getCellAt(i,j).getIdSquare() == 11){
                    x_white_king = i;
                    y_white_king = j;
                }
            }
        }

        for (int i = 0; i <= 7; i++) {
            for (int j = 0; j <= 7; j++) {
                if(getCellAt(i,j).getIdSquare() < 6 && getCellAt(i,j).getIdSquare() != 12){
                    List<int[]> moveList = Pos.getMoveList(chessGrid[i][j]);
                    if(moveList.size() > 0) {
                        for (int k = 0; k < moveList.size(); k++) {
                            int[] pos = moveList.get(k);
                            if (pos[0] == x_white_king && pos[1] == y_white_king) {
                                if (whosTurn().equals("white")) {
                                    //check
                                    return 1;
                                } else {
                                    //check mate
                                    return 2;
                                }
                            }
                        }
                    }
                }

            }

        }

        return 0;
    }

    private static String whosTurn(){
        if (roundCount%2 == 0){
            setCurrentPlayer("black ");
            return "black";
        }else{
            setCurrentPlayer("white ");
            return "white";
        }
    }

    //50 moves rule -> null ask ?

//checkmate impossible
// 1 - king vs king
// 2 - king & Bishop vs king
// 3 - king & knight vs king
// 4 - king & bishop vs king & bishop

    public static boolean isPat(Square[][] chessGrid){


        int countB = 0, countW = 0;
        List<Square> remainingBlack = new ArrayList<>();
        List<Square> remainingWhite = new ArrayList<>();


        for (int i = 0; i<8;i++){
            for (int j = 0; j<8;j++){

                //Counting remainning piece to conditions
                if (chessGrid[i][j].getValue() < 6) {
                    countB++;
                    if (chessGrid[i][j].getValue() == 2 || chessGrid[i][j].getValue() == 3) {
                        remainingBlack.add(chessGrid[i][j]);
                    }
                }
                if (chessGrid[i][j].getValue() > 5 && chessGrid[i][j].getValue() < 12) {
                    countW++;
                    if (chessGrid[i][j].getValue() == 8 || chessGrid[i][j].getValue() == 9) {
                        remainingBlack.add(chessGrid[i][j]);
                    }
                }

                //getting remaining values


            }
        }

        if (countW < 3 && countB <3) {
            //The king isn't count in the list

            if ( remainingBlack.size() == 0 && remainingWhite.size() == 0 ) {
                //Only two king remaining
                return true;
            }

            if (remainingBlack.size() == 0 && remainingWhite.size() == 1) {
                //king vs king and bishop
                if (remainingWhite.get(0).getIdSquare() == 8 || remainingWhite.get(0).getIdSquare() == 9) {
                    return true;
                }
            }

            if (remainingWhite.size() == 0 && remainingBlack.size() == 1) {
                //king vs king and bishop REVERSE TEAM
                if (remainingBlack.get(0).getIdSquare() == 3 || remainingBlack.get(0).getIdSquare() == 2) {
                    return true;
                }
            }

            if( remainingWhite.size() == 1 && remainingWhite.size() == 1){
                //king + bishop vs king + bishop
                if (remainingWhite.get(0).getIdSquare() == 8 && remainingBlack.get(0).getIdSquare() == 2) {
                    return true;
                }
            }


        }else{
            return false;
        }

        return false;
    }

}

