package puech.moussat.netchess.utilities;

/**
 * Created by Ken on 06/12/2017.
 */

/**
 * Minesweeper
 *
 * This class displays the Minefield generated in console view
 *
 * @author  Ken Moussat
 * @version 1.0
 * @since   2017-10-22
 */

import android.util.Log;


public class DisplayBoard {

    /**
     *
     * @param grid
     * @param width
     * @param height
     */
    public static void print( final int[][] grid , final int width , final int height ){
        for( int x = 0 ; x < width ; x++ ){
            String printedText = "| ";
            for( int y = 0 ; y < height ; y++ ){
                printedText += String.valueOf(grid[x][y]).replace("-1", "M") + " | ";
            }
            Log.e("",printedText);
        }
    }
}
