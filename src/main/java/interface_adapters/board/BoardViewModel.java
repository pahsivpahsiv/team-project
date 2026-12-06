package interface_adapters.board;

import java.util.ArrayList;
import java.util.List;

// corresponds to the "GameBuilder" view - naming problem comes from the fact that that class *has-a* board so it would
// be a misnomer; hence the interface adapters are called "board" to avoid clashing the GameState BO and BoardState
public class BoardViewModel {
    public static final String VIEW_NAME = "game";

    private BoardState state = new BoardState();
    private final List<BoardViewModelListener> listeners = new ArrayList<>();

    public BoardState getState() { return state; }
    public void setState(BoardState state) { this.state = state; }

    public void addListener(BoardViewModelListener listener) { listeners.add(listener); }
    public void removeListener(BoardViewModelListener listener) { listeners.remove(listener); }

    public void notifyStateChanged() {
        for (BoardViewModelListener listener : List.copyOf(listeners)) {
            listener.stateChanged();
        }
    }
}