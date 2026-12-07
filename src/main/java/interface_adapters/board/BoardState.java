package interface_adapters.board;

import java.util.*;

// corresponds to the "GameBuilder" view - naming problem comes from the fact that that class *has-a* board so it would
// be a misnomer; hence the interface adapters are called "board" to avoid clashing the GameState BO and BoardState
public class BoardState {
    public enum BoardEvent {
        NONE,
        GAME_STARTED,
        SET_ACCEPTED,
        SET_REJECTED,
        NO_SETS_REJECTED,
        SET_TAKEN_BY_OTHER,
        FIELD_REFRESHED,
        PAUSED,
        RESUMED,
        GAME_OVER
    }

    // pre-refactor
    private int playerId; // local
    private String username = "";
    private LinkedHashMap<Integer, int[]> cardMap = new LinkedHashMap<>();
    private ArrayList<Integer> newCards = new ArrayList<>();
    private final HashMap<Integer, Integer> score = new HashMap<>();
    private entity.GameState.GameStatus status = entity.GameState.GameStatus.PLAYING;
    private long time;
    private String errorMessage;
    private ArrayList<Integer> field = new ArrayList<>();

    // post-refactor
    private int setSize = 3;
    private ArrayList<Integer> lastCards = new ArrayList<>();
    private BoardEvent lastEvent = BoardEvent.NONE;

    public LinkedHashMap<Integer, int[]> getCardMap() { return cardMap; }
    public void setCardMap(LinkedHashMap<Integer, int[]> field) { this.cardMap = new LinkedHashMap<>(field); }

    public void setField(ArrayList<Integer> field) {
        this.field = field;
    }

    public ArrayList<Integer> getField() {
        return field;
    }

    public int getScore(int playerId) { return score.getOrDefault(playerId, 0); }
    public void setScore(int playerId, int score) { this.score.put(playerId, score); }
    public HashMap<Integer, Integer> getScores() { return score; } // could make this readonly somehow?

    public boolean isPaused() { return status == entity.GameState.GameStatus.PAUSED; }

    // getters/setters

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public ArrayList<Integer> getNewCards() {
        return newCards;
    }

    public void setNewCards(ArrayList<Integer> newCards) {
        this.newCards = newCards;
    }

    public entity.GameState.GameStatus getStatus() {
        return status;
    }

    public void setStatus(entity.GameState.GameStatus status) {
        this.status = status;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getSetSize() {
        return setSize;
    }

    public void setSetSize(int setSize) {
        this.setSize = setSize;
    }

    public ArrayList<Integer> getLastCards() {
        return lastCards;
    }

    public void setLastCards(ArrayList<Integer> lastCards) {
        this.lastCards = lastCards;
    }

    public BoardEvent getLastEvent() {
        return lastEvent;
    }

    public void setLastEvent(BoardEvent lastEvent) {
        this.lastEvent = lastEvent;
    }
}
