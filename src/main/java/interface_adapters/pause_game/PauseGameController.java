package interface_adapters.pause_game;

import use_case.pause_game.PauseGameInputBoundary;
import use_case.pause_game.PauseGameInputData;
import use_case.pause_game.PauseGameAction;

/**
 * The controller for the Pause Game use case.
 */
public class PauseGameController {

    private final PauseGameInputBoundary pauseGameInteractor;

    public PauseGameController(
            PauseGameInputBoundary pauseGameInteractor) {
        this.pauseGameInteractor = pauseGameInteractor;
    }

    public void pause() {
        pauseGameInteractor.execute(
                new PauseGameInputData(PauseGameAction.PAUSE)
        );
    }

    public void resume() {
        pauseGameInteractor.execute(
                new PauseGameInputData(PauseGameAction.RESUME)
        );
    }
}