package puech.moussat.netchess;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import puech.moussat.netchess.utilities.ShakeDetector;

/**
 * Minesweeper
 * <p>
 * This application is a Minesweeper Game.
 * Rules of the game can be fond at this address: https://en.wikipedia.org/wiki/Minesweeper_(video_game)
 *
 * @author Ken Moussat
 * @version 1.0
 * @since 2017-10-22
 */

public class MainActivity extends Activity {

    private static int markvalue = 0;
    private Button btn_rst;
    private static Button btn_mark;
    private static TextView flags;
    private static int nb_flags;


    private SensorManager mSensorManager;
    private Sensor mAccelerometer;
    private ShakeDetector mShakeDetector;

    /**
     *
     * @return
     */
    public static int getMarkvalue(){
        return markvalue;
    }

    /**
     *
     */
    public static void setMarkDisabled(){
        btn_mark.setEnabled(false);
    }


    /**
     *
     * @return
     */
    public static int getFlags(){
        nb_flags = Integer.parseInt((String) flags.getText());

        return nb_flags;
    }

    /**
     *
     * @param flg
     * @return
     */
    public static int setFlags(int flg){
        flags.setText(Integer.toString(flg));

        return flg;
    }

    /**
     *
     * @param savedInstanceState
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Disable landscape mode on the activity
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);




        Log.e("MainActivity","onCreate");
        ChessEngine.getInstance().createGrid(this);



    }

 


}

