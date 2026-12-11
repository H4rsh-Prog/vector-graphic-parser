package com.vgp.UnitTests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.geom.Point2D;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.vgp.utils.ArrayUtils;


public class ContourTracing {
	private static final int TOP = 0;
	private static final int RIGHT = 1;
	private static final int BOTTOM = 2;
	private static final int LEFT = 3;

	@Test
	public void trace() {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(new File("src\\test\\java\\com\\vgp\\UnitTests\\resource\\test-image-path-binary-mask")));
			 FileWriter fw = new FileWriter(new File("target/RDPSimplificationTestOutput.svg"));
			 FileReader fr = new FileReader(new File("src\\test\\java\\com\\vgp\\UnitTests\\resource\\test-image-path-unblurred-contour"))) {
            Object o = ois.readObject();
            boolean[][] mask = (boolean[][]) o;
            List<List<java.awt.geom.Point2D.Double>> contour = com.vgp.service.ContourTracing.trace(mask);
            String SVG = ArrayUtils.serializePolylineToSVG(contour, 300, 300);
            fw.write(SVG);
            String test_file = "";
			while(fr.ready()) {
				test_file += (char) fr.read();
			}
			System.out.println(SVG.equals(test_file));
            assertEquals(test_file, SVG);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Test
	public void traceAllMarchingSquaresCases() {
		Point2D.Double[] cellEdges = {
				new Point2D.Double(0.5, 0),
				new Point2D.Double(1, 0.5),
				new Point2D.Double(0.5, 1),
				new Point2D.Double(0, 0.5)
		};
		int[][][] expectedSegments = {
				{},
				{{LEFT, BOTTOM}},
				{{BOTTOM, RIGHT}},
				{{LEFT, RIGHT}},
				{{RIGHT, TOP}},
				{{TOP, RIGHT}, {BOTTOM, LEFT}},
				{{TOP, BOTTOM}},
				{{TOP, LEFT}},
				{{TOP, LEFT}},
				{{TOP, BOTTOM}},
				{{TOP, LEFT}, {RIGHT, BOTTOM}},
				{{RIGHT, TOP}},
				{{LEFT, RIGHT}},
				{{BOTTOM, RIGHT}},
				{{BOTTOM, LEFT}},
				{}
		};

		for (int cellCase = 0; cellCase < 16; cellCase++) {
			boolean[][] mask = {
					{(cellCase & 8) != 0, (cellCase & 4) != 0},
					{(cellCase & 1) != 0, (cellCase & 2) != 0}
			};
			List<List<Point2D.Double>> contours = com.vgp.service.ContourTracing.trace(mask);

			if (cellCase == 0) {
				assertTrue(contours.isEmpty(), "case 0 should have no contours");
			} else if (cellCase == 15) {
				assertEquals(1, contours.size(), "case 15 should trace one outer contour");
			} else {
				for (int[] segment : expectedSegments[cellCase]) {
					assertTrue(containsSegment(contours, cellEdges[segment[0]], cellEdges[segment[1]]),
							"case " + cellCase + " should emit its expected edge segment");
				}
			}
		}
	}

	private static boolean containsSegment(List<List<Point2D.Double>> contours, Point2D.Double first,
			Point2D.Double second) {
		for (List<Point2D.Double> contour : contours) {
			for (int index = 0; index < contour.size(); index++) {
				Point2D.Double current = contour.get(index);
				Point2D.Double next = contour.get((index + 1) % contour.size());
				if ((current.equals(first) && next.equals(second))
						|| (current.equals(second) && next.equals(first))) {
					return true;
				}
			}
		}
		return false;
	}
}
