package puech.moussat.netchess;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;


public class MainActivity extends Activity {

    private static boolean game_initialized = false;

    private TextView timer1;
    private TextView timer2;
    private TextView currentPlayer;
    private Button reseter;

    //GETTERS && SETTERS
    public TextView getCurrentPlayer() {
        return currentPlayer;
    }
    public void setCurrentPlayer(TextView currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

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

        timer1 = (TextView) findViewById(R.id.timer1);
        timer2 = (TextView) findViewById(R.id.timer2);
        reseter = (Button) findViewById(R.id.reseter);
        currentPlayer = (TextView) findViewById(R.id.currentPlayer);


        currentPlayer.setText(R.string.white);


        Log.e("MainActivity","onCreate");
        ChessEngine.getInstance().createGrid(this);

        reseter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ChessEngine.getInstance().createGrid(MainActivity.this);
            }
        });




    }

 


}

