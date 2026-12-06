package UnitTest;

import interface_adapters.meow_facts.MeowFactsController;
import network.client.outputs.ClientOutput;
import network.client.outputs.ClientRequestComposer;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import network.messages.NetworkRequest;
import network.shared.CommandFactory;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import use_case.meow_facts.MeowFactsInteractor;

import java.util.HashMap;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class MeowFactsControllerTest {

    /**
     * Sends the controller's request through JSON, as the sockets do, and runs it on the "server".
     */
    @Test
    void testRequestReachesTheInteractor() {
        ObjectMapper mapper = new ObjectMapper();
        String[] sent = new String[1];
        ClientOutput output = new ClientOutput() {
            @Override
            public boolean send(NetworkRequest message) {
                sent[0] = mapper.writeValueAsString(message);
                return true;
            }

            @Override
            public void close() {
            }
        };
        new MeowFactsController(new ClientRequestComposer(output, 1)).execute();

        MeowFactsTestPresenter presenter = new MeowFactsTestPresenter();
        MeowFactsFakeApiAccess api = new MeowFactsFakeApiAccess();
        api.prepareSuccess();
        MeowFactsInteractor interactor = new MeowFactsInteractor(presenter, api);
        var executors = new HashMap<MessageType, Function<NetworkMessage, Runnable>>();
        executors.put(MessageType.MEOW_FACTS, data -> interactor::execute);

        NetworkRequest received = mapper.readValue(sent[0], NetworkRequest.class);
        new CommandFactory(executors).convert(received, 1).run();

        assertTrue(presenter.successful);
    }
}
