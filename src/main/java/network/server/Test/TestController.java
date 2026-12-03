package network.server.Test;

import interface_adapters.ControllerInterface;
import network.messages.NetworkMessage;
import network.server.outputs.ServerOutputBoundary;

import static network.messages.message_types.MessageType.TEST_RETURN_MESSAGE;


public class TestController implements ControllerInterface {
    private final ServerOutputBoundary exit;

    public TestController(ServerOutputBoundary exit) {
        this.exit = exit;
    }

    @Override
    public void execute(NetworkMessage input) {
        System.out.println("(TestController) Successfully Executed. Message: " + ((TestMessage)input).body());
        exit.prepareSuccessView(TEST_RETURN_MESSAGE, input);
    }
}
