package puech.moussat.netchess.views.Board;

/**
 * Created by Ken on 06/12/2017.
 */

/**
 * Minesweeper
 *
 * This class sets the Adapter for the Gridview containing the Minefield
 *
 * @author  Ken Moussat
 * @version 1.0
 * @since   2017-10-22
 */

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;

import puech.moussat.netchess.ChessEngine;

//import ken.moussat.minesweeper.ChessEngine;

public class TableGrid extends GridView{

    /**
     *
     * @param context
     * @param attrs
     */
    public TableGrid(Context context , AttributeSet attrs){
        super(context,attrs);

        ChessEngine.getInstance().createGrid(context);

        setNumColumns(ChessEngine.WIDTH);
        setAdapter(new GridAdapter());
    }


    /**
     *
     * @param widthMeasureSpec
     * @param heightMeasureSpec
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }


    private class GridAdapter extends BaseAdapter {

        /**
         *
         * @return
         */
        @Override
        public int getCount() {
            return ChessEngine.getInstance().WIDTH * ChessEngine.getInstance().HEIGHT;
        }

        /**
         *
         * @param position
         * @return
         */
        @Override
        public Object getItem(int position) {
            return null;
        }

        /**
         *
         * @param position
         * @return
         */
        @Override
        public long getItemId(int position) {
            return 0;
        }

        /**
         *
         * @param position
         * @param convertView
         * @param parent
         * @return
         */
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            return ChessEngine.getInstance().getCellAt(position);
        }
    }
}

