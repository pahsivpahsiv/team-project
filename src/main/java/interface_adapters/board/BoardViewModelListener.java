package interface_adapters.board;

// corresponds to the "GameBuilder" view - naming problem comes from the fact that that class *has-a* board so it would
// be a misnomer; hence the interface adapters are called "board" to avoid clashing the GameState BO and BoardState
public interface BoardViewModelListener {
    void stateChanged();
}
