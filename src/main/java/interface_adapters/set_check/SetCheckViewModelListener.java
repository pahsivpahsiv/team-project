package interface_adapters.set_check;

/**
 * Implemented by the view so it is told when the Set Check state changes.
 */
public interface SetCheckViewModelListener {
    void stateChanged();
}
