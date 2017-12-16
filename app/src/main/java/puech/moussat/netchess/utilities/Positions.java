package puech.moussat.netchess.utilities;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import puech.moussat.netchess.views.Board.Square;

/**
 * Created by Paul on 13/12/2017.
 */

public class Positions {

    private static Square[][] chessGrid;
    private static List<int[]> listCoorddonates = new ArrayList<>();

    public static boolean isIsFirstRound() {
        return isFirstRound;
    }

    public static void setIsFirstRound(boolean isFirstRound) {
        Positions.isFirstRound = isFirstRound;
    }

    //need to be correctly initialize
    private static boolean isFirstRound = false;



    public Positions(Square[][] chessGrid){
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
                    getRook(pawn);
                    break;
                case 2:
                    getBishop(pawn);
                    break;
                case 3:
                    getKnight(pawn);
                    break;
                case 4:
                    getQueen(pawn, listCoorddonates);
                    break;
                case 5:
                    getKing(pawn);
                    break;
                case 6:
                    getWpawn(pawn);
                    break;
                case 7:
                    getRook(pawn);
                    break;
                case 8:
                    getBishop(pawn);
                    break;
                case 9:
                    getKnight(pawn);
                    break;
                case 10:
                    getQueen(pawn,listCoorddonates);
                    break;
                case 11:
                    getKing(pawn);
                    break;
            }

