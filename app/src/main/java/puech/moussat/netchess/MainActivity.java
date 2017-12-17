package puech.moussat.netchess;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import puech.moussat.netchess.utilities.ShakeDetector;

import static puech.moussat.netchess.ChessEngine.setRoundCount;


public class MainActivity extends Activity {

    private static boolean game_initialized = false;

    private static TextView timer1;
    private static TextView timer2;
    private static TextView currentPlayer;
    private static TextView tnumber;
    private static String cPlayer;
    private Button reseter;

    private SensorManager mSensorManager;
    private Sensor mAccelerometer;
    private ShakeDetector mShakeDetector;

    //GETTERS && SETTERS
    public String getCurrentPlayer() {
        return cPlayer;
    }
    public static void setCurrentPlayer(String cP) {
        cPlayer = cP;
        currentPlayer.setText(cP);
    }

    public static boolean getGameInit(){
        return  game_initialized;
    }

    public static void setGameInit(boolean val){
        game_initialized = val;
    }

    public static void setT1(String t1){
        timer1.setText(t1);
    }

    public static void setT2(String t2){
        timer2.setText(t2);
    }

    public static void setTNumber(String t){
        tnumber.setText(t);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Disable landscape mode on the activity
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        timer1 = (TextView) findViewById(R.id.timer1);
        timer2 = (TextView) findViewById(R.id.timer2);
        reseter = (Button) findViewById(R.id.reseter);
        currentPlayer = (TextView) findViewById(R.id.currentPlayer);
        tnumber = (TextView) findViewById(R.id.turn_number);


        currentPlayer.setText(R.string.white);


        Log.e("MainActivity","onCreate");
        ChessEngine.getInstance().createGrid(this);

        reseter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setGameInit(false);
                setRoundCount(1);
                puech.moussat.netchess.utilities.Pos.setIsFirstRound(true);
                ChessEngine.getInstance().createGrid(MainActivity.this);

            }
        });


        // ShakeDetector initialization
        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mAccelerometer = mSensorManager
                .getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        mShakeDetector = new ShakeDetector();

        /**
         * Restarts the game by a 1G Shake of the device.
         * Re-enables the Mark/Uncover feature
         * Set flag count to 0
         */
        mShakeDetector.setOnShakeListener(new ShakeDetector.OnShakeListener() {

            @Override
            public void onShake(int count) {
				/*
				 * The following method, "handleShakeEvent(count):" is a stub //
				 * method you would use to setup whatever you want done once the
				 * device has been shook.
				 */
                //handleShakeEvent(count);
                setGameInit(false);
                setRoundCount(1);
                puech.moussat.netchess.utilities.Pos.setIsFirstRound(true);
                ChessEngine.getInstance().createGrid(MainActivity.this);
            }
        });


    }

    /**
     * Allows the accelerometer to operate after resuming the app
     */
    @Override
    public void onResume() {
        super.onResume();
        // Add the following line to register the Session Manager Listener onResume
        mSensorManager.registerListener(mShakeDetector, mAccelerometer,	SensorManager.SENSOR_DELAY_UI);
    }

    /**
     *Stops accelerometer to operate after pausing the app
     */
    @Override
    public void onPause() {
        // Add the following line to unregister the Sensor Manager onPause
        mSensorManager.unregisterListener(mShakeDetector);
        super.onPause();
    }

 


}

