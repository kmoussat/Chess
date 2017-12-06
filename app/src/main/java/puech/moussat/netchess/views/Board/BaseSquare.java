package puech.moussat.netchess.views.Board;

/**
 * Created by Ken on 06/12/2017.
 */

/**
 * Minesweeper
 *
 * This class gets and sets the values of a square in the gridview containing the minefield.
 *
 * @author  Ken Moussat
 * @version 1.0
 * @since   2017-10-22
 */

import android.content.Context;
import android.view.View;
import puech.moussat.netchess.ChessEngine;


public abstract class BaseSquare extends View {

    private int value;
    private boolean isBomb;
    private boolean isRevealed;
    private boolean isClicked;
    private boolean isFlagged;
    private boolean isExploded;

    private int x , y;
    private int position;

    /**
     *
     * @param context
     */
    public BaseSquare(Context context ){
        super(context);
    }

    /**
     *
     * @return
     */
    public int getValue() {
        return value;
    }

    /**
     *
     * @param value
     */
    public void setValue(int value) {
        isBomb = false;
        isRevealed = false;
        isClicked = false;
        isFlagged = false;
        isExploded = false;

        if( value == -1 ){
            isBomb = true;
        }

        this.value = value;
    }

    /**
     *
     * @return
     */
    public boolean isBomb() {
        return isBomb;
    }

    /**
     *
     * @param bomb
     */
    public void setBomb(boolean bomb) {
        isBomb = bomb;
    }

    /**
     *
     * @return
     */
    public boolean isExploded(){
        return isExploded;
    }

    /**
     *
     */
    public void setExploded(){
        this.isExploded = true;

    }

    /**
     *
     * @return
     */
    public boolean isRevealed() {
        return isRevealed;
    }

    /**
     *
     */
    public void setRevealed() {
        isRevealed = true;
        invalidate();
    }

    /**
     *
     * @return
     */
    public boolean isClicked() {
        return isClicked;
    }

    /**
     *
     */
    public void setClicked() {
        this.isClicked = true;
        this.isRevealed = true;

        invalidate();
    }

    /**
     *
     * @return
     */
    public boolean isFlagged() {
        return isFlagged;
    }

    /**
     *
     * @param flagged
     */
    public void setFlagged(boolean flagged) {
        isFlagged = flagged;
    }

    /**
     *
     * @return
     */
    public int getXPos() {
        return x;
    }

    /**
     *
     * @return
     */
    public int getYPos() {
        return y;
    }

    /**
     *
     * @return
     */
    public int getPosition() {
        return position;
    }

    /**
     *
     * @param x
     * @param y
     */
    public void setPosition( int x , int y ){
        this.x = x;
        this.y = y;

        this.position = y * ChessEngine.WIDTH + x;

        invalidate();
    }

}