            return listCoorddonates;


        }

    }

    //-----------UTILITIES---------------

    //say if a pawn can move to specific coordonate
    // x and y are the destination coordonate and value is the nature of the pawn to move
    private static boolean isMovable(int x, int y, int value){
        if (!isAPlace(x,y)) {
            return false;
        }

        if (value < 6) {
            //case where original pawn is black
            if (chessGrid[x][y].getValue() < 6){
                return false;
            }else{
                return true;
            }
        }

        if (value < 12 && value > 5) {
            //case where original pawn is white
            return !(chessGrid[x][y].getValue() > 5 && chessGrid[x][y].getValue() < 12);
        }else {
            return false;
        }


    }

    //Variant isMovable for diagonal pawn
    private static boolean isEnemy(int x, int y, int value){

        if (isAPlace(x,y)) {

            if (value < 6) {
                //case where original pawn is
                //then true only if destination is white
                return (chessGrid[x][y].getValue() > 5 && chessGrid[x][y].getValue() < 12);
            }
            else if (value < 12 && value > 5) {
                //case where original pawn is white
                //then true only if destination is black
                return (chessGrid[x][y].getValue() < 6);
            }
            else {
                return false;
            }

        }else{
            return false;
        }
    }

    private static boolean isAPlace(int x, int y){
        return ( (0 <= x && x < 8) && (0 <= y && y < 8) );
    }


    //-----------MECHANISMS---------------

    //regular pawn can move one straight or one diagonal a head (left or right)
    //2 cases because they only go foward in their sens
    private static void getBpawn(Square pawn){


        if (isFirstRound){
            //Then only 2 possibility
            int[] pos1 = {pawn.getXPos(), pawn.getYPos() + 1}; //down
            int[] pos2 = {pawn.getXPos(), pawn.getYPos() + 2}; //down+1

            if (isMovable(pos1[0], pos1[1], pawn.getValue())) {
                listCoorddonates.add(pos1);
            }
            if (isMovable(pos2[0], pos2[1], pawn.getValue())) {
                listCoorddonates.add(pos2);
            }

        }else{
            //Is == 7 then black pawn cannot be moved
            if (pawn.getYPos() != 7) {

                int[] pos1 = {pawn.getXPos(), pawn.getYPos() + 1}; //down
                if (isMovable(pos1[0], pos1[1], pawn.getValue())) {
                    listCoorddonates.add(pos1);
                }


                if (pawn.getXPos() == 0) {
                    //check for border pawn left

                    //down-right
                    int[] pos2 = {pawn.getXPos() + 1, pawn.getYPos() + 1}; //down right
                    if (isEnemy(pos2[0], pos2[1], pawn.getValue())) {
                        listCoorddonates.add(pos2);
                    }

                } else if (pawn.getXPos() == 7) {
                    //check for border pawn right
                    int[] pos3 = {pawn.getXPos() - 1, pawn.getYPos() + 1}; //down left
                    if (isEnemy(pos3[0], pos3[1], pawn.getValue())) {
                        listCoorddonates.add(pos3);
                    }
                } else {

                    //regular scenario -> 2 other potential possibilities

                    //check if pawn can take an enemy
                    int[] pos2 = {pawn.getXPos() + 1, pawn.getYPos() + 1}; //down right
                    int[] pos3 = {pawn.getXPos() - 1, pawn.getYPos() + 1}; //down left
                    if (isEnemy(pos2[0], pos2[1], pawn.getValue())) {
                        listCoorddonates.add(pos2);
                    }
                    if (isEnemy(pos3[0], pos3[1], pawn.getValue())) {
                        listCoorddonates.add(pos3);
                    }

                }
            }
        }

    }
    private static void getWpawn(Square pawn){

        if (isFirstRound){
            //Then only 2 possibility
            int[] pos1 = {pawn.getXPos(), pawn.getYPos() - 1}; //up
            int[] pos2 = {pawn.getXPos(), pawn.getYPos() - 2}; //up+1

            if (isMovable(pos1[0], pos1[1], pawn.getValue())) {
                listCoorddonates.add(pos1);
            }
            if (isMovable(pos2[0], pos2[1], pawn.getValue())) {
                listCoorddonates.add(pos2);
            }

        }else{

            Log.e("SecWhite","WWWW");
            //Is == 7 then black pawn cannot be moved
            if (pawn.getYPos() != 0) {

                int[] pos1 = {pawn.getXPos(), pawn.getYPos() - 1}; //up
                if (isMovable(pos1[0], pos1[1], pawn.getValue())) {
                    listCoorddonates.add(pos1);
                }


                if (pawn.getXPos() == 0) {
                    //check for border pawn left

                    int[] posUp = {pawn.getXPos(), pawn.getYPos() - 1}; //up
                    listCoorddonates.add(posUp);
                    //down-right
                    int[] pos2 = {pawn.getXPos() + 1, pawn.getYPos() - 1}; //up right
                    if (isEnemy(pos2[0], pos2[1], pawn.getValue())) {
                        listCoorddonates.add(pos2);
                    }

                } else if (pawn.getXPos() == 7) {
                    int[] posUp = {pawn.getXPos(), pawn.getYPos() - 1}; //up
                    listCoorddonates.add(posUp);
                    //check for border pawn right
                    Log.e("SecWhite","Border Pawn Right");
                    int[] pos3 = {pawn.getXPos() - 1, pawn.getYPos() - 1}; //up left
                    if (isEnemy(pos3[0], pos3[1], pawn.getValue())) {
                        listCoorddonates.add(pos3);
                    }


                } else {

                    //regular scenario -> 2 other potential possibilities

                    //check if pawn can take an enemy
                    int[] posUp = {pawn.getXPos(), pawn.getYPos() - 1}; //up
                    listCoorddonates.add(posUp);
                    int[] pos2 = {pawn.getXPos() + 1, pawn.getYPos() - 1}; //up right
                    int[] pos3 = {pawn.getXPos() - 1, pawn.getYPos() - 1}; //up left
                    if (isEnemy(pos2[0], pos2[1], pawn.getValue())) {
                        listCoorddonates.add(pos2);
                    }
                    if (isEnemy(pos3[0], pos3[1], pawn.getValue())) {
                        listCoorddonates.add(pos3);
                    }

                }


            }
        }
    }

    //rook can move what it want till obstacle following straight line - no diagonal and it cannot go behind an obstacle
    //will check every case on a specific direction and stop of there is an obstacle
    private static void getRook(Square pawn){
        //top
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos(), pawn.getYPos()-i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //bottom
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos(), pawn.getYPos()+i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //right
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //left
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
    }

    //move with diagonal but can't go over an obstacle - any diagonal direction
    private static void getBishop(Square pawn){

        //top-left
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()-i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }

        //top-right
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()-i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }

        //bottom-right
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()+i};
            if ( isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //bottom-left
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()+i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
    }

    //Specific custom position
    private static void getKnight(Square pawn){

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

        for (int[] pos : temp){
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                listCoorddonates.add(pos);
            }
        }
    }

    //move every direction but one case only
    private static void getKing(Square pawn){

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

        for (int[] pos : temp){
            //Check if case is usable and if the enemy queen won't be able to kill the king
            if (isMovable(pos[0],pos[1],pawn.getValue()) && checkQueen(pos,pawn.getValue())){
                listCoorddonates.add(pos);
            }
        }
    }

    //move every direction any case but not behind an obstacle
    private static void getQueen(Square pawn, List<int[]> coordList){
        //try every direction to max cases and then we check if it is possible

        //top
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos(), pawn.getYPos()-i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //bottom
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos(), pawn.getYPos()+i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //right
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //left
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }

        //top-left
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()-i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }

        //top-right
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()-i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }

        //bottom-right
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()+i, pawn.getYPos()+i};
            if ( isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
        //bottom-left
        for (int i = 0; i<8;i++){
            int[] pos = {pawn.getXPos()-i, pawn.getYPos()+i};
            if (isMovable(pos[0],pos[1],pawn.getValue())){
                coordList.add(pos);
            }else {
                //break condition
                i = 9;
            }
        }
    }

    private static boolean checkQueen(int[] kingPos, int team){
        //Looking for the enemy queen
        int enemy;
        if (team == 5){
            enemy = 10;
        }else {
            enemy = 4;
        }

        //List for the enemy queen possibilities
        List<int[]> tempList = new ArrayList<>();

        int[] enemyPos = new int[2];
        for (int i = 0;i<8;i++){
            for (int j = 0;j<8;j++){
                if (chessGrid[i][j].getValue() == enemy){
                    // creating enemy queen possibilities
                    getQueen(chessGrid[i][j], tempList);
                }
            }
        }

        //if the possibilities of enemy queen are the king position then false;
        return !(tempList.contains(kingPos));

    }




}
