package view;

import interface_adapters.ViewManagerModel;
import interface_adapters.ViewManagerModelListener;

import javax.swing.*;
import java.util.HashMap;

/**
 * Responsible for loading various scenes and starting the application window
 */
public class SceneLoader implements ViewManagerModelListener {
    private final JFrame activeApplication;
    private final ViewManagerModel viewManagerModel;
    private final HashMap<String, ISceneBuilder> scenes = new HashMap<>();

    private ISceneBuilder activeScene;
    private JPanel activeMainPanel;

    public SceneLoader(JFrame application, ViewManagerModel viewManagerModel) {
        this.activeApplication = application;
        this.viewManagerModel = viewManagerModel;
        viewManagerModel.addListener(this);
    }

    public void register(String viewName, ISceneBuilder scene) {
        scenes.put(viewName, scene);
    }

    @Override
    public void viewChanged() {
        // Presenters may fire this from the network thread.
        String name = viewManagerModel.getCurrentViewName();
        SwingUtilities.invokeLater(() -> enterScene(scenes.get(name)));
    }

    private void enterScene(ISceneBuilder scene) {
        if (activeScene != null) activeScene.onExit();
        if (activeMainPanel != null) activeApplication.remove(activeMainPanel);

        activeScene = scene;
        scene.onEnter();                              // listeners on, per-visit state reset
        activeMainPanel = scene.builderSequence();    // builds onto a fresh panel
        activeApplication.add(activeMainPanel);

        activeApplication.revalidate();
        activeApplication.repaint();
    }
}
