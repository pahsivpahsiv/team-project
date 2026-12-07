package interface_adapters.settings;

import java.util.ArrayList;
import java.util.List;

public class SettingsViewModel {

    private SettingsState state = new SettingsState();

    private final List<SettingsViewModelListener> listeners = new ArrayList<>();

    public SettingsState getState() {
        return state;
    }

    public void setState(SettingsState state) {
        this.state = state;
    }

    public void addListener(SettingsViewModelListener listener) {
        listeners.add(listener);
    }

    public void removeListener(SettingsViewModelListener listener) {
        listeners.remove(listener);
    }

    public void notifyStateChanged() {
        for (SettingsViewModelListener listener : List.copyOf(listeners)) {
            listener.stateChanged();
        }
    }
}
