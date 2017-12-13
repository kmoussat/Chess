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
import android.util.Log;
import android.view.View;

import puech.moussat.netchess.R;
//import ken.moussat.minesweeper.MainActivity;
//import ken.moussat.minesweeper.ChessEngine;

/**
 * Created by Marcell on 2016. 04. 14..
 */
public class Square extends puech.moussat.netchess.views.Board.BaseSquare implements View.OnClickListener , View.OnLongClickListener{

    // Text font size for numbers
    private static float TEXT_HEIGHT_RATIO = 0.42f;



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

        launchClickEngineShort();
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
        Log.d("Minesweeper" , "Cell::onDraw");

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
        Rect r = new Rect(0,0, 120, 120);
        paint.setStyle(Paint.Style.FILL);
        //diference between 2 cases
        if (getIdSquare()%2 == 0){
            paint.setColor(getResources().getColor(R.color.board1));
        }else{
            paint.setColor(getResources().getColor(R.color.board2));
        }
        

        canvas.drawRect(r, paint);

    }

}
