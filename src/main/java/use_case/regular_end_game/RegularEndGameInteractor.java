package use_case.regular_end_game;

import entity.GameState;
import entity.Player;
import use_case.no_sets.NormalSetChecker;
import use_case.no_sets.SetCheckerStrategy;
import use_case.set_check.AntiSetChecker;
import use_case.set_check.GhostSetChecker;

import java.util.ArrayList;

/**
 * Ends the game normally; normally means that the deck is empty and no set is left on the field.
 */
public class RegularEndGameInteractor implements RegularEndGameInputBoundary {

    private final RegularEndGameOutputBoundary regularEndGamePresenter;
    private final GameState gameState;
    private final SetCheckerStrategy setChecker;

    public RegularEndGameInteractor(RegularEndGameOutputBoundary regularEndGamePresenter,
                                    GameState gameState) {
        this(regularEndGamePresenter, gameState, checkerFor(gameState));
    }

    /**
     * Creates the interactor with a specific set checker (used by tests).
     */
    public RegularEndGameInteractor(RegularEndGameOutputBoundary regularEndGamePresenter,
                                    GameState gameState,
                                    SetCheckerStrategy setChecker) {
        this.regularEndGamePresenter = regularEndGamePresenter;
        this.gameState = gameState;
        this.setChecker = setChecker;
    }

    @Override
    public void execute() {
        if (gameState.getStatus() == GameState.GameStatus.ENDED) {
            regularEndGamePresenter.prepareFailView("The game has already ended.");
            return;
        }

        if (!gameState.getCardStuff().getDeck().isEmpty()) {
            regularEndGamePresenter.prepareFailView("The deck still has cards.");
            return;
        }

        ArrayList<Integer> field = gameState.getCardStuff().getField();
        if (hasSetOnField(field, groupSize(gameState.getMode()))) {
            regularEndGamePresenter.prepareFailView("There is still a set on the field.");
            return;
        }

        gameState.setStatus(GameState.GameStatus.ENDED);

        ArrayList<Player> players = gameState.getPlayers();
        ArrayList<PlayerResult> results = new ArrayList<>();
        for (Player player : players) {
            // The game was finished, so its time counts towards each player's record.
            player.updateBestTime(gameState.getTime());
            results.add(new PlayerResult(player.getId(), player.getUsername(),
                    player.getScore(), player.getBestTime()));
        }

        RegularEndGameOutputData outputData = new RegularEndGameOutputData(
                results, findWinners(players), gameState.getTime());
        regularEndGamePresenter.prepareSuccessView(outputData);
    }

    /**
     * Returns the ids of the players who won which is everyone tied for the highest score.
     * A solo player is the winner of their own game.
     */
    private ArrayList<Integer> findWinners(ArrayList<Player> players) {
        ArrayList<Integer> winnerIds = new ArrayList<>();
        if (players.isEmpty()) {
            return winnerIds;
        }

        int highestScore = players.get(0).getScore();
        for (Player player : players) {
            highestScore = Math.max(highestScore, player.getScore());
        }

        for (Player player : players) {
            if (player.getScore() == highestScore) {
                winnerIds.add(player.getId());
            }
        }
        return winnerIds;
    }

    /**
     * Returns whether any group of `size` cards on the field is a valid set
     * for the current mode.
     */
    private boolean hasSetOnField(ArrayList<Integer> field, int size) {
        return searchGroups(field, size, 0, new ArrayList<>());
    }

    /**
     * Tries every group of cards and stops as soon as one is a set
     */
    private boolean searchGroups(ArrayList<Integer> field, int size, int start,
                                 ArrayList<Integer> chosen) {
        if (chosen.size() == size) {
            return setChecker.checkSet(new ArrayList<>(chosen));
        }
        for (int i = start; i < field.size(); i++) {
            chosen.add(field.get(i));
            if (searchGroups(field, size, i + 1, chosen)) {
                return true;
            }
            chosen.remove(chosen.size() - 1);
        }
        return false;
    }

    /**
     * How many cards make up one set in the given mode.
     */
    private static int groupSize(GameState.GameMode mode) {
        switch (mode) {
            case ANTI_SET:
                return 4;
            case GHOST_SET:
                return 6;
            default:
                return 3;
        }
    }

    private static SetCheckerStrategy checkerFor(GameState gameState) {
        switch (gameState.getMode()) {
            case ANTI_SET:
                return new AntiSetChecker(gameState.getCardStuff());
            case GHOST_SET:
                return new GhostSetChecker(gameState.getCardStuff());
            default:
                return new NormalSetChecker(gameState.getCardStuff());
        }
    }
}
