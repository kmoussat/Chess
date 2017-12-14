package puech.moussat.netchess.views.Board;

/**
 * Created by Ken on 06/12/2017.
 */

/**
 * Minesweeper
 *
 * This class draws the squares inside the gridview which contains the minefield.
 * It implements a simple and a long click option.
 *
 * Squares are drawn using the Canvas package.
 *
 * @author  Ken Moussat
 * @version 1.0
 * @since   2017-10-22
 */

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.support.v4.content.ContextCompat;
import android.util.Log;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import puech.moussat.netchess.ChessEngine;
import puech.moussat.netchess.MainActivity;
import puech.moussat.netchess.R;
//import ken.moussat.minesweeper.MainActivity;
//import ken.moussat.minesweeper.ChessEngine;

/**
 * Created by Marcell on 2016. 04. 14..
 */
public class Square extends puech.moussat.netchess.views.Board.BaseSquare implements View.OnClickListener , View.OnLongClickListener{

    // Text font size for numbers
    private static float TEXT_HEIGHT_RATIO = 0.42f;
    private static int posY;
    private static int posX;
    private static int selectedPiece;
    private static List<int[]> moveList = new ArrayList<>();

    public Square(Context context , int x , int y, int idSquare ){
        super(context);

        setPosition(x,y);
        setIdSquare(idSquare);

        setOnClickListener(this);
        setOnLongClickListener(this);
    }

    /**
     * Measure the length of the grid.
     *
     * @param widthMeasureSpec
     * @param heightMeasureSpec
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, widthMeasureSpec);
    }

    /**
     * Simple click
     *
     * @param v
     */
    @Override
    public void onClick(View v) {
        moveList = new ArrayList<>();
        moveList = ChessEngine.getInstance().click(getXPos(), getYPos(), true);
        Log.e("BPos",String.valueOf(getPosition()));
        posY = getYPos();
        posX = getXPos();
        selectedPiece = getIdSquare();
        Log.e("XPos",String.valueOf(posX));
        Log.e("YPos",String.valueOf(posY));
        Log.e("idSquare", String.valueOf(getIdSquare()));
        Log.e("mv_list", String.valueOf(moveList.size()));
        /*for(int i = 0; i < moveList.size(); i++ ){
            int[] x = moveList.get(i);
            Log.e("InnerLength:", String.valueOf(x.length));
            for (int aX : x) {
                Log.e("MV:" + i, String.valueOf(aX));
            }
        }*/
        //launchClickEngineShort();
    }

    /**
     * Long click
     *
     * @param v
     * @return
     */
    @Override
    public boolean onLongClick(View v) {
        launchClickEngineLong();

        return true;
    }


    /**
     *
     */
    public void launchClickEngineLong(){

    }

    /**
     *
     */
    public void launchClickEngineShort(){

    }

    /**
     *
     * @param canvas
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Log.d("Chess Board" , "Cell::onDraw");


        /*
        * Value Table (Square.value)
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
        Paint paint = new Paint();
        Rect r = new Rect(0, 0, getWidth(), getHeight());

        if(MainActivity.getGameInit() == false) {

            paint.setStyle(Paint.Style.FILL);
            //diference between 2 cases

            if (getYPos() % 2 == 0) {
                if (getPosition() % 2 == 0) {

                    paint.setColor(getResources().getColor(R.color.board1));
                    //drawBlackKnight(canvas);

                } else {
                    paint.setColor(getResources().getColor(R.color.board2));
                }
            } else {
                if (getPosition() % 2 == 0) {
                    paint.setColor(getResources().getColor(R.color.board2));

                } else {
                    paint.setColor(getResources().getColor(R.color.board1));
                }
            }


            canvas.drawRect(r, paint);

            //Log.e("id",String.valueOf(getPosition()));
            setPossible(false);
            // Black pieces - Always on top
            if (getPosition() == 0 || getPosition() == 7) {
                drawBlackRook(canvas);
                setIdSquare(1);
            }else if (getPosition() == 1 || getPosition() == 6) {
                drawBlackKnight(canvas);
                setIdSquare(3);
            }else if (getPosition() == 2 || getPosition() == 5) {
                drawBlackBishop(canvas);
                setIdSquare(2);
            }else if (getPosition() == 3) {
                drawBlackKing(canvas);
                setIdSquare(5);
            }else if(getPosition() == 4) {
                drawBlackQueen(canvas);
                setIdSquare(4);
            }else if (getPosition() > 7 && getPosition() < 16) {
                drawBlackPawn(canvas);
                setIdSquare(0);
            }
            // White Pieces - Always down
            else if (getPosition() > 47 && getPosition() < 56) {
                drawWhitePawn(canvas);
                setIdSquare(6);
            }else if (getPosition() == 56 || getPosition() == 63) {
                drawWhiteRook(canvas);
                setIdSquare(7);
            }else if (getPosition() == 57 || getPosition() == 62) {
                drawWhiteKnight(canvas);
                setIdSquare(9);
            }else if (getPosition() == 58 || getPosition() == 61) {
                drawWhiteBishop(canvas);
                setIdSquare(8);
            }else if (getPosition() == 59) {
                drawWhiteKing(canvas);
                setIdSquare(11);
            }else if (getPosition() == 60) {
                drawWhiteQueen(canvas);
                setIdSquare(10);
            }else{
                setIdSquare(12);
            }



        /*if(isClicked()){
            Log.e("cl",String.valueOf(isClicked()));
            //setClicked();

            drawBlackQueen(canvas);


        }*/

