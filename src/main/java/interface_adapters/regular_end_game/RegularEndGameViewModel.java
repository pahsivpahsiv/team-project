package interface_adapters.regular_end_game;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the results screen shown when the game finishes.
 */
public class RegularEndGameViewModel {

    public static final String VIEW_NAME = "game results";

    private RegularEndGameState state = new RegularEndGameState();

    private final List<RegularEndGameViewModelListener> listeners = new ArrayList<>();

    public RegularEndGameState getState() {
        return state;
    }

    public void setState(RegularEndGameState state) {
        this.state = state;
    }

    public void addListener(RegularEndGameViewModelListener listener) {
        listeners.add(listener);
    }

    public void removeListener(RegularEndGameViewModelListener listener) {
        listeners.remove(listener);
    }

    public void notifyStateChanged() {
        for (RegularEndGameViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
