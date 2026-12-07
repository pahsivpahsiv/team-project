package view;

import app.FlatLafSetup;
import app.GameServer;

import data_access.FilePlayerDataAccessObject;

import interface_adapters.ViewManagerModel;
import interface_adapters.board.BoardViewModel;
import interface_adapters.end_game.EndGameController;
import interface_adapters.end_game.EndGamePresenter;
import interface_adapters.end_game.EndGameViewModel;
import interface_adapters.lobby.LobbyMeowFactsPresenter;
import interface_adapters.lobby.LobbyViewModel;
import interface_adapters.meow_facts.MeowFactsController;
import interface_adapters.no_sets.NoSetsClientController;
import interface_adapters.no_sets.NoSetsClientPresenter;
import interface_adapters.pause_game.PauseGameClientController;
import interface_adapters.pause_game.PauseGamePresenter;
import interface_adapters.player_connected.PlayerConnectedPresenter;
import interface_adapters.player_disconnected.PlayerDisconnectedPresenter;
import interface_adapters.regular_end_game.RegularEndGamePresenter;
import interface_adapters.regular_end_game.RegularEndGameViewModel;
import interface_adapters.set_check.SetCheckClientController;
import interface_adapters.set_check.SetCheckClientPresenter;
import interface_adapters.set_username.SetUsernameController;
import interface_adapters.set_username.SetUsernamePresenter;
import interface_adapters.set_username.SetUsernameViewModel;
import interface_adapters.settings.SettingsController;
import interface_adapters.settings.SettingsPresenter;
import interface_adapters.settings.SettingsViewModel;
import interface_adapters.start_game.StartGameClientController;
import interface_adapters.start_game.StartGamePresenter;

import network.client.ClientConnector;
import network.client.outputs.ClientRequestComposer;
import network.client.outputs.ClientSocketBroadcaster;
import network.client.outputs.SwitchableNetwork;
import network.messages.ErrorMessage;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import network.server.ServerConnector;
import network.shared.CommandFactory;
import network.shared.GameQueue;

import ui.animation.TheForce;
import use_case.end_game.EndGameOutputData;
import use_case.meow_facts.MeowFactsOutputData;
import use_case.no_sets.SetsOutputData;
import use_case.pause_game.PauseGameOutputData;
import use_case.player_connected.PlayerConnectedOutputData;
import use_case.player_disconnected.PlayerDisconnectedOutputData;
import use_case.regular_end_game.RegularEndGameOutputData;
import use_case.set_check.SetCheckOutputData;
import use_case.set_username.SetUsernameInteractor;
import use_case.start_game.StartGameOutputData;
import use_case.update_settings.SettingsDataAccessInterface;
import use_case.update_settings.Theme;
import use_case.update_settings.UpdateSettingsInteractor;
import use_case.update_settings.UpdateSettingsOutputData;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Function;

import static network.messages.MessageType.*;

/**
 * The primary builder for the application, scenes implementing ISceneBuilder are built within this builder's JFrame
 */
public class AppBuilder {
    private final JFrame application = new JFrame("Set");
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final SceneLoader sceneLoader = new SceneLoader(application, viewManagerModel);

    private final FilePlayerDataAccessObject playerDataAccess;
    private final SettingsDataAccessInterface settingsDataAccess;

    // Necessary for client controllers
    private final SwitchableNetwork network = new SwitchableNetwork();

    // Screens correspond to view models
    private final BoardViewModel boardViewModel = new BoardViewModel();
    private final LobbyViewModel lobbyViewModel = new LobbyViewModel();
    private final SetUsernameViewModel setUsernameViewModel = new SetUsernameViewModel();
    private final SettingsViewModel settingsViewModel = new SettingsViewModel();
    private final EndGameViewModel endGameViewModel = new EndGameViewModel();
    private final RegularEndGameViewModel regularEndGameViewModel = new RegularEndGameViewModel();

    // Server replies are routed by message type to a client presenter (ClientMainTemp does one of these)
    private final Map<MessageType, Function<NetworkMessage, Runnable>> clientExecutors = new HashMap<>();

    private LobbyMeowFactsPresenter meowPresenter; // set in addLobbyScene, also used for failures
    private GameServer server; // only on the host; started the first time they host
    private ClientSocketBroadcaster connection; // our socket to the server, closed when we leave

