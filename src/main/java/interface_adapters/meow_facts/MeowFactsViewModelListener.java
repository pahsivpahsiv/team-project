package interface_adapters.meow_facts;

/**
 * Implemented by the view so it is told when the Meow Facts state changes.
 */
public interface MeowFactsViewModelListener {
    void stateChanged();
}
