package network.server.outputs;

public record PlayerSocket(int playerId, ServerSocketBroadcaster broadcaster) {
    @Override
    public boolean equals(Object o){
        if (o instanceof Integer) {
            return o.equals(playerId);
        } else {
            return o.equals(this);
        }
    }
}