    public AppBuilder(Path appDataDir, SettingsDataAccessInterface settingsDataAccess) {
        this.playerDataAccess = new FilePlayerDataAccessObject(
                appDataDir.resolve("players.txt").toString());
        this.settingsDataAccess = settingsDataAccess;
    }

    public AppBuilder setupApplication() {
        application.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        application.setPreferredSize(new Dimension(1280, 800));
        application.setMinimumSize(new Dimension(960, 640));
        return this;
    }

    public AppBuilder addMenuScene() {
        sceneLoader.register(MenuBuilder.VIEW_NAME, new MenuBuilder(
                this::hostLobby,
                this::joinLobby,
                () -> show(SetUsernameViewModel.VIEW_NAME),
                application::dispose));
        return this;
    }

    public AppBuilder addSettingsScene() {
        var presenter = new SetUsernamePresenter(setUsernameViewModel);
        var controller = new SetUsernameController(
                new SetUsernameInteractor(playerDataAccess, presenter));

        var settingsPresenter = new SettingsPresenter(settingsViewModel,lobbyViewModel);
        var settingsController = new SettingsController(
                new UpdateSettingsInteractor(settingsDataAccess, settingsPresenter));
        settingsPresenter.prepareSuccessView(new UpdateSettingsOutputData(settingsDataAccess.load()));
        settingsViewModel.addListener(this::applyMotionSetting);
        applyMotionSetting();

        sceneLoader.register(SetUsernameViewModel.VIEW_NAME, new SettingsBuilder(
                setUsernameViewModel, controller,
                settingsViewModel, settingsController,
                theme -> FlatLafSetup.apply(Theme.valueOf(theme)),
                () -> show(MenuBuilder.VIEW_NAME)));
        return this;
    }

    public AppBuilder addLobbyScene() {
        var startGame = new StartGameClientController(network);
        var meowFacts = new MeowFactsController(network);
        var startPresenter = new StartGamePresenter(boardViewModel, viewManagerModel); // switches to the game
        meowPresenter = new LobbyMeowFactsPresenter(lobbyViewModel);
        clientExecutors.put(START_GAME_RETURN,
                d -> () -> startPresenter.prepareSuccessView((StartGameOutputData) d));
        clientExecutors.put(MEOW_FACTS_RETURN,
                d -> () -> meowPresenter.prepareSuccessView((MeowFactsOutputData) d));
        var joinedPresenter = new PlayerConnectedPresenter(lobbyViewModel);
        var leftPresenter = new PlayerDisconnectedPresenter(lobbyViewModel);
        clientExecutors.put(PLAYER_CONNECTED_RETURN,
                d -> () -> joinedPresenter.prepareSuccessView((PlayerConnectedOutputData) d));
        clientExecutors.put(PLAYER_DISCONNECTED_RETURN,
                d -> () -> leftPresenter.prepareSuccessView((PlayerDisconnectedOutputData) d));

        sceneLoader.register(LobbyViewModel.VIEW_NAME, new LobbyBuilder(
                lobbyViewModel, startGame, meowFacts, this::leaveLobby, settingsDataAccess.load().defaultMode()));
        return this;
    }

    public AppBuilder addGameScene() {
        var setCheck = new SetCheckClientController(network);
        var noSets = new NoSetsClientController(network);
        var pause = new PauseGameClientController(network);
        var endGame = new EndGameController(network);

        var setCheckPresenter = new SetCheckClientPresenter(boardViewModel);
        var noSetsPresenter = new NoSetsClientPresenter(boardViewModel);
        clientExecutors.put(SET_CHECK_RETURN,
                d -> () -> setCheckPresenter.prepareSuccessView((SetCheckOutputData) d));
//        clientExecutors.put(SET_CHECK_FAIL,
//                d -> () -> setCheckPresenter.prepareFailView((SetCheckFailData) d));
        clientExecutors.put(NO_SETS_RETURN,
                d -> () -> noSetsPresenter.prepareSuccessView((SetsOutputData) d));

        var pausePresenter = new PauseGamePresenter(boardViewModel);
        clientExecutors.put(PAUSE_GAME_RETURN,
                d -> () -> pausePresenter.prepareSuccessView((PauseGameOutputData) d));

        clientExecutors.put(FAILED, d -> () -> {
            ErrorMessage error = (ErrorMessage) d;
            switch (error.type()) {
                case SET_CHECK -> setCheckPresenter.prepareFailView(error.message());
                case NO_SETS -> noSetsPresenter.prepareFailView(error.message());
                case PAUSE_GAME -> pausePresenter.prepareFailView(error.message());
                case MEOW_FACTS -> meowPresenter.prepareFailView(error.message());
                default -> System.out.println("(AppBuilder) Server error for " + error.type() + ": " + error.message());
            }
        });

        sceneLoader.register(BoardViewModel.VIEW_NAME,
                new GameBuilder(boardViewModel, settingsViewModel, setCheck, noSets, pause, endGame));
        return this;
    }

