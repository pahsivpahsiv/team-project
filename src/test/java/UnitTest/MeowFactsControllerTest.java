package UnitTest;

import interface_adapters.clientout.NetworkInputBoundary;
import interface_adapters.meow_facts.MeowFactsController;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MeowFactsControllerTest {

    /**
     * A fake network that remembers what it was asked to send.
     */
    private static class FakeNetwork implements NetworkInputBoundary {
        private MessageType type;
        private NetworkMessage message;

        @Override
        public void sendMessage(MessageType type, NetworkMessage message) {
            this.type = type;
            this.message = message;
        }
    }

    @Test
    void testExecuteSendsMeowFactsRequest() {
        FakeNetwork network = new FakeNetwork();
        MeowFactsController controller = new MeowFactsController(network);

        controller.execute();

        assertEquals(MessageType.MEOW_FACTS, network.type);
        // The server can't decode a null message.
        assertNotNull(network.message);
    }
}
