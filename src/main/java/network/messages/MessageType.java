package network.messages;

import network.server.Test.TestMessage;
import use_case.end_game.EndGameInputData;
import use_case.end_game.EndGameOutputData;
import use_case.meow_facts.MeowFactsInputData;
import use_case.meow_facts.MeowFactsOutputData;
import use_case.no_sets.NoSetsInputData;
import use_case.no_sets.SetsOutputData;
import use_case.player_connected.PlayerConnectedInputData;
import use_case.player_connected.PlayerConnectedOutputData;
import use_case.player_disconnected.PlayerDisconnectedInputData;
import use_case.player_disconnected.PlayerDisconnectedOutputData;
import use_case.regular_end_game.RegularEndGameOutputData;
import use_case.set_check.SetCheckInputData;
import use_case.set_check.SetCheckOutputData;
import use_case.set_username.SetUsernameInputData;
import use_case.set_username.SetUsernameOutputData;
import use_case.start_game.StartGameInputData;
import use_case.start_game.StartGameOutputData;
import use_case.pause_game.PauseGameInputData;
import use_case.pause_game.PauseGameOutputData;

/**
 * Stores information on all types of NetworkRequests and the ClientMessages they contain.
 * Currently only contains information for server-bound requests.
 */
public enum MessageType{

    FAILED(ErrorMessage.class),

    SET_CHECK(SetCheckInputData.class),
    SET_CHECK_RETURN(SetCheckOutputData.class),

    NO_SETS(NoSetsInputData.class),
    NO_SETS_RETURN(SetsOutputData.class),

    START_GAME(StartGameInputData.class),
    START_GAME_RETURN(StartGameOutputData.class),

    PAUSE_GAME(PauseGameInputData.class),
    PAUSE_GAME_RETURN(PauseGameOutputData.class),

    MEOW_FACTS(MeowFactsInputData.class),
    MEOW_FACTS_RETURN(MeowFactsOutputData.class),

    PLAYER_CONNECTED(PlayerConnectedInputData.class),
    PLAYER_CONNECTED_RETURN(PlayerConnectedOutputData.class),

    PLAYER_DISCONNECTED(PlayerDisconnectedInputData.class),
    PLAYER_DISCONNECTED_RETURN(PlayerDisconnectedOutputData.class),

    SET_USERNAME(SetUsernameInputData.class),
    SET_USERNAME_RETURN(SetUsernameOutputData.class),

    EARLY_END_GAME(EndGameInputData.class),
    EARLY_END_GAME_RETURN(EndGameOutputData.class),

    END_GAME(null),
    END_GAME_RETURN(RegularEndGameOutputData.class),

    TEST_MESSAGE(TestMessage.class),
    TEST_RETURN_MESSAGE(TestMessage.class);

    private final Class<? extends NetworkMessage> type;

    /**
     * Constructor for MessageType constants - passes along the class of the message.
     * @param type the type of the input data object needed.
     */
    MessageType(Class<? extends NetworkMessage> type) {
        this.type = type;
    }
    public Class<? extends NetworkMessage> getType(){
        return type;
    }

}