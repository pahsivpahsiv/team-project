package app.scene_builders;

import javax.swing.*;

/**
 * An interface that extends IAppBuilder meant for SceneBuilders. Used as a flexible type with SceneLoader.
 * All scenes should implement this class and populate its builderSequence method with the steps.
 */
public interface ISceneBuilder extends IAppBuilder {
    @Override
    default JFrame getApplication() {
        return getParent().getApplication();
    }
    public JPanel getMainPanel();

    public IAppBuilder getParent();

    public JPanel build();
    public JPanel builderSequence();
}
