package UnitTest;

import network.messages.NetworkMessage;
import network.messages.message_types.MessageType;
import network.server.outputs.ServerOutputBoundary;
import use_case.meow_facts.MeowFactsOutputBoundary;
import use_case.meow_facts.MeowFactsOutputData;

import java.io.IOException;
import java.net.Socket;

public class MeowFactsTestPresenter implements ServerOutputBoundary {
    public MeowFactsOutputData outputData;
    public boolean successful;
    public boolean failed;
    @Override
    public void prepareSuccessView(MessageType type, NetworkMessage outputData) {
        this.outputData = (MeowFactsOutputData) outputData;
        successful = true;
    }

    @Override
    public void prepareFailView(String message) {
        failed = true;
    }

    @Override
    public int addPlayer(int playerId, Socket socket) throws IOException {
        return 0;
    }
}
