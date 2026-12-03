package use_case.meow_facts;

import network.messages.InputMessage;
import network.messages.OutputMessage;

public record MeowFactsOutputData(String body) implements OutputMessage  {
}
