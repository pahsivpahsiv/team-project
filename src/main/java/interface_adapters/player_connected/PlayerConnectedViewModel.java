package interface_adapters.player_connected;

import interface_adapters.no_sets.NoSetsState;
import interface_adapters.no_sets.NoSetsViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class PlayerConnectedViewModel {

    public static final String VIEW_NAME = "player connected";

    private PlayerConnectedState state = new PlayerConnectedState();

    private final List<PlayerConnectedViewModelListener> listeners = new ArrayList<>();

    public PlayerConnectedState getState() {
        return state;
    }

    public void setState(PlayerConnectedState state) {
        this.state = state;
    }

    public void addListener(PlayerConnectedViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (PlayerConnectedViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
