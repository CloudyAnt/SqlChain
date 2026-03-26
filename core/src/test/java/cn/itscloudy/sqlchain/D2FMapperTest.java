package cn.itscloudy.sqlchain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class D2FMapperTest {

    @ParameterizedTest
    @MethodSource
    void shouldMap(Object source, Class<?> expectedType, Object expectation) {
        Object mappedObject = D2FMapper.data2Type(source, expectedType);
        assertEquals(expectation, mappedObject);
    }

    private static Stream<Arguments> shouldMap() {
        return Stream.of(
                Arguments.of(1, boolean.class, true),
                Arguments.of(0, boolean.class, false),
                Arguments.of(1, Boolean.class, true),
                Arguments.of(0, Boolean.class, false),
                Arguments.of(true, int.class, 1),
                Arguments.of(false, int.class, 0),
                Arguments.of(true, Integer.class, 1),
                Arguments.of(false, Integer.class, 0)
        );
    }

}
