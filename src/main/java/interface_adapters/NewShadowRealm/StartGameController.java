package interface_adapters.NewShadowRealm;
//
//import entity.GameState;
//import entity.Player;
//import use_case.start_game.StartGameInputBoundary;
//import use_case.start_game.StartGameInputData;
//
//public class StartGameController {
//
//    private final StartGameInputBoundary startGameInteractor;
//
//    public StartGameController(
//            StartGameInputBoundary startGameInteractor) {
//        this.startGameInteractor = startGameInteractor;
//    }
//
//    public void execute(GameState.GameMode mode,
//                        Player[] players) {
//
//        StartGameInputData inputData =
//                new StartGameInputData(mode, players);
//
//        startGameInteractor.execute(inputData);
//    }
//}