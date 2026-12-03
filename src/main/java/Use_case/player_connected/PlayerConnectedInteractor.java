package use_case.player_connected;

import network.messages.message_types.MessageType;
import network.server.outputs.ServerOutputBoundary;

/**
 * Adds player to ServerPresenter (i.e. the server return path).
 * Should always be the first message sent by a player.
 * TODO: Unit tests
 * Currently no longer used to connect to ServerPresenter.
 */
public class PlayerConnectedInteractor implements PlayerConnectedInputBoundary {
    final ServerOutputBoundary presenter;
    public PlayerConnectedInteractor(ServerOutputBoundary presenter){
        this.presenter = presenter;
    }
    @Override
    public void execute(PlayerConnectedInputData inputData){
        presenter.prepareSuccessView(MessageType.PLAYER_CONNECTED_RETURN, new PlayerConnectedOutputData(inputData.playerId(),inputData.socket()));
    }
}
