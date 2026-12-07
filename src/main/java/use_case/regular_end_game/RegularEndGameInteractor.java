package use_case.regular_end_game;

import entity.GameState;
import entity.Player;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;
import use_case.no_sets.NormalSetChecker;
import use_case.no_sets.SetCheckerStrategy;
import use_case.set_check.AntiSetChecker;
import use_case.set_check.GhostSetChecker;

import java.util.ArrayList;

/**
 * Ends the game normally; normally means that the deck is empty and no set is left on the field.
 */
public class RegularEndGameInteractor implements RegularEndGameInputBoundary {

    private final ServerOutputBoundary regularEndGamePresenter;
    private final GameState gameState;
    private final SetCheckerStrategy setChecker;

    public RegularEndGameInteractor(ServerOutputBoundary regularEndGamePresenter,
                                    GameState gameState) {
        this(regularEndGamePresenter, gameState, checkerFor(gameState));
    }

    /**
     * Creates the interactor with a specific set checker (used by tests).
     */
    public RegularEndGameInteractor(ServerOutputBoundary regularEndGamePresenter,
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

        // This runs after every Set Check, so "not over yet" is the normal case,
        // not an error: return quietly instead of sending every player a fail message.
        if (!isGameOver()) {
            return;
        }

        gameState.setStatus(GameState.GameStatus.ENDED);
        gameState.stopClock(System.nanoTime());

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
        regularEndGamePresenter.prepareSuccessView(MessageType.END_GAME_RETURN, outputData);
    }

    /**
     * Returns whether the game is over: the deck is empty and no set is left on the field
     */
    private boolean isGameOver() {
        // Checking the deck is instant, so do it first: for most of the game it isn't empty,
        // and && then skips the slower search through every group on the field.
        return gameState.getCardStuff().getDeck().isEmpty()
                && !hasSetOnField(gameState.getCardStuff().getField(),
                                  groupSize(gameState.getMode()));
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
