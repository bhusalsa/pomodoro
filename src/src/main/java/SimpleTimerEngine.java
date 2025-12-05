public class SimpleTimerEngine {
    private SimpleSessionConfig config;
    private TimerState state = TimerState.IDLE;
    private SessionType sessionType = SessionType.WORK;
    private long sessionDurationMillis;
    private long sessionStartNano;
    private long pausedElapsedMillis;
    private double lastProgress;

    public SimpleTimerEngine(SimpleSessionConfig config) {
        if (config != null) {
            this.config = config;
            resetInternal();
        }
    }

    private void resetInternal(){
        this.state = TimerState.IDLE;
        this.sessionType = SessionType.WORK;
        this.sessionDurationMillis = 0;
        this.sessionStartNano = 0;
        this.pausedElapsedMillis = 0;
        this.lastProgress = 0.0;
    }

    public void startWork(){
        configureSession(SessionType.WORK);
    }

    public void startBreak(){
        configureSession(SessionType.BREAK);
    }

    private void configureSession(SessionType sessionType){
        this.sessionType = sessionType;
        if (sessionType == SessionType.WORK) {
            this.sessionDurationMillis = (long) config.getWorkMinutes() * 60 * 1000;
            this.state = TimerState.RUNNING_WORK;
        }
        else if (sessionType == SessionType.BREAK) {
            this.sessionDurationMillis = (long) config.getBreakMinutes() * 60 * 1000;
            this.state = TimerState.RUNNING_BREAK;
        }
        this.pausedElapsedMillis = 0;
        this.lastProgress = 0.0;
        this.sessionStartNano = System.nanoTime();
    }

    public void pause(){
        if (state != TimerState.RUNNING_WORK && state != TimerState.RUNNING_BREAK) {
            return;
        }
        long nowNano = System.nanoTime();
        pausedElapsedMillis = computeElapsedMillis(nowNano);
        pausedElapsedMillis = Math.max(0, Math.min(this.sessionDurationMillis, pausedElapsedMillis));
        this.state = TimerState.PAUSED;
    }

    public void resume(){
        if (state != TimerState.PAUSED) {
            return;
        }
        this.sessionStartNano = System.nanoTime();
        if(this.sessionType == SessionType.WORK)
            this.state = TimerState.RUNNING_WORK;
        if(this.sessionType == SessionType.BREAK)
            this.state = TimerState.RUNNING_BREAK;
    }

    public void reset(){
        resetInternal();
    }

    private long computeElapsedMillis(long nowNano){
        if (state == TimerState.RUNNING_WORK || state == TimerState.RUNNING_BREAK) {
            long diff = nowNano - sessionStartNano;
            long nano = diff / 1000000;
            nano += pausedElapsedMillis;
            return nano;
        }
        else if (state == TimerState.PAUSED) {
            return pausedElapsedMillis;
        }
        return 0;
    }

    public void updateFromClock(long currentNano){
        if (state != TimerState.RUNNING_WORK && state != TimerState.RUNNING_BREAK) {
            return;
        }
        if(sessionDurationMillis <= 0){
            this.lastProgress = 1.0;
            this.state = TimerState.IDLE;
            return;
        }
        long elapsedMillis = computeElapsedMillis(currentNano);
        if (elapsedMillis >= sessionDurationMillis) {
            elapsedMillis = sessionDurationMillis;
            this.lastProgress = 1.0;
            this.state = TimerState.IDLE;
        }
        if (elapsedMillis < sessionDurationMillis) {
            this.lastProgress = (double) elapsedMillis / sessionDurationMillis;
        }
    }

    public double getProgress(){
        return this.lastProgress;
    }

    public long getRemainingMillis(){
        return (long) Math.max(0, (sessionDurationMillis - (sessionDurationMillis * lastProgress)));
    }

    public TimerState getState(){
        return this.state;
    }

    public SessionType getSessionType(){
        return this.sessionType;
    }
}