        /*
        if(getXPos() == (posX + 1) && getYPos() == (posY + 1)){
            drawBlackQueen(canvas);
        }
        */
            if(getPosition() >= 63) {
                MainActivity.setGameInit(true);
            }
        }else{

            if (getYPos() % 2 == 0) {
                if (getPosition() % 2 == 0) {

                    paint.setColor(getResources().getColor(R.color.board1));
                    //drawBlackKnight(canvas);

                } else {
                    paint.setColor(getResources().getColor(R.color.board2));
                }
            } else {
                if (getPosition() % 2 == 0) {
                    paint.setColor(getResources().getColor(R.color.board2));

                } else {
                    paint.setColor(getResources().getColor(R.color.board1));
                }
            }


            canvas.drawRect(r, paint);

            Log.e("Chess Board" , "Cell::onDraw");






            if(getIdSquare() == 0){
                drawBlackPawn(canvas);
            }else if(getIdSquare() == 1){
                drawBlackRook(canvas);
            }else if(getIdSquare() == 2){
                drawBlackBishop(canvas);
            }else if(getIdSquare() == 3){
                drawBlackKnight(canvas);
            }else if(getIdSquare() == 4){
                drawBlackQueen(canvas);
            }else if(getIdSquare() == 5){
                drawBlackKing(canvas);
            }else if(getIdSquare() == 6){
                drawWhitePawn(canvas);
            }else if(getIdSquare() == 7){
                drawWhiteRook(canvas);
            }else if(getIdSquare() == 8){
                drawWhiteBishop(canvas);
            }else if(getIdSquare() == 9){
                drawWhiteKnight(canvas);
            }else if(getIdSquare() == 10){
                drawWhiteQueen(canvas);
            }else if(getIdSquare() == 11){
                drawBlackKing(canvas);
            }else if(getPossible()){
                drawCircle(canvas);
            }
            Log.e("posssss",String.valueOf(getPossible()));





//            else{
//                drawNothing(canvas);
//            }


           // List<int[]> temp = puech.moussat.netchess.utilities.Positions.getMoveList(this);

            //execution handling



            //do nothing
        }





    }

//    private void drawNothing(Canvas canvas){
//        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_empty);
//        drawable.setBounds(0,0,getWidth(),getHeight());
//        drawable.draw(canvas);
//    }

    private void drawCircle(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_circle);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawBlackBishop(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_black_bishop);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawBlackKing(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_black_king);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawBlackKnight(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_black_knight);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawBlackPawn(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_black_pawn);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawBlackQueen(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_black_queen);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawBlackRook(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_black_rook);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }


    private void drawWhiteBishop(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_white_bishop);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawWhiteKing(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_white_king);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawWhiteKnight(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_white_knight);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawWhitePawn(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_white_pawn);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawWhiteQueen(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_white_queen);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

    private void drawWhiteRook(Canvas canvas ){
        Drawable drawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_white_rook);
        drawable.setBounds(0,0,getWidth(),getHeight());
        drawable.draw(canvas);
    }

}
