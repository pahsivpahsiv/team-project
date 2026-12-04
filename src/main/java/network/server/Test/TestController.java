package network.server.Test;

import network.messages.NetworkMessage;
import network.server.outputs.ServerOutputBoundary;

import static network.messages.MessageType.TEST_RETURN_MESSAGE;


public class TestController {
    private final ServerOutputBoundary exit;

    public TestController(ServerOutputBoundary exit) {
        this.exit = exit;
    }

    public void execute(NetworkMessage input) {
        System.out.println("(TestController) Successfully Executed. Message: " + ((TestMessage)input).body());
        exit.prepareSuccessView(TEST_RETURN_MESSAGE, input);
    }
}
