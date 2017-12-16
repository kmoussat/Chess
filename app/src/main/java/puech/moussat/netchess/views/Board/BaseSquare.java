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
    private boolean isSource;
    private boolean isDestination;
    private boolean isClicked;
    private boolean isPossible;

    private int x , y;
    private int position;

    public void setSource(boolean val){
        isSource = val;
    }

    public boolean getSource(){
        return isSource;
    }

    public void setDestination(boolean val){
        isDestination = val;
    }

    public boolean getDestination(){
        return isDestination;
    }

    public int getIdSquare() {
        return idSquare;
    }

    public void setIdSquare(int idSquare) {
        this.idSquare = idSquare;
    }

    public void setPossible(boolean val){
        isPossible = val;
    }

    public boolean getPossible(){
        return isPossible;
    }


    private int idSquare;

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
        isClicked = false;
        isPossible = false;
        isSource = false;
        isDestination = false;
        this.value = value;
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
        invalidate();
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
