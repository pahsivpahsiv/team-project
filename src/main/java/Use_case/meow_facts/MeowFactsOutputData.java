package use_case.meow_facts;

import network.messages.NetworkMessage;

public record MeowFactsOutputData(String body) implements NetworkMessage {
}
