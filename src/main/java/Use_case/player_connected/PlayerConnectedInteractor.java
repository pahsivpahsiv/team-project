package use_case.player_connected;

/**
 * Adds player to ServerPresenter (i.e. the server return path).
 * Should always be the first message sent by a player.
 * TODO: Unit tests
 */
public class PlayerConnectedInteractor implements PlayerConnectedInputBoundary {
    final PlayerConnectedOutputBoundary presenter;
    public PlayerConnectedInteractor(PlayerConnectedOutputBoundary presenter){
        this.presenter = presenter;
    }
    @Override
    public void execute(PlayerConnectedInputData inputData){
        presenter.prepareSuccessView(new PlayerConnectedOutputData(inputData.playerId(),inputData.socket()));
    }
}
