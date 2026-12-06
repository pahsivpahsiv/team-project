package interface_adapters.lobby;

import java.util.ArrayList;
import java.util.List;

public class LobbyViewModel {
    public static final String VIEW_NAME = "lobby";

    private LobbyState state = new LobbyState();

    private final List<LobbyViewModelListener> listeners = new ArrayList<>();

    public LobbyState getState() {
        return state;
    }

    public void setState(LobbyState state) {
        this.state = state;
    }

    public void addListener(LobbyViewModelListener listener) {
        listeners.add(listener);
    }

    public void removeListener(LobbyViewModelListener listener) {
        listeners.remove(listener);
    }

    public void notifyStateChanged() {
        for (LobbyViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
