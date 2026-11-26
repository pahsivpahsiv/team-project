package interface_adapters.start_game;

import java.util.ArrayList;
import java.util.List;

public class StartGameViewModel {

    public static final String VIEW_NAME = "start game";

    private StartGameState state = new StartGameState();

    private final List<StartGameViewModelListener> listeners =
            new ArrayList<>();

    public StartGameState getState() {
        return state;
    }

    public void setState(StartGameState state) {
        this.state = state;
    }

    public void addListener(StartGameViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (StartGameViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}