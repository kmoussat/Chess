package puech.moussat.netchess.utilities;

/**
 * Created by Ken on 17/12/2017.
 */

public class Chrono {

    private long startTime =0;
    private long endTime =0;
    private long pauseStart =0;
    private long pauseEnd =0;
    private long elapsedTime =0;

    public void start()
    {
        startTime =System.currentTimeMillis();
        endTime =0;
        pauseStart =0;
        pauseEnd =0;
        elapsedTime =0;
    }

    public void pause()
    {
        if(startTime ==0) {return;}
        pauseStart =System.currentTimeMillis();
    }

    public void resume()
    {
        if(startTime ==0) {return;}
        if(pauseStart ==0) {return;}
        pauseEnd =System.currentTimeMillis();
        startTime = startTime + pauseEnd - pauseStart;
        endTime =0;
        pauseStart =0;
        pauseEnd =0;
        elapsedTime =0;
    }

    public void stop()
    {
        if(startTime ==0) {return;}
        endTime =System.currentTimeMillis();
        elapsedTime =(endTime - startTime) - (pauseEnd - pauseStart);
        startTime =0;
        endTime =0;
        pauseStart =0;
        pauseEnd =0;
    }

    public long getElapsedTimeSec()
    {
        return elapsedTime /1000;
    }

    public long getElapsedTimeMs()
    {
        return elapsedTime;
    }

    public String getElapsedTimeTxt()
    {
        return timeToHMS(getElapsedTimeSec());
    }

    public static String timeToHMS(long tempsS) {

        // IN : (long) time in seconds
        // OUT : (String) time format: "1 h 26 min 3 s"

        int h = (int) (tempsS / 3600);
        int m = (int) ((tempsS % 3600) / 60);
        int s = (int) (tempsS % 60);

        String r="";

        if(h>0) {r+=h+" h ";}
        if(m>0) {r+=m+" min ";}
        if(s>0) {r+=s+" s";}
        if(h<=0 && m<=0 && s<=0) {r="0 s";}

        return r;
    }

} // class Chrono