    public AppBuilder addEndGameScene() {
        var earlyPresenter = new EndGamePresenter(endGameViewModel);
        var regularPresenter = new RegularEndGamePresenter(regularEndGameViewModel);

        clientExecutors.put(EARLY_END_GAME_RETURN, d -> () -> {
            regularEndGameViewModel.getState().setRows(new ArrayList<>());
            earlyPresenter.prepareSuccessView((EndGameOutputData) d);
            show(EndGameBuilder.VIEW_NAME);
        });
        clientExecutors.put(END_GAME_RETURN, d -> () -> {
            regularPresenter.prepareSuccessView((RegularEndGameOutputData) d);
            show(EndGameBuilder.VIEW_NAME);
        });

        sceneLoader.register(EndGameBuilder.VIEW_NAME, new EndGameBuilder(
                regularEndGameViewModel, endGameViewModel,
                () -> show(LobbyViewModel.VIEW_NAME),
                this::leaveLobby));
        return this;
    }

    public JFrame build() {
        show(MenuBuilder.VIEW_NAME);
        return application;
    }

    private void show(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }

    private void hostLobby() {
        if (server == null) {
            try {
                GameServer newServer = new GameServer();
                newServer.start();
                server = newServer;
            } catch (RuntimeException e) {
                // Usually means something else is already using the port.
                System.out.println("Could not start the server: " + e.getMessage());
                return;
            }
        }

        lobbyViewModel.getState().setHost(true);
        joinLobby("localhost");
    }

    /**
     * Creates a lobby and exposes a joinable link
     */
    private void joinLobby(String address) {
        try {
            // port of ClientMainTemp
            ClientConnector connector = new ClientConnector(address, ServerConnector.PORT);
            ClientSocketBroadcaster broadcaster = connector.getBroadCaster();
            // server reads the first line as our username
            broadcaster.send(username());

            GameQueue inbound = new GameQueue(new CommandFactory(clientExecutors), new LinkedBlockingQueue<>());

            connection = broadcaster;

            // server gives us back an id
            startDaemon(connector.getReceiver(inbound,
                    id -> boardViewModel.getState().setPlayerId(id),
                    () -> SwingUtilities.invokeLater(() -> lostHost(broadcaster))),
                    "client-receiver");
            startDaemon(inbound, "client-queue");
            network.connect(new ClientRequestComposer(broadcaster, 0));

            show(LobbyViewModel.VIEW_NAME);
        } catch (Exception e) {
            // TODO: probably show this in the join popup
            System.out.println("Could not connect: " + e.getMessage());
        }
    }

    /**
     * Runs when a connection closes. If the connection didn't change, the host died and we did nothing wrong
     */
    private void lostHost(ClientSocketBroadcaster closed) {
        if (connection != closed) {
            return; // pressed leave lobby or joined a different lobby somehow idk you tell me how that happened
        }
        leaveLobby();
        JOptionPane.showMessageDialog(application,
                "Lost the connection to the host, so the game has come to an unceremonious end.",
                "Disconnected", JOptionPane.INFORMATION_MESSAGE);
    }

    private void applyMotionSetting() {
        TheForce.reduceMotion = settingsViewModel.getState().isReduceMotion();
    }

    private String username() {
        String name = setUsernameViewModel.getState().getUsername();
        return name == null || name.isBlank() ? "Player" : name;
    }

    // I've always wanted to start my daemons and now you can as well! with the power of Multithreading™
    private static void startDaemon(Runnable task, String name) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);
        thread.start();
    }

    private void leaveLobby() {
        network.disconnect();
        if (connection != null) {
            try {
                connection.close();
            } catch (java.io.IOException e) {
                System.out.println("Could not close the connection: " + e.getMessage());
            }
            connection = null;
        }
        lobbyViewModel.getState().setHost(false);
        lobbyViewModel.getState().setPlayers(new ArrayList<>());
        show(MenuBuilder.VIEW_NAME);
    }
}
