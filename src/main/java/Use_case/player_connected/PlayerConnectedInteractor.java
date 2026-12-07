package use_case.player_connected;

import entity.GameState;
import entity.Player;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Adds player to ServerPresenter (i.e. the server return path).
 * Should always be the first message sent by a player.
 * TODO: Unit tests
 * Currently no longer used to connect to ServerPresenter.
 */
public class PlayerConnectedInteractor implements PlayerConnectedInputBoundary {
    final ServerOutputBoundary presenter;
    final GameState game;
    public PlayerConnectedInteractor(ServerOutputBoundary presenter, GameState game){
        this.presenter = presenter;
        this.game = game;
    }
    @Override
    public void execute(PlayerConnectedInputData inputData){
        int playerId = ThreadLocalRandom.current().nextInt();
        Player player = new Player(inputData.username(), playerId);
        game.addPlayer(player);
        presenter.prepareSuccessView(MessageType.PLAYER_CONNECTED_RETURN, new PlayerConnectedOutputData(playerId));
    }
}
