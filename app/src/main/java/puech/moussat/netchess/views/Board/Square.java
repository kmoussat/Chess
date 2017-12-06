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

import puech.moussat.netchess.ChessEngine;
import puech.moussat.netchess.MainActivity;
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
        if(MainActivity.getMarkvalue() == 0){
            ChessEngine.getInstance().flag( getXPos() , getYPos() );
        }else
        {
            ChessEngine.getInstance().click( getXPos(), getYPos() );
        }
    }

    /**
     *
     */
    public void launchClickEngineShort(){
        if(MainActivity.getMarkvalue() == 0){
            ChessEngine.getInstance().click( getXPos(), getYPos() );
        }else
        {
            ChessEngine.getInstance().flag( getXPos() , getYPos() );
        }
    }

    /**
     *
     * @param canvas
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Log.d("Minesweeper" , "Cell::onDraw");
        drawButton(canvas);


        if (!isRevealed() && isFlagged()) {
            drawFlag(canvas);
        } else {
            if (isClicked()) {
                if (getValue() == -1 && !isExploded()) {
                    drawBombExploded(canvas);
                    setExploded();
                } else {
                    drawNumber(canvas);
                }
            }
        }

    }

    /**
     *
     * @param canvas
     */
    private void drawBombExploded(Canvas canvas ){
        Paint paint = new Paint();
        Rect r = new Rect(10, 10, 100, 100);
        Paint textpaint = new Paint();

        int cheight = r.height();

        int xPos = (canvas.getWidth() / 2);
        int yPos = (int) ((canvas.getHeight() / 2) - ((textpaint.descent() + textpaint.ascent()) / 2)) ;
        //((textPaint.descent() + textPaint.ascent()) / 2) is the distance from the baseline to the center.

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.RED);
        canvas.drawRect(r, paint);

        // border
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        canvas.drawRect(r, paint);

        textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
        textpaint.setColor(Color.BLACK);

        canvas.drawText("M", xPos, yPos, textpaint);
    }

    /**
     *
     * @param canvas
     */
    private void drawFlag( Canvas canvas ){
        Paint paint = new Paint();
        Paint textpaint = new Paint();

        Rect r = new Rect(10, 10, 100, 100);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.YELLOW);
        canvas.drawRect(r, paint);

        // border
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        canvas.drawRect(r, paint);
    }

    /**
     *
     * @param canvas
     */
    private void drawButton(Canvas canvas ){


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

    /**
     *
     * @param canvas
     */
    private void drawNormalBomb(Canvas canvas ){
        Paint paint = new Paint();
        Rect r = new Rect(10, 10, 100, 100);
        Paint textpaint = new Paint();

        int cheight = r.height();

        int xPos = (canvas.getWidth() / 2);
        int yPos = (int) ((canvas.getHeight() / 2) - ((textpaint.descent() + textpaint.ascent()) / 2)) ;
        //((textPaint.descent() + textPaint.ascent()) / 2) is the distance from the baseline to the center.

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.GRAY);
        canvas.drawRect(r, paint);

        // border
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        canvas.drawRect(r, paint);

        textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
        textpaint.setColor(Color.BLACK);

        canvas.drawText("M", xPos, yPos, textpaint);
    }

    /**
     *
     * @param canvas
     */
    private void drawNumber( Canvas canvas ){
        //Drawable drawable = null;
        Paint paint = new Paint();
        Rect r = new Rect(10, 10, 100, 100);
        Paint textpaint = new Paint();

        int cheight = r.height();

        int xPos = (canvas.getWidth() / 2);
        int yPos = (int) ((canvas.getHeight() / 2) - ((textpaint.descent() + textpaint.ascent()) / 2)) ;
        //((textPaint.descent() + textPaint.ascent()) / 2) is the distance from the baseline to the center.

        switch (getValue() ){
            case 0:


                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);



                break;
            case 1:

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.BLUE);

                canvas.drawText("1", xPos, yPos, textpaint);
                break;
            case 2:

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.GREEN);

                canvas.drawText("2", xPos, yPos, textpaint);
                break;
            case 3:

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.YELLOW);

                canvas.drawText("3", xPos, yPos, textpaint);
                break;
            case 4:

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.RED);

                canvas.drawText("4", xPos, yPos, textpaint);
                break;
            case 5:
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.RED);

                canvas.drawText("5", xPos, yPos, textpaint);
                break;
            case 6:
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.RED);

                canvas.drawText("6", xPos, yPos, textpaint);
                break;
            case 7:
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.RED);

                canvas.drawText("7", xPos, yPos, textpaint);
                break;
            case 8:
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.GRAY);
                canvas.drawRect(r, paint);

                // border
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(Color.WHITE);
                canvas.drawRect(r, paint);

                textpaint.setTextSize(cheight * TEXT_HEIGHT_RATIO);
                textpaint.setColor(Color.RED);

                canvas.drawText("8", xPos, yPos, textpaint);
                break;
        }

    }

}
