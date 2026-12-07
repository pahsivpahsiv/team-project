package use_case.player_connected;

import entity.GameState;
import entity.Player;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Adds player to GameState.
 * Should always be the first message sent by a player.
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
        Player player = new Player(inputData.username(), inputData.playerId());
        game.addPlayer(player);
        presenter.prepareSuccessView(MessageType.PLAYER_CONNECTED_RETURN,
                new PlayerConnectedOutputData(inputData.playerId(), game.getUsernames()));
    }
}
