package interface_adapters.no_sets;

import java.util.ArrayList;
import java.util.List;

public class NoSetsViewModel {

    public static final String VIEW_NAME = "no sets";

    private NoSetsState state = new NoSetsState();

    private final List<NoSetsViewModelListener> listeners = new ArrayList<>();

    public NoSetsState getState() {
        return state;
    }

    public void setState(NoSetsState state) {
        this.state = state;
    }

    public void addListener(NoSetsViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (NoSetsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
