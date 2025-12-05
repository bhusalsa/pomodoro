public class SimpleSessionConfig {
    private int workMinutes;
    private int breakMinutes;
    private int longBreakMinutes;
    private boolean autoStartNext;

    // Default constructor
    public SimpleSessionConfig() {
        this(25, 5, 15, false); // 25/5/15 with autoStartNext disabled
    }

    // Full constructor
    public SimpleSessionConfig(int workMinutes,
                               int breakMinutes,
                               int longBreakMinutes,
                               boolean autoStartNext) {
        this.workMinutes = clamp(workMinutes, 1, 180);
        this.breakMinutes = clamp(breakMinutes, 1, 60);
        this.longBreakMinutes = clamp(longBreakMinutes, 1, 60);
        this.autoStartNext = autoStartNext;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    // Getters / setters

    public int getWorkMinutes() {
        return workMinutes;
    }

    public void setWorkMinutes(int workMinutes) {
        this.workMinutes = clamp(workMinutes, 1, 180);
    }

    public int getBreakMinutes() {
        return breakMinutes;
    }

    public void setBreakMinutes(int breakMinutes) {
        this.breakMinutes = clamp(breakMinutes, 1, 60);
    }

    public int getLongBreakMinutes() {
        return longBreakMinutes;
    }

    public void setLongBreakMinutes(int longBreakMinutes) {
        this.longBreakMinutes = clamp(longBreakMinutes, 1, 60);
    }

    public boolean isAutoStartNext() {
        return autoStartNext;
    }

    public void setAutoStartNext(boolean autoStartNext) {
        this.autoStartNext = autoStartNext;
    }
}
