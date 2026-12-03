package use_case.end_game;

import use_case.UsecaseInputBoundary;

/**
 * Input boundary for the End Game use case.
 */
public interface EndGameInputBoundary extends UsecaseInputBoundary {

    void execute(int id);
}
