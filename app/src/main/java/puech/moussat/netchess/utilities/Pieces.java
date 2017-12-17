package puech.moussat.netchess.utilities;

/**
 * Created by Ken on 15/12/2017.
 */

public class Pieces {
   int x;
   int y;

   public Pieces(int cx, int cy){
       x = cx;
       y = cy;
   }

   public int getPieceX(){
       return x;
   }

   public int getPieceY(){
       return y;
   }
}
