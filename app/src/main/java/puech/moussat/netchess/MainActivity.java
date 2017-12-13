package puech.moussat.netchess;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;


public class MainActivity extends Activity {

    private static boolean game_initialized = false;

    public static boolean getGameInit(){
        return  game_initialized;
    }

    public static void setGameInit(boolean val){
        game_initialized = val;
    }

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

