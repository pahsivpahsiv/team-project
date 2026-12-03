package network.server;

import network.messages.NetworkMessage;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

public record GameCommand(Runnable runnable, NetworkMessage inputData, int playerId, long timeStamp) implements Delayed {
    public void run() {
        runnable.run();
    }

    public NetworkMessage getInputData() {
        return inputData;
    }

    @Override
    public long getDelay(@NotNull TimeUnit unit) {
        return 0;
    }

    @Override
    public int compareTo(@NotNull Delayed o) {
        return 0;
    }
}
