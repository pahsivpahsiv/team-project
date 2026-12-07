package app;

import data_access.MeowFactsApiAccess;
import entity.CardStuff;
import entity.GameState;
import entity.Player;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import network.server.ServerConnector;
import network.server.outputs.ServerBroadcasterManager;
import network.server.outputs.ServerPresenter;
import network.shared.CommandFactory;
import network.shared.GameQueue;
import use_case.end_game.EndGameInputData;
import use_case.end_game.EndGameInteractor;
import use_case.meow_facts.MeowFactsInteractor;
import use_case.no_sets.NoSetsInteractor;
import use_case.no_sets.NormalSetChecker;
import use_case.no_sets.SetCheckerStrategy;
import use_case.pause_game.PauseGameInputData;
import use_case.pause_game.PauseGameInteractor;
import use_case.player_connected.PlayerConnectedInputData;
import use_case.player_connected.PlayerConnectedInteractor;
import use_case.player_disconnected.PlayerDisconnectedInputData;
import use_case.player_disconnected.PlayerDisconnectedInteractor;
import use_case.regular_end_game.RegularEndGameInteractor;
import use_case.set_check.AntiSetChecker;
import use_case.set_check.GhostSetChecker;
import use_case.set_check.SetCheckInputData;
import use_case.set_check.SetCheckInteractor;
import use_case.start_game.StartGameInputData;
import use_case.start_game.StartGameInteractor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.DelayQueue;
import java.util.function.Function;

import static network.messages.MessageType.*;

// this is my attempt to replace ServerMainTemp from the netcode; it runs only on the host as one would expect
public class GameServer {
    private final GameState gameState =
            new GameState(new CardStuff(), GameState.GameMode.SET, new Player[] {});
    private final ServerBroadcasterManager broadcasterManager = new ServerBroadcasterManager();
    private final ServerPresenter presenter = new ServerPresenter(broadcasterManager);

    /**
     * Starts a connector and queue thread which track player joining and actions respectively
     */
    public void start() {
        GameQueue queue = new GameQueue(new CommandFactory(executors()), new DelayQueue<>(), broadcasterManager);
        ServerConnector connector = new ServerConnector(queue, 0, broadcasterManager);

        Thread connectorThread = new Thread(connector, "server-connector");
        connectorThread.setDaemon(true);
        connectorThread.start();

        Thread queueThread = new Thread(queue, "server-queue");
        queueThread.setDaemon(true);
        queueThread.start();
    }

    private Map<MessageType, Function<NetworkMessage, Runnable>> executors() {
        var executors = new HashMap<MessageType, Function<NetworkMessage, Runnable>>();

        var playerConnected = new PlayerConnectedInteractor(presenter, gameState);
        var playerDisconnected = new PlayerDisconnectedInteractor(presenter, gameState);
        var startGame = new StartGameInteractor(presenter, gameState);
        var pauseGame = new PauseGameInteractor(presenter, gameState);
        var endGame = new EndGameInteractor(presenter, gameState);
        var meowFacts = new MeowFactsInteractor(presenter, new MeowFactsApiAccess());

        executors.put(PLAYER_CONNECTED,
                d -> () -> playerConnected.execute((PlayerConnectedInputData) d));
        executors.put(PLAYER_DISCONNECTED, d -> () -> {
            broadcasterManager.removePlayer(((PlayerDisconnectedInputData) d).playerId());
            playerDisconnected.execute((PlayerDisconnectedInputData) d);
        });
        executors.put(START_GAME, d -> () -> {
            if (gameState.getStatus() == GameState.GameStatus.ENDED) {
                newRound();
            }
            startGame.execute((StartGameInputData) d);
        });
        executors.put(PAUSE_GAME,
                d -> () -> pauseGame.execute((PauseGameInputData) d));
        executors.put(EARLY_END_GAME,
                d -> () -> endGame.execute((EndGameInputData) d));
        executors.put(MEOW_FACTS,
                d -> meowFacts::execute);

        // we only know which mode we're in when the game starts
        executors.put(SET_CHECK, d -> () -> {
            new SetCheckInteractor(presenter, gameState).execute((SetCheckInputData) d);
            new RegularEndGameInteractor(presenter, gameState).execute();
        });
        executors.put(NO_SETS, d -> () -> {
            new NoSetsInteractor(presenter, gameState, checkerFor(gameState)).execute();
            new RegularEndGameInteractor(presenter, gameState).execute();
        });
        return executors;
    }

    /**
     * Resets things so the lobby can start another game after one ends
     */
    private void newRound() {
        gameState.setCardStuff(new CardStuff());
        gameState.setStatus(GameState.GameStatus.PLAYING);
        for (Player player : gameState.getPlayers()) {
            player.resetScore();
        }
    }

    private static SetCheckerStrategy checkerFor(GameState gameState) {
        return switch (gameState.getMode()) {
            case ANTI_SET -> new AntiSetChecker(gameState.getCardStuff());
            case GHOST_SET -> new GhostSetChecker(gameState.getCardStuff());
            default -> new NormalSetChecker(gameState.getCardStuff());
        };
    }
}
