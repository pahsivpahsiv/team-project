package view;

import javax.swing.*;

/**
 * An interface used for SceneBuilders. Flexible type with SceneLoader. Corresponds to Clean Architecture's views
 * and implementations receive conrollers in their constructors
 * All scenes should implement this class and populate its builderSequence method with the steps.
 */
public interface ISceneBuilder {
    public JPanel getMainPanel();

    /**
     * The typical Builder pattern returning its value, called at the end of builderSequence (exposed so you technically
     * have a way of building scenes in a different way even though you shouldn't)
     * @return This builder's mainPanel, after it's built
     */
    public JPanel build();

    /**
     * A sequence of builder commands, defined *in* the builder to ensure a strict call order (technically this makes it
     * more rigid but like ehhhhhhhhhhhhh you're never building the scenes any other way so nyeh I say)
     * @return This builder's mainPanel, after it's built (the result of build(), called at the end of the sequence)
     */
    public JPanel builderSequence();

    /**
     * A callback run by SceneLoader when this scene is swapped in to register listeners
     */
    default void onEnter() {}

    /**
     * A callback run by SceneLoader before this scene is swapped out to deregister listeners
     */
    default void onExit() {}
}
