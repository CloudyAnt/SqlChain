package cn.itscloudy.sqlchain;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestUtil {
    private TestUtil() {
    }

    @SafeVarargs
    public static <T> void assertList(List<T> objects, T... ts) {
        for (int i = 0; i < ts.length; i++) {
            assertEquals(ts[i], objects.get(i));
        }
    }
}
