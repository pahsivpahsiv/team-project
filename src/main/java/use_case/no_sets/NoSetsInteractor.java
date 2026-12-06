package use_case.no_sets;

import entity.CardStuff;
import entity.GameState;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

import java.util.ArrayList;

import static network.messages.MessageType.NO_SETS_RETURN;

/**
 * The No Sets Interactor.
 */
public class NoSetsInteractor implements NoSetsInputBoundary {
    private final ServerOutputBoundary noSetsPresenter;
    private final CardStuff cardStuff;
    private final SetCheckerStrategy setChecker;

    public NoSetsInteractor (ServerOutputBoundary noSetsPresenter, GameState gameState,
                             SetCheckerStrategy setChecker) {
        this.noSetsPresenter = noSetsPresenter;
        this.cardStuff = gameState.getCardStuff();
        this.setChecker = setChecker;
    }

    @Override
    public void execute(NoSetsInputData data) {
        var inputData = data.inputData();
        boolean flag = true;
        outerloop:
        for (int i : inputData) {
            for (int j : inputData) {
                if (i == j) {
                    continue;
                }
                for (int k : inputData) {
                    if (i == k || j == k) {
                        continue;
                    }
                    ArrayList<Integer> ids = new ArrayList<>();
                    ids.add(i);
                    ids.add(j);
                    ids.add(k);
                    boolean result = setChecker.checkSet(ids);

                    if (result) {
                        noSetsPresenter.prepareFailView("There is a set on the field.");
                        flag = false;
                        break outerloop;
                    }
                }
            }
        }
        if (flag) {
            ArrayList<Integer> removeField = new ArrayList<>(inputData);
            ArrayList<Integer> newField = cardStuff.expandField();
            ArrayList<Integer> newCards = new ArrayList<>(newField);
            newCards.removeAll(removeField);
            SetsOutputData outputData = new SetsOutputData(newField, newCards);

            noSetsPresenter.prepareSuccessView(MessageType.NO_SETS_RETURN, outputData);
        }
    }
}
