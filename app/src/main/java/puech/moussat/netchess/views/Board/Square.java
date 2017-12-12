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
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.Log;
import android.view.View;
//import ken.moussat.minesweeper.MainActivity;
//import ken.moussat.minesweeper.ChessEngine;

/**
 * Created by Marcell on 2016. 04. 14..
 */
public class Square extends puech.moussat.netchess.views.Board.BaseSquare implements View.OnClickListener , View.OnLongClickListener{

    // Text font size for numbers
    private static float TEXT_HEIGHT_RATIO = 0.42f;



    public Square(Context context , int x , int y ){
        super(context);

        setPosition(x,y);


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


        Paint paint = new Paint();
        Paint textpaint = new Paint();

        Rect r = new Rect(10, 10, 100, 100);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.BLACK);
        canvas.drawRect(r, paint);

        // border
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        canvas.drawRect(r, paint);

    }

}
