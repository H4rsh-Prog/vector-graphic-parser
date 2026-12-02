package com.vgp.utils;

import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ArrayUtils {
    public static <T> void printArray(T[][] array) {
        for(T[] row : array) {
            System.out.println();
            printArray(row);
        }
    }
    public static <T> void printArray(T[] array) {
        System.out.println(Arrays.deepToString(array));
    }
    public static <T> String getArray(T[][] array) {
        String result = "";
        for(T[] row : array) {
            result += getArray(row);
        }
        return  result;
    }
    public static <T> String getArray(T[] array) {
        return Arrays.deepToString(array);
    }
    // public static <T> T[] normalize2DArray(T[][] array) {        // NOT REALLY NEEDED TO BE GENERIC
    //     int h = array.length;
    //     int w = array[0].length;
    //     Class<?> clazz = array.getClass().getComponentType().getComponentType();
    //     T[] normalizedArray = (T[]) Array.newInstance(clazz, w*h);
    //     int indx = 0;
    //     for(T[] row : array) {
    //         for(T n : row) {
    //             normalizedArray[indx++] = n;
    //         }
    //     }
    //     return normalizedArray;
    // }
    public static float[] normalize(float[][] mat) {
        float[] normalizedArray = new float[mat.length*mat[0].length];
        int index = -1;
        for(float[] row : mat) {
            for(float n : row) {
                normalizedArray[++index] = n;
            }
        }
        return normalizedArray;
    }
    public static float[][] denormalize(float[] arr, int w, int h) {
        float[][] matrix = new float[h][w];
        int index = -1;
        for(int i=0; i<h; i++) {
            for(int j=0; j<w; j++) {
                matrix[i][j] = arr[++index];
            }
        }
        return matrix;
    }
    public static String serializePolylineToSVG(List<List<java.awt.geom.Point2D.Double>> polyline, int width, int height) {
    	StringBuilder SVGTag = new StringBuilder(String.format(Locale.ROOT,"<?xml version=\"1.0\" encoding=\"UTF-8\"?>%n"
    												+ "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" viewBox=\"0 0 %d %d\">%n"
    												+ "<rect width=\"%d\" height=\"%d\" fill=\"white\" />%n", width, height, width, height, width, height));
    	for(List<Point2D.Double> loop : polyline) {
    		if(loop.isEmpty()) continue;
    		StringBuilder d = new StringBuilder();
    		Point2D.Double first = loop.get(0);
    		d.append(String.format(Locale.ROOT, "M %.2f %.2f", first.x, first.y));
    		int loopSize = loop.size();
    		for(int i=1;i<loopSize;i++) {
    			Point2D.Double p = loop.get(i);
    			d.append(String.format(Locale.ROOT, " L %.2f %.2f", p.x, p.y));
    		}
    		d.append("Z");
    		SVGTag.append(String.format(Locale.ROOT, " <path d=\"%s\" fill=\"none\" stroke=\"black\" stroke-width=\"0.5\"/> %n", d));
    	}
    	SVGTag.append("</svg>");
    	return SVGTag.toString();
    }
    public static String serializeCubicsToSVG(List<List<com.vgp.dto.Cubic>> cubics, int width, int height) {
        StringBuilder SVGTag = new StringBuilder(String.format(Locale.ROOT, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>%n"
                + "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" viewBox=\"0 0 %d %d\">%n"
                + "<rect width=\"%d\" height=\"%d\" fill=\"white\" />%n", width, height, width, height, width, height));

        for (List<com.vgp.dto.Cubic> contour : cubics) {
            if (contour == null || contour.isEmpty()) continue;

            StringBuilder d = new StringBuilder();
            
            com.vgp.dto.Cubic first = contour.get(0);
            d.append(String.format(Locale.ROOT, "M %.2f %.2f", first.p1().x, first.p1().y));

            for (com.vgp.dto.Cubic cubic : contour) {
                d.append(String.format(Locale.ROOT, " C %.2f %.2f, %.2f %.2f, %.2f %.2f",
                        cubic.p2().x, cubic.p2().y,
                        cubic.p3().x, cubic.p3().y,
                        cubic.p4().x, cubic.p4().y));
            }

            d.append(" Z");

            SVGTag.append(String.format(Locale.ROOT, " <path d=\"%s\" fill=\"gray\" stroke=\"black\" stroke-width=\"1.5\"/> %n", d));
        }
        SVGTag.append("</svg>");
        return SVGTag.toString();
    }

    public static String serializeCubicsWithControlPointsToSVG(List<List<com.vgp.dto.Cubic>> cubics, int width, int height) {
        StringBuilder SVGTag = new StringBuilder(String.format(Locale.ROOT, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>%n"
                + "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" viewBox=\"0 0 %d %d\">%n"
                + "<rect width=\"%d\" height=\"%d\" fill=\"white\" />%n", width, height, width, height, width, height));

        for (List<com.vgp.dto.Cubic> contour : cubics) {
            if (contour == null || contour.isEmpty()) continue;

            StringBuilder curve = new StringBuilder();
            com.vgp.dto.Cubic first = contour.get(0);
            curve.append(String.format(Locale.ROOT, "M %.2f %.2f", first.p1().x, first.p1().y));
            for (com.vgp.dto.Cubic cubic : contour) {
                curve.append(String.format(Locale.ROOT, " C %.2f %.2f, %.2f %.2f, %.2f %.2f",
                        cubic.p2().x, cubic.p2().y, cubic.p3().x, cubic.p3().y,
                        cubic.p4().x, cubic.p4().y));
            }
            SVGTag.append(String.format(Locale.ROOT,
                    " <path d=\"%s\" fill=\"none\" stroke=\"#555\" stroke-width=\"1.5\"/>%n", curve));

            for (com.vgp.dto.Cubic cubic : contour) {
                // Thin lines connect each endpoint (anchor) to its corresponding control point.
                SVGTag.append(String.format(Locale.ROOT,
                        " <line x1=\"%.2f\" y1=\"%.2f\" x2=\"%.2f\" y2=\"%.2f\" stroke=\"#999\" stroke-width=\"1\"/>%n"
                        + " <line x1=\"%.2f\" y1=\"%.2f\" x2=\"%.2f\" y2=\"%.2f\" stroke=\"#999\" stroke-width=\"1\"/>%n",
                        cubic.p1().x, cubic.p1().y, cubic.p2().x, cubic.p2().y,
                        cubic.p4().x, cubic.p4().y, cubic.p3().x, cubic.p3().y));
                SVGTag.append(String.format(Locale.ROOT,
                        " <circle cx=\"%.2f\" cy=\"%.2f\" r=\"3\" fill=\"#2878b5\"><title>Anchor</title></circle>%n"
                        + " <circle cx=\"%.2f\" cy=\"%.2f\" r=\"2.5\" fill=\"#e4572e\"><title>Control point</title></circle>%n"
                        + " <circle cx=\"%.2f\" cy=\"%.2f\" r=\"2.5\" fill=\"#e4572e\"><title>Control point</title></circle>%n"
                        + " <circle cx=\"%.2f\" cy=\"%.2f\" r=\"3\" fill=\"#2878b5\"><title>Anchor</title></circle>%n",
                        cubic.p1().x, cubic.p1().y, cubic.p2().x, cubic.p2().y,
                        cubic.p3().x, cubic.p3().y, cubic.p4().x, cubic.p4().y));
            }
        }
        SVGTag.append("</svg>");
        return SVGTag.toString();
    }
}