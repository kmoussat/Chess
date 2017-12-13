package puech.moussat.netchess.utilities;

import java.util.ArrayList;
import java.util.List;

import puech.moussat.netchess.views.Board.Square;

/**
 * Created by Paul on 13/12/2017.
 */

public class Positions {

    private Square[][] chessGrid;
    private List<int[]> listCoorddonates = new ArrayList<>();

    public Positions(Square[][] chessGrid){
        this.chessGrid = chessGrid;
    }

    //Return a list of possible move coordonates
    // param value is the type of pawn
    public List<int[]> getMoveList(Square pawn){


        if (pawn.getValue() == 12) {
            listCoorddonates = new ArrayList<>();
            return listCoorddonates;
        }
        else{
            /*
            * each function in the switch case will fill or not the possibilities of move
            * */
            switch (pawn.getValue()){
                case 0:
                    //check if pawn is still movable
                    if (pawn.getYPos() != 7){
                        getBpawn(pawn);
                    }
                    break;
                case 1:
                    break;
                case 2:
                    break;
                case 3:
                    break;
                case 4:
                    break;
                case 5:
                    break;
                case 6:
                    break;
                case 7:
                    break;
                case 8:
                    break;
                case 9:
                    break;
                case 10:
                    break;
                case 11:
                    break;
            }

            return listCoorddonates;

        }

    }
    private int getStatus(int x, int y){
        /*
        * return 0 if white
        * return 1 if black
        * return 2 if empty
        * */
        if (chessGrid[x][y].getValue()<6){
            //then black
            return 1;
        }else if (chessGrid[x][y].getValue() == 12){
            //then empty
            return 2;
        }else{
            //then white
            return 0;
        }

    }

    private void getBpawn(Square pawn){

        if (pawn.getXPos() == 0){
            //Then only 2 possibility, because pawn is all left
            int[] pos1 = {pawn.getXPos(),pawn.getYPos()+1}; //down
            int[] pos2 = {pawn.getXPos()+1,pawn.getYPos()+1}; //down+right

            //definition of the status of designated square
            int status = getStatus(pos1[0],pos1[1]);
            if ( status == 0 || status == 2){
                //then case occupied by an ennemy or empty -> move possible
                listCoorddonates.add(pos1);
            }

            //same for second position
            status = getStatus(pos2[0],pos2[1]);
            if ( status == 0 || status == 2){
                listCoorddonates.add(pos2);
            }

        }
        else if (pawn.getXPos() == 7){
            //Then only 2 possibility, because pawn is all right

            int[] pos1 = {pawn.getXPos(),pawn.getYPos()+1}; //down
            int[] pos2 = {pawn.getXPos()-1,pawn.getYPos()+1}; //down + left
            //definition of the status of designated square
            int status = getStatus(pos1[0],pos1[1]);
            if ( status == 0 || status == 2){
                //then case occupied by an ennemy or empty -> move possible
                listCoorddonates.add(pos1);
            }
            //same for second position
            status = getStatus(pos2[0],pos2[1]);
            if ( status == 0 || status == 2){
                listCoorddonates.add(pos2);
            }
        }
        else{
            //Regular 3 possibility
            int[] pos1 = {pawn.getXPos(),pawn.getYPos()+1}; //down
            int[] pos2 = {pawn.getXPos()-1,pawn.getYPos()+1}; //down+left
            int[] pos3 = {pawn.getXPos()+1,pawn.getYPos()+1}; //down+right

            int status = getStatus(pos1[0],pos1[1]);
            if ( status == 0 || status == 2){
                //then case occupied by an ennemy or empty -> move possible
                listCoorddonates.add(pos1);
            }
            //same for second position
            status = getStatus(pos2[0],pos2[1]);
            if ( status == 0 || status == 2){
                listCoorddonates.add(pos2);
            }
            //same for third position
            status = getStatus(pos3[0],pos3[1]);
            if ( status == 0 || status == 2){
                listCoorddonates.add(pos3);
            }


        }
    }



}
