package network.messages.message_types;

import network.messages.NetworkMessage;
import network.server.Test.TestMessage;
import use_case.no_sets.SetsOutputData;

/**
 * Stores information on all types of NetworkRequests and the ClientMessages they contain.
 * Currently only contains information for server-bound requests.
 */
public enum MessageType{
    SET_CHECK(SetCheckMessage.class),
    NO_SETS(NoSetsMessage.class),
    NO_SETS_RETURN(SetsOutputData.class),
    START_GAME(StartGameMessage.class),
    MEOW_FACTS(MeowFactsMessage.class),
    PLAYER_CONNECTED(PlayerConnectedMessage.class),
    SET_USERNAME(SetUsernameMessage.class),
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