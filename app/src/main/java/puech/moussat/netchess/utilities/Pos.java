package puech.moussat.netchess.utilities;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import puech.moussat.netchess.views.Board.Square;

import static puech.moussat.netchess.ChessEngine.getCellAt;

/**
 * Created by Paul on 13/12/2017.
 */

public class Pos {

    private static Square[][] chessGrid;
    private static List<int[]> listCoorddonates = new ArrayList<>();

    public static boolean isIsFirstRound() {
        return isFirstRound;
    }

    public static void setIsFirstRound(boolean isFirstRound) {
        Pos.isFirstRound = isFirstRound;
    }

    //need to be correctly initialize
    private static boolean isFirstRound = false;



    public Pos(Square[][] chessGrid){
        this.chessGrid = chessGrid;
    }

    //Return a list of possible move coordonates
    // param value is the type of pawn
    public static List<int[]> getMoveList(Square pawn){

        listCoorddonates = new ArrayList<>();

        Log.e("pawn",String.valueOf(pawn.getIdSquare()));

        if (pawn.getIdSquare() == 12) {
            listCoorddonates.clear();
            return listCoorddonates;
        }
        else{
            /*
            * each function in the switch case will fill or not the possibilities of move
            * */
            listCoorddonates.clear();
            switch (pawn.getIdSquare()){
                case 0:
                    getBpawn(pawn);
                    break;
                case 1:
                    getBrook(pawn);
                    break;
                case 2:
                    getBbishop(pawn);
                    break;
                case 3:
                    getBknight(pawn);
                    break;
                case 4:
                    getBQueen(pawn);
                    break;
                case 5:
                    getBKing(pawn);
                    break;
                case 6:
                    getWpawn(pawn);
                    break;
                case 7:
                    getWrook(pawn);
                    break;
                case 8:
                    getWbishop(pawn);
                    break;
                case 9:
                    getWknight(pawn);
                    break;
                case 10:
                    getWQueen(pawn);
                    break;
                case 11:
                    getWKing(pawn);
                    break;
            }

            return listCoorddonates;


        }

    }

    //-----------UTILITIES---------------

    //say if a pawn can move to specific coordonate
    // x and y are the destination coordonate and value is the nature of the pawn to move



    //-----------MECHANISMS---------------

