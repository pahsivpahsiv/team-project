package use_case.player_disconnected;

import entity.GameState;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

public class PlayerDisconnectedInteractor implements PlayerDisconnectedInputBoundary {
    private final ServerOutputBoundary presenter;
    private final GameState game;

    public PlayerDisconnectedInteractor(ServerOutputBoundary presenter, GameState game) {
        this.presenter = presenter;
        this.game = game;
    }

    @Override
    public void execute(PlayerDisconnectedInputData inputData) {
        if (game.getPlayer(inputData.playerId()) == null) {
            return;
        }
        game.removePlayer(inputData.playerId());
        presenter.prepareSuccessView(MessageType.PLAYER_DISCONNECTED_RETURN,
                new PlayerDisconnectedOutputData(inputData.playerId(), game.getUsernames()));
    }
}
