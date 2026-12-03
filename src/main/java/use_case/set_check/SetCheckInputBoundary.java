package use_case.set_check;

import use_case.UsecaseInputBoundary;

import java.util.ArrayList;

public interface SetCheckInputBoundary extends UsecaseInputBoundary {

    /**
     * Execute the Set Check Use Case.
     * @param inputData the input data for this use case
     */
    void execute(SetCheckInputData inputData);
}
