package network.messages.message_types;

import network.messages.ClientMessage;
import network.server.Test.TestMessage;

/**
 * Stores information on all types of NetworkRequests and the ClientMessages they contain.
 * Currently only contains information for server-bound requests.
 */
public enum MessageType{
    SET_CHECK(SetCheckMessage.class),
    NO_SETS(NoSetsMessage.class),
    START_GAME(StartGameMessage.class),
    MEOW_FACTS(MeowFactsMessage.class),
    PLAYER_CONNECTED(PlayerConnectedMessage.class),
    TEST_MESSAGE(TestMessage.class),
    TEST_RETURN_MESSAGE(TestMessage.class);
    SET_USERNAME(SetUsernameMessage.class);

    private final Class<? extends ClientMessage> type;

    /**
     * Constructor for MessageType constants - passes along the class of the message.
     * @param type the type of the input data object needed.
     */
    MessageType(Class<? extends ClientMessage> type) {
        this.type = type;
    }
    public Class<? extends ClientMessage> getType(){
        return type;
    }

}