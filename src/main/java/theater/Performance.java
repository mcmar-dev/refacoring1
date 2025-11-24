package theater;

/**
 * Class representing a performance of a play.
 */
public class Performance {

    private final String playID;
    private final int audience;

    public Performance(String playID, int audience) {
        this.playID = playID;
        this.audience = audience;
    }

    /**
     * Returns the identifier of the play for this performance.
     * @return the play ID
     */
    public String getPlayID() {
        return playID;
    }

    /**
     * Returns the size of the audience for this performance.
     * @return the audience count
     */
    public int getAudience() {
        return audience;
    }
}
