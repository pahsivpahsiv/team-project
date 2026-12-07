package app;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.LoaderContext;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;
import ui.SVGShader;

import java.net.URL;
import java.util.Objects;

public class ImageService {
    private static final String DEFAULT_IMAGE_SUBDIRECTORY = "default";

    // TODO: placeholder method, we will want to change how this works soon

    /**
     * Returns paths to images in the persistent data directories given a collection and index
     * @param collection The collection folder to check. "default" returns built-in images,
     *                   this is used by the default override of this method as well
     * @param index The index within the collection of set images
     * @param fillColor The color with which to shade this image's fill section
     * @param strokeColor The color with which to shade this image's ßtroke section
     * @return
     */
    public static SVGDocument getCardImage(String collection, int index, int index2, Color fillColor, Color strokeColor) {
        URL url = null;
        if(collection.equals(DEFAULT_IMAGE_SUBDIRECTORY)) {
            ClassLoader classloader = Thread.currentThread().getContextClassLoader();
            try {
                url = classloader.getResource("images/" + index + "_" + index2 + ".svg");
                System.out.println(url);
            } catch (NullPointerException e) {
                System.out.println("Set component index was out of range or in-built images directory does not exist");
                throw new RuntimeException(e);
            } catch (Exception e) {
                System.out.println("Unknown exception caught");
                throw new RuntimeException(e);
            }
        }
        else {
            try {
                url = FileHelper.getUploadDir().toUri().toURL();
            } catch (NullPointerException e) {
                System.out.println("Set component index was out of range or custom images directory does not exist");
                throw new RuntimeException(e);
            } catch (Exception e) {
                System.out.println("Unknown exception caught");
                throw new RuntimeException(e);
            }
        }
        if(url == null) {
            System.out.println("WARNING: you attempted to access " + collection + " but images were either not found " +
                    "by the provided name " + index + "_" + index2 + ".svg or the directory does not exist.");
            return null;
        }
        try {
            SVGShader.DynamicPaint baseFill = new SVGShader.DynamicPaint(new Color(255, 255, 255));
            SVGShader.DynamicPaint borderShade = new SVGShader.DynamicPaint(new Color(255, 255, 255));
            SVGShader.ColorOverrideProcessor processor = new SVGShader.ColorOverrideProcessor(baseFill, borderShade);

            baseFill.setPaint(fillColor);
            borderShade.setPaint(strokeColor);

            SVGLoader loader = new SVGLoader();

            return loader.load(
                    Objects.requireNonNull(url, "SVG file not found"),
                    LoaderContext.builder().preProcessor(processor).build());
//            return loader.load(
//                    Objects.requireNonNull(url, "SVG file not found"),
//                    LoaderContext.builder().build());

        } catch (Exception e) { // TODO: catch more potential exceptions
            System.out.println("Could not read image from " + collection + " index " + index);
            throw new RuntimeException(e);
        }

        // TODO: allow non-SVG images to work too
    }

    // Overrides

    public static SVGDocument getCardImage(int index, int index2) {
        return getCardImage(DEFAULT_IMAGE_SUBDIRECTORY, index, index2, Color.white, Color.black);
    }
    public static SVGDocument getCardImage(int index, int index2, Color fillColor, Color strokeColor) {
        return getCardImage(DEFAULT_IMAGE_SUBDIRECTORY, index, index2, fillColor, strokeColor);
    }
}
