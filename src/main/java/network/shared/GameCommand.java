package network.shared;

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

    /**
     * From Delay interface. TODO: Implement.
     * @param unit the time unit
     * @return
     */
    @Override
    public long getDelay(@NotNull TimeUnit unit) {
        return 0;
    }

    /**
     * From Delay interface. TODO: Implement.
     * @param o the object to be compared.
     * @return
     */
    @Override
    public int compareTo(@NotNull Delayed o) {
        return 0;
    }
}
