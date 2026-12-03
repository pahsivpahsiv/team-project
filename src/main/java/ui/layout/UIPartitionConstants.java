package ui.layout;

import java.util.Arrays;
import java.util.UUID;

/**
 * A helper class that allows us to avoid magic constants within UI Partitions
 */
public enum UIPartitionConstants {

    // This gets completely unique ID hashes for each of the constants. Yay!
    CENTER  (UUID.randomUUID().hashCode()),
    N       (UUID.randomUUID().hashCode()),
    NE      (UUID.randomUUID().hashCode()),
    E       (UUID.randomUUID().hashCode()),
    SE      (UUID.randomUUID().hashCode()),
    S       (UUID.randomUUID().hashCode()),
    SW      (UUID.randomUUID().hashCode()),
    W       (UUID.randomUUID().hashCode()),
    NW      (UUID.randomUUID().hashCode());

    private final int code;

    UIPartitionConstants(int code) {
        this.code = code;
    }

    /**
     * Gets a cleanly hashed version of a UUID created at program runtime for use in UIPartition
     * @return A cleanly belhbehbehlbhbelhbe
     */
    public int getCode() {
        return code;
    }

    /**
     * A basic 3x3 grid prebuilt for easy use
     * @return A basic 3x3 grid blheehlhblhelbhelb
     */
    public static int[][] get3x3(){
        var toReturn = new int[][]{
            {NW.getCode(), N.getCode(), NE.getCode()},
            {W.getCode(), CENTER.getCode(), E.getCode()},
            {SW.getCode(), S.getCode(), SE.getCode()},
        };
        System.out.println(Arrays.deepToString(toReturn));
        return toReturn;
    }
}
