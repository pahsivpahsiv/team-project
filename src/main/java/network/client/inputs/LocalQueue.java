package network.client.inputs;

import interface_adapters.PresenterInterface;
import network.messages.NetworkRequest;
import network.messages.NetworkRequestDecoder;
import network.messages.message_types.MessageType;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Local version of GameQueue.
 * 90% of the code is copy and pasted from GameQueue. Perhaps this can be shared too.
 */
public class LocalQueue implements Runnable, ClientEntryPoint {
    private final HashMap<MessageType, PresenterInterface> presenterMap;
    private final ObjectMapper mapper;
    private final BlockingQueue<NetworkRequest> queue;
    private final NetworkRequestDecoder decoder;

    public LocalQueue(HashMap<MessageType, PresenterInterface> presenterMap) {
        this.presenterMap = presenterMap;
        this.queue = new LinkedBlockingQueue<>();
        this.mapper = new ObjectMapper();
        this.decoder = new NetworkRequestDecoder();
    }

    @Override
    public void run() {
        try {
            while (true) {
                System.out.println("(LocalQueue) Waiting to take new request!");
                NetworkRequest action = queue.take();
                System.out.println("(LocalQueue) Take successful: " + action.toString());
                process(action);
            }
        } catch (InterruptedException _){
            System.out.println("(LocalQueue) Run Interrupted");
        }
    }

    /**
     *
     * @param request NetworkRequest object from queue.
     */
    private void process(NetworkRequest request){
        // TODO: Handle failure view.
        System.out.println("(LocalQueue) Processing request!");
        presenterMap.get(request.type()).prepareSuccessView(decoder.decode(request));
        System.out.println("(LocalQueue) Request complete!");
    }

    @Override
    public void incomingMessage(String message) {
        NetworkRequest request = mapper.readValue(message, NetworkRequest.class);
        System.out.println("(LocalQueue) Parsing new request!");
        queue.offer(request);
    }
}
