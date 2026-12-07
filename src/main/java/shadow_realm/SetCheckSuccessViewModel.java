package shadow_realm;

import java.util.ArrayList;
import java.util.List;

public class SetCheckSuccessViewModel {
    public static final String VIEW_NAME = "set found";

    private SetCheckState state = new SetCheckState();

    private final List<SetCheckViewModelListener> listeners = new ArrayList<>();

    public SetCheckState getState() {
        return state;
    }

    public void setState(SetCheckState state) {
        this.state = state;
    }

    public void addListener(SetCheckViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SetCheckViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
