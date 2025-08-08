package wima2025_exhibit;

public class GameRecord {
    // Fields
    private static float maxTime = 30f;

    private int mask;
    private boolean buttonPressed;
    private boolean correctMask;
    private float time;
    private float score;
    private String playerId;

    // Constructor
    public GameRecord(int mask, boolean buttonPressed, boolean correctMask, float time, String playerId) {
        this.mask = mask;
        this.buttonPressed = buttonPressed;
        this.correctMask = correctMask;

        // Ensure time is between 0 and maxTime
        if (time < 0) {
            this.time = 0f;
        } else if (maxTime > 0 && time > maxTime) {
            this.time = maxTime;
        } else {
            this.time = time;
        }

        this.playerId = playerId;
        this.score = 0f;
    }

    // Static getter for maxTime
    public static float getMaxTime() {
        return maxTime;
    }

    // Static setter for maxTime
    public static void setMaxTime(float maxTime) {
        GameRecord.maxTime = maxTime;
    }

public static float computeScore(GameRecord game, float avg) {

    float time = game.getTime();
    boolean buttonPressed = game.isButtonPressed();
    boolean correctMask = game.isCorrectMask();

    if (correctMask != buttonPressed){return 0;}

    int maxScore = 10;
    float threshold = avg / 2;

    if (time <= threshold) {
        return (float) maxScore;
    } else {
        float deltaX = maxTime - threshold;
        float m = -maxScore / deltaX;
        float y = m * (time - threshold) + maxScore;
        return (float) Math.max(0, y);
    }
}

    // Convert to CSV line
    @Override
    public String toString() {
        return String.format("%s,%b,%b,%.2f,%.2f,%s", mask, buttonPressed, correctMask, time, score, playerId);
    }

    // Optional: Getters if needed externally
    public float getTime() { return time; }
    public String getPlayerId() { return playerId; }
    public boolean isCorrectMask() { return correctMask; }
    public boolean isButtonPressed() { return buttonPressed; }
    public int getMask() { return mask; }
    public float getScore() { return score; }
    public void setScore(float score) { this.score = score; }
}