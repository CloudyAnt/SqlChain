package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.Column;
import cn.itscloudy.sqlchain.converter.DefCsvConverter;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.converter.ConvertWith;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PlainDataFieldTest {

    private MainEntity mainEntity;
    private DataField nullableField;
    private DataField notnullField;

    @BeforeEach
    void beforeEach() throws NoSuchFieldException {
        this.mainEntity = new MainEntity();
        this.nullableField = DataField.of(MainEntity.class.getDeclaredField("nullableField"));
        this.notnullField = DataField.of(MainEntity.class.getDeclaredField("notnullField"));
    }

    @Test
    void shouldGetAppellation() {
        assertEquals("cn.itscloudy.sqlchain.PlainDataFieldTest$MainEntity.nullableField",
                nullableField.getAppellation());
        assertEquals("java.lang.String", nullableField.getTypeAppellation());

        assertEquals("cn.itscloudy.sqlchain.PlainDataFieldTest$MainEntity.notnullField",
                notnullField.getAppellation());
        assertEquals("java.lang.Integer", notnullField.getTypeAppellation());
    }

    @Test
    void shouldGetNullableFieldValue() {
        mainEntity.setNullableField("Something");
        assertEquals("Something", nullableField.get(mainEntity));
        mainEntity.setNullableField(null);
        assertNull(nullableField.get(mainEntity));

        mainEntity.setNotnullField(1);
        assertEquals(1, notnullField.get(mainEntity));
        mainEntity.setNotnullField(null);
        SqlChainRuntimeException exception = assertThrows(SqlChainRuntimeException.class,
                () -> assertNull(notnullField.get(mainEntity)));
        assertEquals(
                "cn.itscloudy.sqlchain.PlainDataFieldTest$MainEntity.notnullField（或其 id）不可为空！",
                exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "null, null",
            "arthur, 1",
            "aki, 2",
            "erick, 3"
    })
    void shouldGetSimpleValue(@ConvertWith(DefCsvConverter.class) String s,
                              @ConvertWith(DefCsvConverter.class) Integer i) {
        mainEntity.setNullableField(s);
        mainEntity.setNotnullField(i);
        assertEquals(s, nullableField.get(mainEntity));
        assertEquals(i, notnullField.get(mainEntity, false));
    }

    @ParameterizedTest
    @CsvSource({
            "null, null",
            "arthur, 1",
            "aki, 2",
            "erick, 3"
    })
    void shouldSetSimpleValue(@ConvertWith(DefCsvConverter.class) String v,
                              @ConvertWith(DefCsvConverter.class) Integer i) {
        mainEntity.setNullableField("SomethingElse");
        mainEntity.setNotnullField(-1);

        nullableField.set(mainEntity, v);
        notnullField.set(mainEntity, i, false);

        assertEquals(v, mainEntity.getNullableField());
        assertEquals(i, mainEntity.getNotnullField());
    }

    @Test
    void shouldGetAnnotation() {
        assertFalse(nullableField.isAnnotationPresent(Column.class));
        assertNull(nullableField.getAnnotation(Column.class));
        assertTrue(notnullField.isAnnotationPresent(Column.class));
        assertNotNull(notnullField.getAnnotation(Column.class));
    }

    @Test
    void shouldGetField() throws NoSuchFieldException {
        assertEquals(MainEntity.class.getDeclaredField("nullableField"), nullableField.getField());
        assertEquals(MainEntity.class.getDeclaredField("notnullField"), notnullField.getField());
    }

    @Test
    void shouldGetColumnName() {
        assertEquals("nullable_field", nullableField.getColumnName());
        assertEquals("not_null_field", notnullField.getColumnName());
    }

    @Test
    void shouldGetSelection() {
        assertEquals("nullable_field", nullableField.getSelection());
        assertEquals("CAST(not_null_field AS SIGNED) AS not_null_field", notnullField.getSelection());
    }

    @Getter
    @Setter
    private static class MainEntity {

        private String nullableField;

        @Column(nullable = false, value = "not_null_field", castTo = DataType.SIGNED)
        private Integer notnullField;
    }
}
