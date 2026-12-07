package interface_adapters.meow_facts;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the Meow Facts use case.
 */
public class MeowFactsViewModel {

    public static final String VIEW_NAME = "meow facts";

    private MeowFactsState state = new MeowFactsState();

    private final List<MeowFactsViewModelListener> listeners = new ArrayList<>();

    public MeowFactsState getState() {
        return state;
    }

    public void setState(MeowFactsState state) {
        this.state = state;
    }

    public void addListener(MeowFactsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Stops notifying a listener. Called when its screen closes.
     */
    public void removeListener(MeowFactsViewModelListener listener) {
        listeners.remove(listener);
    }

    public void notifyStateChanged() {
        for (MeowFactsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
