package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.Column;
import cn.itscloudy.sqlchain.annotation.Enumerated;
import cn.itscloudy.sqlchain.domain.CustomValueEnum;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class EnumDataFieldTest {

    private Brand brand;
    private DataField countryField;
    private DataField productTypeField;
    private DataField levelField;

    @BeforeEach
    void init() throws NoSuchFieldException {
        brand = new Brand();
        countryField = DataField.of(Brand.class.getDeclaredField("country"));
        productTypeField = DataField.of(Brand.class.getDeclaredField("productType"));
        levelField = DataField.of(Brand.class.getDeclaredField("level"));
    }

    @ParameterizedTest
    @CsvSource({
            "CHN, 0, S4, CHINA, FOOD, S4",
            "USA, 2, R1, USA, PHONE, R1",
            "JPN, 1, A2, JAPAN, BEVERAGE, A2",
            "UNKNOWN, 1, A2, UNKNOWN, BEVERAGE, A2",
    })
    void shouldGetEnum(String expectedCountry, int expectedType, String expectedLevel,
                       Country country, ProductType type, Level level) {
        brand.setCountry(country);
        brand.setProductType(type);
        brand.setLevel(level);

        assertEquals(expectedCountry, countryField.get(brand));
        assertEquals(expectedType, productTypeField.get(brand));
        assertEquals(expectedLevel, levelField.get(brand));
    }

    @ParameterizedTest
    @CsvSource({
            "CHN, 0, S4, CHINA, FOOD, S4",
            "USA, 2, R1, USA, PHONE, R1",
            "JPN, 1, A2, JAPAN, BEVERAGE, A2",
            "MNE, 1, A2, UNKNOWN, BEVERAGE, A2"
    })
    void shouldSetEnum(String country, int type, String level,
                       Country expectedCountry, ProductType expectedType, Level expectedLevel) {
        brand.setCountry(Country.UNKNOWN);
        brand.setProductType(ProductType.FOOD);
        brand.setLevel(Level.S4);

        countryField.set(brand, country);
        productTypeField.set(brand, type);
        levelField.set(brand, level);

        assertEquals(expectedCountry, brand.getCountry());
        assertEquals(expectedType, brand.getProductType());
        assertEquals(expectedLevel, brand.getLevel());

    }

    @Test
    void shouldBeCompetitiveWithColumnAnnotation() {
        assertEquals("CAST(type AS SIGNED) AS type", productTypeField.getSelection());
        assertEquals("type", productTypeField.getColumnName());
        SqlChainRuntimeException ex = assertThrows(SqlChainRuntimeException.class, () -> productTypeField.get(brand));
        assertEquals("cn.itscloudy.sqlchain.EnumDataFieldTest$Brand.productType（或其 id）不可为空！",
                ex.getMessage());
        SqlChainRuntimeException ex1 = assertThrows(SqlChainRuntimeException.class,
                () -> productTypeField.set(brand, null));
        assertEquals("cn.itscloudy.sqlchain.EnumDataFieldTest$Brand.productType（或其 id）不可设置为空！",
                ex1.getMessage());
    }


    @Getter
    @Setter
    private static class Brand {

        @Column(value = "type", nullable = false, castTo = DataType.SIGNED)
        private ProductType productType;

        @Enumerated(value = EnumType.CUSTOM, defaultOnNoneMatch = "UNKNOWN")
        private Country country;

        @Enumerated(value = EnumType.STRING)
        private Level level;
    }

    private enum Country implements CustomValueEnum {
        CHINA("CHN"),
        USA("USA"),
        JAPAN("JPN"),
        UNKNOWN("UNKNOWN");

        private final String abbr;

        Country(String abbr) {
            this.abbr = abbr;
        }

        @Override
        public Object customValue() {
            return abbr;
        }
    }

    private enum ProductType {
        FOOD,
        BEVERAGE,
        PHONE
    }

    private enum Level {
        A1,
        A2,
        R1,
        S4
    }
}
