package puech.moussat.netchess.utilities;

/**
 * Created by Ken on 06/12/2017.
 */

/**
 * Minesweeper
 *
 * This class generates the Chess Board
 *
 * Squares are drawn using the Canvas package.
 *
 * @author  Ken Moussat
 * @version 1.0
 * @since   2017-10-22
 */

import java.util.Random;

public class GenerateBoard {

    /**
     * @param width
     * @param height
     * @return
     */
    public static int[][] generate(final int width, final int height) {
        // Random for generating numbers
        Random r = new Random();

        int[][] grid = new int[width][height];
        for (int x = 0; x < width; x++) {
            grid[x] = new int[height];
        }

        return grid;
    }
}



