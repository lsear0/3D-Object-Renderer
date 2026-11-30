package src.test;

import static org.junit.Assert.fail;

import src.Matrix;

public class TestingTools {
    public static void compare(Matrix actual, Matrix expected, String message) {
        if (actual.length() != expected.length()) {
            fail("Length doesn't match");
        }

        if (actual.width() != expected.width()) {
            fail("Width doesn't match");
        }

        for (int i = 0; i < actual.length(); i++) {
            for (int j = 0; j < actual.width(); j++) {
                if (actual.get(j, i) != expected.get(j, i)) {
                    fail(message);
                }
            }
        }
    }
}