    //regular pawn can move one straight or one diagonal a head (left or right)
    //2 cases because they only go foward in their sens
    private static void getBpawn(Square pawn){


        if (isFirstRound){
            //Then only 2 possibility
            int[] pos1 = {pawn.getXPos(), pawn.getYPos() + 1}; //down
            int[] pos2 = {pawn.getXPos(), pawn.getYPos() + 2}; //down+1
            listCoorddonates.add(pos1);
            listCoorddonates.add(pos2);


        }else{
            try{
            if(pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(),pawn.getYPos()+1).getIdSquare() == 12) {
                int[] pos1 = {pawn.getXPos(), pawn.getYPos() + 1}; //down
                listCoorddonates.add(pos1);
            }
            }catch (Exception e){
                //do nothing
            }

            try {
                if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos() + 1, pawn.getYPos() + 1).getIdSquare() > 5 && getCellAt(pawn.getXPos() + 1, pawn.getYPos() + 1).getIdSquare() != 12) {
                    int[] pos = {pawn.getXPos() + 1, pawn.getYPos() + 1}; //down right enemy
                    listCoorddonates.add(pos);
                }
            }catch (Exception e){
                //do nothing
            }

            try{
            if(pawn.getYPos() <= 7 && getCellAt(pawn.getXPos()-1,pawn.getYPos()+1).getIdSquare() > 5 && getCellAt(pawn.getXPos()-1,pawn.getYPos()+1).getIdSquare() != 12){
                int[] pos = {pawn.getXPos() - 1, pawn.getYPos() + 1}; //down left enemy
                listCoorddonates.add(pos);
            }
            }catch (Exception e){
                //do nothing
            }


            //Is == 7 then black pawn cannot be moved

        }

    }
    private static void getWpawn(Square pawn){

        if (isFirstRound){
            //Then only 2 possibility
            int[] pos1 = {pawn.getXPos(), pawn.getYPos() - 1}; //up
            int[] pos2 = {pawn.getXPos(), pawn.getYPos() - 2}; //up+1
            listCoorddonates.add(pos1);
            listCoorddonates.add(pos2);


        }else{
            try{
            if(pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(),pawn.getYPos()-1).getIdSquare() == 12) {
                int[] pos1 = {pawn.getXPos(), pawn.getYPos() - 1}; //up
                listCoorddonates.add(pos1);
            }
            }catch (Exception e){
                //do nothing
            }

            try {
                if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos() + 1, pawn.getYPos() - 1).getIdSquare() < 6 && getCellAt(pawn.getXPos() + 1, pawn.getYPos() - 1).getIdSquare() != 12) {
                    int[] pos = {pawn.getXPos() + 1, pawn.getYPos() - 1}; //up right enemy
                    listCoorddonates.add(pos);
                }
            }catch (Exception e){
                //do nothing
            }

            try {
            if(pawn.getYPos() >= 0 && getCellAt(pawn.getXPos()-1,pawn.getYPos()-1).getIdSquare() < 6 && getCellAt(pawn.getXPos()-1,pawn.getYPos()-1).getIdSquare() != 12){
                int[] pos = {pawn.getXPos() - 1, pawn.getYPos() - 1}; //up left enemy
                listCoorddonates.add(pos);
            }
            }catch (Exception e){
                //do nothing
            }


        }
    }

    public static void getBknight(Square pawn){

        List<int[]> temp = new ArrayList<>();

        int pos1[] = {pawn.getXPos()-1,pawn.getYPos()-2};
        temp.add(pos1);
        int pos2[] = {pawn.getXPos()+1,pawn.getYPos()-2};
        temp.add(pos2);
        int pos3[] = {pawn.getXPos()+2,pawn.getYPos()-1};
        temp.add(pos3);
        int pos4[] = {pawn.getXPos()+2,pawn.getYPos()+1};
        temp.add(pos4);
        int pos5[] = {pawn.getXPos()+1,pawn.getYPos()+2};
        temp.add(pos5);
        int pos6[] = {pawn.getXPos()-1,pawn.getYPos()+2};
        temp.add(pos6);
        int pos7[] = {pawn.getXPos()-2,pawn.getYPos()-1};
        temp.add(pos7);
        int pos8[] = {pawn.getXPos()-2,pawn.getYPos()+1};
        temp.add(pos8);

        for(int i = 0; i < temp.size(); i++){
            int pos[] = temp.get(i);

            if (pos[0] >= 0){
                if (pos[0] <= 7){
                    if(pos[1] >= 0){
                        if(pos[1] <= 7) {
                            if(getCellAt(pos[0],pos[1]).getIdSquare() > 5 || getCellAt(pos[0],pos[1]).getIdSquare() == 12) {
                                Log.e("test " + i, "victory - x: " + String.valueOf(pos[0]) + " - y: " + String.valueOf(pos[1]));
                                listCoorddonates.add(pos);
                            }
                        }
                    }

                }
            }
        }


            //listCoorddonates.add(pos);


    }


    public static void getWknight(Square pawn){

        List<int[]> temp = new ArrayList<>();

        int pos1[] = {pawn.getXPos()-1,pawn.getYPos()-2};
        temp.add(pos1);
        int pos2[] = {pawn.getXPos()+1,pawn.getYPos()-2};
        temp.add(pos2);
        int pos3[] = {pawn.getXPos()+2,pawn.getYPos()-1};
        temp.add(pos3);
        int pos4[] = {pawn.getXPos()+2,pawn.getYPos()+1};
        temp.add(pos4);
        int pos5[] = {pawn.getXPos()+1,pawn.getYPos()+2};
        temp.add(pos5);
        int pos6[] = {pawn.getXPos()-1,pawn.getYPos()+2};
        temp.add(pos6);
        int pos7[] = {pawn.getXPos()-2,pawn.getYPos()-1};
        temp.add(pos7);
        int pos8[] = {pawn.getXPos()-2,pawn.getYPos()+1};
        temp.add(pos8);

        for(int i = 0; i < temp.size(); i++){
            int pos[] = temp.get(i);

            if (pos[0] >= 0){
                if (pos[0] <= 7){
                    if(pos[1] >= 0){
                        if(pos[1] <= 7) {
                            if(getCellAt(pos[0],pos[1]).getIdSquare() < 6 || getCellAt(pos[0],pos[1]).getIdSquare() == 12) {
                                Log.e("test " + i, "victory - x: " + String.valueOf(pos[0]) + " - y: " + String.valueOf(pos[1]));
                                listCoorddonates.add(pos);
                            }
                        }
                    }

                }
            }
        }

    }


    public static void getBrook(Square pawn){
        // down moves

        if(pawn.getYPos() != 7) {

            List<Integer> stopdown = new ArrayList<>();
            boolean isEnemyDown = false;
            boolean isNoFOFDown = false;

            for (int i = pawn.getYPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(pawn.getXPos(), i).getIdSquare()));
                if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    isEnemyDown = true;
                    Log.e("StatusDOWN", "Enemy");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    Log.e("StatusDOWN", "Friend");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 7 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopdown.add(i);
                    isNoFOFDown = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopdown.get(0)));

            if (stopdown.size() > 0) {
                for (int i = pawn.getYPos(); i < stopdown.get(0); i++) {
                    try {
                        if (isEnemyDown && !isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // up moves


        if(pawn.getYPos() != 0) {
            List<Integer> stopUp = new ArrayList<>();
            boolean isEnemyUp = false;
            boolean isNoFOFUp = false;

            for (int i = pawn.getYPos() - 1; i >= 0; i--) {
                if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    isEnemyUp = true;
                    Log.e("StatusUP", "Enemy");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    Log.e("StatusUP", "Friend");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 0 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopUp.add(i);
                    isNoFOFUp = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }

            if (stopUp.size() > 0) {
                for (int i = pawn.getYPos(); i > stopUp.get(0); i--) {
                    try {
                        if (isEnemyUp && !isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // left moves

        if(pawn.getXPos() != 0) {
            List<Integer> stopLeft = new ArrayList<>();
            boolean isEnemyLeft = false;
            boolean isNoFOFLeft = false;

            for (int i = pawn.getXPos() - 1; i >= 0; i--) {
                if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    isEnemyLeft = true;
                    Log.e("StatusLeft", "Enemy");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    Log.e("StatusLeft", "Friend");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 0 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopLeft.add(i);
                    isNoFOFLeft = true;
                    Log.e("StatusLeft", "No FoF");
                    Log.e("StatusLeft", String.valueOf(i));
                }
            }

            if (stopLeft.size() > 0) {
                for (int i = pawn.getXPos(); i > stopLeft.get(0); i--) {
                    try {
                        if (isEnemyLeft && !isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }



        // right moves

        if(pawn.getXPos() != 7) {
            List<Integer> stopright = new ArrayList<>();
            boolean isEnemyRight = false;
            boolean isNoFOFRight = false;

            for (int i = pawn.getXPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(i, pawn.getYPos()).getIdSquare()));
                if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    isEnemyRight = true;
                    Log.e("StatusRight", "Enemy");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    Log.e("StatusRight", "Friend");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 7 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopright.add(i);
                    isNoFOFRight = true;
                    Log.e("StatusRight", "No FoF");
                    Log.e("StatusRight", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopright.get(0)));

            if (stopright.size() > 0) {
                for (int i = pawn.getXPos(); i < stopright.get(0); i++) {
                    try {
                        if (isEnemyRight && !isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }



        for(int i = 0; i < listCoorddonates.size(); i++){
           int[] x = listCoorddonates.get(i);
           if(x[0] == pawn.getXPos()){
               if(x[1] == pawn.getYPos()){
                   listCoorddonates.remove(i);
               }

           }
        }


        int ct = 0;
        for(int j = 0; j < listCoorddonates.size(); j++){
            int[] pos = listCoorddonates.get(j);
            Log.e("point" + j , String.valueOf(pos[0]));
            Log.e("point" + j, String.valueOf(pos[1]));
            if(pos[0] == pawn.getXPos() && pos[1] == pawn.getYPos()){
                Log.e("point of origin", String.valueOf(pos[0]));
                Log.e("point of origin", String.valueOf(pos[1]));
                ct += 1;

            }
        }

        if(ct == listCoorddonates.size()){
            Log.e("ct",String.valueOf(ct));
            listCoorddonates.clear();
        }
    }


    public static void getWrook(Square pawn){
        // down moves

        if(pawn.getYPos() != 7) {

            List<Integer> stopdown = new ArrayList<>();
            boolean isEnemyDown = false;
            boolean isNoFOFDown = false;

            for (int i = pawn.getYPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(pawn.getXPos(), i).getIdSquare()));
                if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    isEnemyDown = true;
                    Log.e("StatusDOWN", "Enemy");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    Log.e("StatusDOWN", "Friend");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 7 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopdown.add(i);
                    isNoFOFDown = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopdown.get(0)));

            if (stopdown.size() > 0) {
                for (int i = pawn.getYPos(); i < stopdown.get(0); i++) {
                    try {
                        if (isEnemyDown && !isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // up moves


        if(pawn.getYPos() != 0) {
            List<Integer> stopUp = new ArrayList<>();
            boolean isEnemyUp = false;
            boolean isNoFOFUp = false;

            for (int i = pawn.getYPos() - 1; i >= 0; i--) {
                if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    isEnemyUp = true;
                    Log.e("StatusUP", "Enemy");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    Log.e("StatusUP", "Friend");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 0 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopUp.add(i);
                    isNoFOFUp = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }

            if (stopUp.size() > 0) {
                for (int i = pawn.getYPos(); i > stopUp.get(0); i--) {
                    try {
                        if (isEnemyUp && !isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // left moves

        if(pawn.getXPos() != 0) {
            List<Integer> stopLeft = new ArrayList<>();
            boolean isEnemyLeft = false;
            boolean isNoFOFLeft = false;

            for (int i = pawn.getXPos() - 1; i >= 0; i--) {
                if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    isEnemyLeft = true;
                    Log.e("StatusLeft", "Enemy");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    Log.e("StatusLeft", "Friend");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 0 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopLeft.add(i);
                    isNoFOFLeft = true;
                    Log.e("StatusLeft", "No FoF");
                    Log.e("StatusLeft", String.valueOf(i));
                }
            }

            if (stopLeft.size() > 0) {
                for (int i = pawn.getXPos(); i > stopLeft.get(0); i--) {
                    try {
                        if (isEnemyLeft && !isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }



        // right moves

        if(pawn.getXPos() != 7) {
            List<Integer> stopright = new ArrayList<>();
            boolean isEnemyRight = false;
            boolean isNoFOFRight = false;

            for (int i = pawn.getXPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(i, pawn.getYPos()).getIdSquare()));
                if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    isEnemyRight = true;
                    Log.e("StatusRight", "Enemy");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    Log.e("StatusRight", "Friend");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 7 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopright.add(i);
                    isNoFOFRight = true;
                    Log.e("StatusRight", "No FoF");
                    Log.e("StatusRight", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopright.get(0)));

            if (stopright.size() > 0) {
                for (int i = pawn.getXPos(); i < stopright.get(0); i++) {
                    try {
                        if (isEnemyRight && !isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }



        for(int i = 0; i < listCoorddonates.size(); i++){
            int[] x = listCoorddonates.get(i);
            if(x[0] == pawn.getXPos()){
                if(x[1] == pawn.getYPos()){
                    listCoorddonates.remove(i);
                }

            }
        }


        int ct = 0;
        for(int j = 0; j < listCoorddonates.size(); j++){
            int[] pos = listCoorddonates.get(j);
            Log.e("point" + j , String.valueOf(pos[0]));
            Log.e("point" + j, String.valueOf(pos[1]));
            if(pos[0] == pawn.getXPos() && pos[1] == pawn.getYPos()){
                Log.e("point of origin", String.valueOf(pos[0]));
                Log.e("point of origin", String.valueOf(pos[1]));
                ct += 1;

            }
        }

        if(ct == listCoorddonates.size()){
            Log.e("ct",String.valueOf(ct));
            listCoorddonates.clear();
        }
    }


    private static void getBbishop(Square pawn){


        //top-left

        List<Integer> stoptopleft = new ArrayList<>();
        boolean isEnemyTopLeft = false;
        boolean isNoFOFTopLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopLeft = true;
                                    Log.e("StatusTopLeft", "Enemy");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    Log.e("StatusTopLeft", "Friend");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getXPos() == 0 && getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopleft.add(i);
                                    isNoFOFTopLeft = true;
                                    Log.e("StatusTopLeft", "No FoF");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


            }


        Log.e("stop",String.valueOf(stoptopleft.size()));
        if(stoptopleft.size() > 0) {

            for (int i = 0; i <= stoptopleft.get(0); i++) {
                                try {
                                    if (isEnemyTopLeft && !isNoFOFTopLeft) {
                                        int posx = pawn.getXPos() - i;
                                        int posy = pawn.getYPos() - i;
                                        posx = posx - 1;
                                        posy = posy - 1;
                                        Log.e("posx",String.valueOf(posx));
                                        Log.e("posy",String.valueOf(posy));
                                        if(posx >= 0 && posy >= 0) {
                                            int[] pos1 = {posx, posy}; // down friend
                                            listCoorddonates.add(pos1);
                                        }
                                    } else {
                                        int posx = pawn.getXPos() - i;
                                        int posy = pawn.getYPos() - i;
                                        Log.e("posx",String.valueOf(posx));
                                        Log.e("posy",String.valueOf(posy));
                                        if(posx >= 0 && posy >= 0) {
                                            int[] pos2 = {posx, posy}; // down friend
                                            listCoorddonates.add(pos2);
                                        }
                                    }

                                    if (isNoFOFTopLeft) {
                                        int posx = pawn.getXPos() - i;
                                        int posy = pawn.getYPos() - i;
                                        posx = posx - 1;
                                        posy = posy - 1;
                                        Log.e("posx",String.valueOf(posx));
                                        Log.e("posy",String.valueOf(posy));
                                        if(posx >= 0 && posy >= 0) {
                                            int[] pos3 = {posx, posy}; // down friend
                                            listCoorddonates.add(pos3);
                                        }


                                    }

                                } catch (Exception e) {
                                    //do nothing
                                }
                            }
            }




        //top-right

        List<Integer> stoptopright = new ArrayList<>();
        boolean isEnemyTopRight = false;
        boolean isNoFOFTopRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopRight = true;
                                    Log.e("StatusTopRight", "Enemy");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stoptopright.add(i);
                                    Log.e("StatusTopRight", "Friend");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getXPos() == 7 && getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopright.add(i);
                                    isNoFOFTopRight = true;
                                    Log.e("StatusTopRight", "No FoF");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stoptopright.size()));
        if(stoptopright.size() > 0) {

            for (int i = 0; i <= stoptopright.get(0); i++) {
                try {
                    if (isEnemyTopRight && !isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        //bottom-right
        List<Integer> stopbottomright = new ArrayList<>();
        boolean isEnemyBottomRight = false;
        boolean isNoFOFBottomRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i +1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    isEnemyBottomRight = true;
                                    Log.e("StatusBottomRight", "Enemy");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    Log.e("StatusBottomRight", "Friend");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() + i + 1).getXPos() == 7 && getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomright.add(i);
                                    isNoFOFBottomRight = true;
                                    Log.e("StatusBottomRight", "No FoF");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomright.size()));
        if(stopbottomright.size() > 0) {

            for (int i = 0; i <= stopbottomright.get(0); i++) {
                try {
                    if (isEnemyBottomRight && !isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }


        //bottom-left
        List<Integer> stopbottomleft = new ArrayList<>();
        boolean isEnemyBottomLeft = false;
        boolean isNoFOFBottomLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    isEnemyBottomLeft = true;
                                    Log.e("StatusBottomLeft", "Enemy");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    Log.e("StatusBottomLeft", "Friend");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i + 1).getXPos() == 0 && getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomleft.add(i);
                                    isNoFOFBottomLeft = true;
                                    Log.e("StatusBottomLeft", "No FoF");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomleft.size()));
        if(stopbottomleft.size() > 0) {

            for (int i = 0; i <= stopbottomleft.get(0); i++) {
                try {
                    if (isEnemyBottomLeft && !isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }
    }

    private static void getWbishop(Square pawn){


        //top-left

        List<Integer> stoptopleft = new ArrayList<>();
        boolean isEnemyTopLeft = false;
        boolean isNoFOFTopLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopLeft = true;
                                    Log.e("StatusTopLeft", "Enemy");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    Log.e("StatusTopLeft", "Friend");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getXPos() == 0 && getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopleft.add(i);
                                    isNoFOFTopLeft = true;
                                    Log.e("StatusTopLeft", "No FoF");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stoptopleft.size()));
        if(stoptopleft.size() > 0) {

            for (int i = 0; i <= stoptopleft.get(0); i++) {
                try {
                    if (isEnemyTopLeft && !isNoFOFTopLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        posx = posx - 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFTopLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        posx = posx - 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        //top-right

        List<Integer> stoptopright = new ArrayList<>();
        boolean isEnemyTopRight = false;
        boolean isNoFOFTopRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopRight = true;
                                    Log.e("StatusTopRight", "Enemy");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stoptopright.add(i);
                                    Log.e("StatusTopRight", "Friend");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getXPos() == 7 && getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopright.add(i);
                                    isNoFOFTopRight = true;
                                    Log.e("StatusTopRight", "No FoF");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stoptopright.size()));
        if(stoptopright.size() > 0) {

            for (int i = 0; i <= stoptopright.get(0); i++) {
                try {
                    if (isEnemyTopRight && !isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        //bottom-right
        List<Integer> stopbottomright = new ArrayList<>();
        boolean isEnemyBottomRight = false;
        boolean isNoFOFBottomRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i +1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    isEnemyBottomRight = true;
                                    Log.e("StatusBottomRight", "Enemy");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    Log.e("StatusBottomRight", "Friend");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() + i + 1).getXPos() == 7 && getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomright.add(i);
                                    isNoFOFBottomRight = true;
                                    Log.e("StatusBottomRight", "No FoF");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomright.size()));
        if(stopbottomright.size() > 0) {

            for (int i = 0; i <= stopbottomright.get(0); i++) {
                try {
                    if (isEnemyBottomRight && !isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }


        //bottom-left
        List<Integer> stopbottomleft = new ArrayList<>();
        boolean isEnemyBottomLeft = false;
        boolean isNoFOFBottomLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    isEnemyBottomLeft = true;
                                    Log.e("StatusBottomLeft", "Enemy");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    Log.e("StatusBottomLeft", "Friend");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i + 1).getXPos() == 0 && getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomleft.add(i);
                                    isNoFOFBottomLeft = true;
                                    Log.e("StatusBottomLeft", "No FoF");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomleft.size()));
        if(stopbottomleft.size() > 0) {

            for (int i = 0; i <= stopbottomleft.get(0); i++) {
                try {
                    if (isEnemyBottomLeft && !isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }



        int ct = 0;
        for(int j = 0; j < listCoorddonates.size(); j++){
            int[] pos = listCoorddonates.get(j);
            Log.e("point" + j , String.valueOf(pos[0]));
            Log.e("point" + j, String.valueOf(pos[1]));
            if(pos[0] == pawn.getXPos() && pos[1] == pawn.getYPos()){
                Log.e("point of origin", String.valueOf(pos[0]));
                Log.e("point of origin", String.valueOf(pos[1]));
                ct += 1;

            }
        }

        if(ct == listCoorddonates.size()){
            Log.e("ct",String.valueOf(ct));
            listCoorddonates.clear();
        }


    }

    private static void getBKing(Square pawn){

        //ADD QUEEN IMPOSSIBILITY

        List<int[]> temp = new ArrayList<>();

        int pos1[] = {pawn.getXPos()-1,pawn.getYPos()-1};
        temp.add(pos1);
        int pos2[] = {pawn.getXPos(),pawn.getYPos()-1};
        temp.add(pos2);
        int pos3[] = {pawn.getXPos()+1,pawn.getYPos()-1};
        temp.add(pos3);
        int pos4[] = {pawn.getXPos()+1,pawn.getYPos()};
        temp.add(pos4);
        int pos5[] = {pawn.getXPos()+1,pawn.getYPos()+1};
        temp.add(pos5);
        int pos6[] = {pawn.getXPos(),pawn.getYPos()+1};
        temp.add(pos6);
        int pos7[] = {pawn.getXPos()-1,pawn.getYPos()+1};
        temp.add(pos7);
        int pos8[] = {pawn.getXPos()-1,pawn.getYPos()};
        temp.add(pos8);

        for(int i = 0; i < temp.size(); i++){
            int pos[] = temp.get(i);

            if (pos[0] >= 0){
                if (pos[0] <= 7){
                    if(pos[1] >= 0){
                        if(pos[1] <= 7) {
                            if(getCellAt(pos[0],pos[1]).getIdSquare() > 5 || getCellAt(pos[0],pos[1]).getIdSquare() == 12) {
                                Log.e("test " + i, "victory - x: " + String.valueOf(pos[0]) + " - y: " + String.valueOf(pos[1]));
                                listCoorddonates.add(pos);
                            }
                        }
                    }

                }
            }
        }
    }

    private static void getWKing(Square pawn){

        //ADD QUEEN IMPOSSIBILITY

        List<int[]> temp = new ArrayList<>();

        int pos1[] = {pawn.getXPos()-1,pawn.getYPos()-1};
        temp.add(pos1);
        int pos2[] = {pawn.getXPos(),pawn.getYPos()-1};
        temp.add(pos2);
        int pos3[] = {pawn.getXPos()+1,pawn.getYPos()-1};
        temp.add(pos3);
        int pos4[] = {pawn.getXPos()+1,pawn.getYPos()};
        temp.add(pos4);
        int pos5[] = {pawn.getXPos()+1,pawn.getYPos()+1};
        temp.add(pos5);
        int pos6[] = {pawn.getXPos(),pawn.getYPos()+1};
        temp.add(pos6);
        int pos7[] = {pawn.getXPos()-1,pawn.getYPos()+1};
        temp.add(pos7);
        int pos8[] = {pawn.getXPos()-1,pawn.getYPos()};
        temp.add(pos8);

        for(int i = 0; i < temp.size(); i++){
            int pos[] = temp.get(i);

            if (pos[0] >= 0){
                if (pos[0] <= 7){
                    if(pos[1] >= 0){
                        if(pos[1] <= 7) {
                            if(getCellAt(pos[0],pos[1]).getIdSquare() < 6 || getCellAt(pos[0],pos[1]).getIdSquare() == 12) {
                                Log.e("test " + i, "victory - x: " + String.valueOf(pos[0]) + " - y: " + String.valueOf(pos[1]));
                                listCoorddonates.add(pos);
                            }
                        }
                    }

                }
            }
        }
    }

    private static void getBQueen(Square pawn) {

        // down moves

        if(pawn.getYPos() != 7) {

            List<Integer> stopdown = new ArrayList<>();
            boolean isEnemyDown = false;
            boolean isNoFOFDown = false;

            for (int i = pawn.getYPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(pawn.getXPos(), i).getIdSquare()));
                if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    isEnemyDown = true;
                    Log.e("StatusDOWN", "Enemy");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    Log.e("StatusDOWN", "Friend");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 7 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopdown.add(i);
                    isNoFOFDown = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopdown.get(0)));

            if (stopdown.size() > 0) {
                for (int i = pawn.getYPos(); i < stopdown.get(0); i++) {
                    try {
                        if (isEnemyDown && !isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // up moves


        if(pawn.getYPos() != 0) {
            List<Integer> stopUp = new ArrayList<>();
            boolean isEnemyUp = false;
            boolean isNoFOFUp = false;

            for (int i = pawn.getYPos() - 1; i >= 0; i--) {
                if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    isEnemyUp = true;
                    Log.e("StatusUP", "Enemy");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    Log.e("StatusUP", "Friend");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 0 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopUp.add(i);
                    isNoFOFUp = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }

            if (stopUp.size() > 0) {
                for (int i = pawn.getYPos(); i > stopUp.get(0); i--) {
                    try {
                        if (isEnemyUp && !isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // left moves

        if(pawn.getXPos() != 0) {
            List<Integer> stopLeft = new ArrayList<>();
            boolean isEnemyLeft = false;
            boolean isNoFOFLeft = false;

            for (int i = pawn.getXPos() - 1; i >= 0; i--) {
                if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    isEnemyLeft = true;
                    Log.e("StatusLeft", "Enemy");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    Log.e("StatusLeft", "Friend");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 0 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopLeft.add(i);
                    isNoFOFLeft = true;
                    Log.e("StatusLeft", "No FoF");
                    Log.e("StatusLeft", String.valueOf(i));
                }
            }

            if (stopLeft.size() > 0) {
                for (int i = pawn.getXPos(); i > stopLeft.get(0); i--) {
                    try {
                        if (isEnemyLeft && !isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }



        // right moves

        if(pawn.getXPos() != 7) {
            List<Integer> stopright = new ArrayList<>();
            boolean isEnemyRight = false;
            boolean isNoFOFRight = false;

            for (int i = pawn.getXPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(i, pawn.getYPos()).getIdSquare()));
                if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    isEnemyRight = true;
                    Log.e("StatusRight", "Enemy");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    Log.e("StatusRight", "Friend");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 7 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopright.add(i);
                    isNoFOFRight = true;
                    Log.e("StatusRight", "No FoF");
                    Log.e("StatusRight", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopright.get(0)));

            if (stopright.size() > 0) {
                for (int i = pawn.getXPos(); i < stopright.get(0); i++) {
                    try {
                        if (isEnemyRight && !isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }



//top-left

        List<Integer> stoptopleft = new ArrayList<>();
        boolean isEnemyTopLeft = false;
        boolean isNoFOFTopLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopLeft = true;
                                    Log.e("StatusTopLeft", "Enemy");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    Log.e("StatusTopLeft", "Friend");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getXPos() == 0 && getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopleft.add(i);
                                    isNoFOFTopLeft = true;
                                    Log.e("StatusTopLeft", "No FoF");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stoptopleft.size()));
        if(stoptopleft.size() > 0) {

            for (int i = 0; i <= stoptopleft.get(0); i++) {
                try {
                    if (isEnemyTopLeft && !isNoFOFTopLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        posx = posx - 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFTopLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        posx = posx - 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        //top-right

        List<Integer> stoptopright = new ArrayList<>();
        boolean isEnemyTopRight = false;
        boolean isNoFOFTopRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopRight = true;
                                    Log.e("StatusTopRight", "Enemy");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stoptopright.add(i);
                                    Log.e("StatusTopRight", "Friend");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getXPos() == 7 && getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopright.add(i);
                                    isNoFOFTopRight = true;
                                    Log.e("StatusTopRight", "No FoF");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stoptopright.size()));
        if(stoptopright.size() > 0) {

            for (int i = 0; i <= stoptopright.get(0); i++) {
                try {
                    if (isEnemyTopRight && !isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        //bottom-right
        List<Integer> stopbottomright = new ArrayList<>();
        boolean isEnemyBottomRight = false;
        boolean isNoFOFBottomRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i +1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    isEnemyBottomRight = true;
                                    Log.e("StatusBottomRight", "Enemy");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    Log.e("StatusBottomRight", "Friend");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() + i + 1).getXPos() == 7 && getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomright.add(i);
                                    isNoFOFBottomRight = true;
                                    Log.e("StatusBottomRight", "No FoF");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomright.size()));
        if(stopbottomright.size() > 0) {

            for (int i = 0; i <= stopbottomright.get(0); i++) {
                try {
                    if (isEnemyBottomRight && !isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }


        //bottom-left
        List<Integer> stopbottomleft = new ArrayList<>();
        boolean isEnemyBottomLeft = false;
        boolean isNoFOFBottomLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare > 5 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    isEnemyBottomLeft = true;
                                    Log.e("StatusBottomLeft", "Enemy");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare < 6 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    Log.e("StatusBottomLeft", "Friend");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i + 1).getXPos() == 0 && getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomleft.add(i);
                                    isNoFOFBottomLeft = true;
                                    Log.e("StatusBottomLeft", "No FoF");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomleft.size()));
        if(stopbottomleft.size() > 0) {

            for (int i = 0; i <= stopbottomleft.get(0); i++) {
                try {
                    if (isEnemyBottomLeft && !isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        for(int i = 0; i < listCoorddonates.size(); i++){
            int[] x = listCoorddonates.get(i);
            if(x[0] == pawn.getXPos()){
                if(x[1] == pawn.getYPos()){
                    listCoorddonates.remove(i);
                }

            }
        }



    }

    private static void getWQueen(Square pawn) {
// down moves

        if(pawn.getYPos() != 7) {

            List<Integer> stopdown = new ArrayList<>();
            boolean isEnemyDown = false;
            boolean isNoFOFDown = false;

            for (int i = pawn.getYPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(pawn.getXPos(), i).getIdSquare()));
                if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    isEnemyDown = true;
                    Log.e("StatusDOWN", "Enemy");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() <= 7 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopdown.add(i);
                    Log.e("StatusDOWN", "Friend");
                    Log.e("StatusDOWN", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 7 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopdown.add(i);
                    isNoFOFDown = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopdown.get(0)));

            if (stopdown.size() > 0) {
                for (int i = pawn.getYPos(); i < stopdown.get(0); i++) {
                    try {
                        if (isEnemyDown && !isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFDown) {
                            int[] pos = {pawn.getXPos(), i + 1}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // up moves


        if(pawn.getYPos() != 0) {
            List<Integer> stopUp = new ArrayList<>();
            boolean isEnemyUp = false;
            boolean isNoFOFUp = false;

            for (int i = pawn.getYPos() - 1; i >= 0; i--) {
                if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() < 6 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    isEnemyUp = true;
                    Log.e("StatusUP", "Enemy");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (pawn.getYPos() >= 0 && getCellAt(pawn.getXPos(), i).getIdSquare() > 5 && getCellAt(pawn.getXPos(), i).getIdSquare() != 12) {
                    stopUp.add(i);
                    Log.e("StatusUP", "Friend");
                    Log.e("StatusUP", String.valueOf(i));
                    break;
                } else if (getCellAt(pawn.getXPos(), i).getYPos() == 0 && getCellAt(pawn.getXPos(), i).getIdSquare() == 12) {
                    stopUp.add(i);
                    isNoFOFUp = true;
                    Log.e("StatusUP", "No FoF");
                    Log.e("StatusUP", String.valueOf(i));
                }
            }

            if (stopUp.size() > 0) {
                for (int i = pawn.getYPos(); i > stopUp.get(0); i--) {
                    try {
                        if (isEnemyUp && !isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {pawn.getXPos(), i}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFUp) {
                            int[] pos = {pawn.getXPos(), i - 1}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }
        // left moves

        if(pawn.getXPos() != 0) {
            List<Integer> stopLeft = new ArrayList<>();
            boolean isEnemyLeft = false;
            boolean isNoFOFLeft = false;

            for (int i = pawn.getXPos() - 1; i >= 0; i--) {
                if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    isEnemyLeft = true;
                    Log.e("StatusLeft", "Enemy");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() >= 0 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopLeft.add(i);
                    Log.e("StatusLeft", "Friend");
                    Log.e("StatusLeft", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 0 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopLeft.add(i);
                    isNoFOFLeft = true;
                    Log.e("StatusLeft", "No FoF");
                    Log.e("StatusLeft", String.valueOf(i));
                }
            }

            if (stopLeft.size() > 0) {
                for (int i = pawn.getXPos(); i > stopLeft.get(0); i--) {
                    try {
                        if (isEnemyLeft && !isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);

                        }

                        if (isNoFOFLeft) {
                            int[] pos = {i - 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }

                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }



        // right moves

        if(pawn.getXPos() != 7) {
            List<Integer> stopright = new ArrayList<>();
            boolean isEnemyRight = false;
            boolean isNoFOFRight = false;

            for (int i = pawn.getXPos() + 1; i <= 7; i++) {
                Log.e("sq", String.valueOf(getCellAt(i, pawn.getYPos()).getIdSquare()));
                if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() < 6 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    isEnemyRight = true;
                    Log.e("StatusRight", "Enemy");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (pawn.getXPos() <= 7 && getCellAt(i, pawn.getYPos()).getIdSquare() > 5 && getCellAt(i, pawn.getYPos()).getIdSquare() != 12) {
                    stopright.add(i);
                    Log.e("StatusRight", "Friend");
                    Log.e("StatusRight", String.valueOf(i));
                    break;
                } else if (getCellAt(i, pawn.getYPos()).getXPos() == 7 && getCellAt(i, pawn.getYPos()).getIdSquare() == 12) {
                    stopright.add(i);
                    isNoFOFRight = true;
                    Log.e("StatusRight", "No FoF");
                    Log.e("StatusRight", String.valueOf(i));
                }
            }
            Log.e("t", String.valueOf(stopright.get(0)));

            if (stopright.size() > 0) {
                for (int i = pawn.getXPos(); i < stopright.get(0); i++) {
                    try {
                        if (isEnemyRight && !isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; //down enemy
                            listCoorddonates.add(pos);
                        } else {
                            int[] pos = {i, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);
                        }

                        if (isNoFOFRight) {
                            int[] pos = {i + 1, pawn.getYPos()}; // down friend
                            listCoorddonates.add(pos);


                        }
                    } catch (Exception e) {
                        //do nothing
                    }

                }
            }
        }





        //top-left

        List<Integer> stoptopleft = new ArrayList<>();
        boolean isEnemyTopLeft = false;
        boolean isNoFOFTopLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopLeft = true;
                                    Log.e("StatusTopLeft", "Enemy");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    Log.e("StatusTopLeft", "Friend");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getXPos() == 0 && getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() - i -1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopleft.add(i);
                                    isNoFOFTopLeft = true;
                                    Log.e("StatusTopLeft", "No FoF");
                                    Log.e("StatusTopLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stoptopleft.size()));
        if(stoptopleft.size() > 0) {

            for (int i = 0; i <= stoptopleft.get(0); i++) {
                try {
                    if (isEnemyTopLeft && !isNoFOFTopLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        posx = posx - 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFTopLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() - i;
                        posx = posx - 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy >= 0) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        //top-right

        List<Integer> stoptopright = new ArrayList<>();
        boolean isEnemyTopRight = false;
        boolean isNoFOFTopRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()-i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stoptopleft.add(i);
                                    isEnemyTopRight = true;
                                    Log.e("StatusTopRight", "Enemy");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stoptopright.add(i);
                                    Log.e("StatusTopRight", "Friend");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getXPos() == 7 && getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() - i -1).getYPos() == 0 && idSquare == 12)) {
                                    stoptopright.add(i);
                                    isNoFOFTopRight = true;
                                    Log.e("StatusTopRight", "No FoF");
                                    Log.e("StatusTopRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stoptopright.size()));
        if(stoptopright.size() > 0) {

            for (int i = 0; i <= stoptopright.get(0); i++) {
                try {
                    if (isEnemyTopRight && !isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFTopRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() - i;
                        posx = posx + 1;
                        posy = posy - 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy >= 0) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }




        //bottom-right
        List<Integer> stopbottomright = new ArrayList<>();
        boolean isEnemyBottomRight = false;
        boolean isNoFOFBottomRight = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() + i +1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    isEnemyBottomRight = true;
                                    Log.e("StatusBottomRight", "Enemy");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stopbottomright.add(i);
                                    Log.e("StatusBottomRight", "Friend");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() + i + 1, pawn.getYPos() + i + 1).getXPos() == 7 && getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  + i + 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomright.add(i);
                                    isNoFOFBottomRight = true;
                                    Log.e("StatusBottomRight", "No FoF");
                                    Log.e("StatusBottomRight", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomright.size()));
        if(stopbottomright.size() > 0) {

            for (int i = 0; i <= stopbottomright.get(0); i++) {
                try {
                    if (isEnemyBottomRight && !isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomRight) {
                        int posx = pawn.getXPos() + i;
                        int posy = pawn.getYPos() + i;
                        posx = posx + 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx <= 7 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }


        //bottom-left
        List<Integer> stopbottomleft = new ArrayList<>();
        boolean isEnemyBottomLeft = false;
        boolean isNoFOFBottomLeft = false;
        for (int i = 0; i<=7;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()+i};

            if (pos[0] >= 0) {
                if (pos[0] <= 7) {
                    if (pos[1] >= 0) {
                        if (pos[1] <= 7) {
                            try{
                                int idSquare = getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i +1).getIdSquare();

                                if (idSquare < 6 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    isEnemyBottomLeft = true;
                                    Log.e("StatusBottomLeft", "Enemy");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if (idSquare > 5 && idSquare != 12) {
                                    stopbottomleft.add(i);
                                    Log.e("StatusBottomLeft", "Friend");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                } else if ((getCellAt(pawn.getXPos() - i - 1, pawn.getYPos() + i + 1).getXPos() == 0 && getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getIdSquare() == 12) ||
                                        (getCellAt(pawn.getXPos()  - i - 1, pawn.getYPos()  + i + 1).getYPos() == 7 && idSquare == 12)) {
                                    stopbottomleft.add(i);
                                    isNoFOFBottomLeft = true;
                                    Log.e("StatusBottomLeft", "No FoF");
                                    Log.e("StatusBottomLeft", String.valueOf(i));
                                    break;
                                }
                            }catch (Exception e){

                            }

                        }
                    }
                }
            }


        }


        Log.e("stop",String.valueOf(stopbottomleft.size()));
        if(stopbottomleft.size() > 0) {

            for (int i = 0; i <= stopbottomleft.get(0); i++) {
                try {
                    if (isEnemyBottomLeft && !isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos1 = {posx, posy}; // down friend
                            listCoorddonates.add(pos1);
                        }
                    } else {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos2 = {posx, posy}; // down friend
                            listCoorddonates.add(pos2);
                        }
                    }

                    if (isNoFOFBottomLeft) {
                        int posx = pawn.getXPos() - i;
                        int posy = pawn.getYPos() + i;
                        posx = posx - 1;
                        posy = posy + 1;
                        Log.e("posx",String.valueOf(posx));
                        Log.e("posy",String.valueOf(posy));
                        if(posx >= 0 && posy <= 7) {
                            int[] pos3 = {posx, posy}; // down friend
                            listCoorddonates.add(pos3);
                        }


                    }

                } catch (Exception e) {
                    //do nothing
                }
            }
        }



        for(int i = 0; i < listCoorddonates.size(); i++){
            int[] x = listCoorddonates.get(i);
            if(x[0] == pawn.getXPos()){
                if(x[1] == pawn.getYPos()){
                    listCoorddonates.remove(i);
                }

            }
        }


        int ct = 0;
        for(int j = 0; j < listCoorddonates.size(); j++){
            int[] pos = listCoorddonates.get(j);
            Log.e("point" + j , String.valueOf(pos[0]));
            Log.e("point" + j, String.valueOf(pos[1]));
            if(pos[0] == pawn.getXPos() && pos[1] == pawn.getYPos()){
                Log.e("point of origin", String.valueOf(pos[0]));
                Log.e("point of origin", String.valueOf(pos[1]));
                ct += 1;

            }
        }

        if(ct == listCoorddonates.size()){
            Log.e("ct",String.valueOf(ct));
            listCoorddonates.clear();
        }






    }



}
