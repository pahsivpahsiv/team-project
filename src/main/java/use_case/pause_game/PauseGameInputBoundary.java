package use_case.pause_game;

import use_case.UsecaseInputBoundary;

/**
 * Input boundary for the Pause Game use case.
 */
public interface PauseGameInputBoundary extends UsecaseInputBoundary {
    /**
     * Pauses the current game.
     */
    void pause();

    /**
     * Resumes the current game.
     */
    void resume();
}