package interface_adapters.regular_end_game;

import use_case.regular_end_game.RegularEndGameInputBoundary;

/**
 * The controller for the Regular End Game use case.
 */
public class RegularEndGameController {

    private final RegularEndGameInputBoundary regularEndGameInteractor;

    public RegularEndGameController(RegularEndGameInputBoundary regularEndGameInteractor) {
        this.regularEndGameInteractor = regularEndGameInteractor;
    }

    /**
     * Tries to end the game. Call this whenever the game might be over,
     * e.g. after the last cards are taken from the deck.
     */
    public void execute() {
        regularEndGameInteractor.execute();
    }
}
