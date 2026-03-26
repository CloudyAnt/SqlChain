package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.DataField;
import cn.itscloudy.sqlchain.EntityFactory;
import cn.itscloudy.sqlchain.SelectionEntityCache;
import cn.itscloudy.sqlchain.SqlChainConfig;
import cn.itscloudy.sqlchain.annotation.AggregatedEntity;
import cn.itscloudy.sqlchain.annotation.Column;
import cn.itscloudy.sqlchain.annotation.Id;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AggregatedEntityDataFieldTest {

    private Person person;
    private DataField bagField;
    private DataField housePropertyCertificateField;

    @BeforeAll
    static void init0() {
        mockStatic(SelectionEntityCache.class);
    }

    @BeforeEach
    void init() throws NoSuchFieldException {
        this.person = new Person();
        this.bagField = DataField.of(Person.class.getDeclaredField("bag"));
        this.housePropertyCertificateField =
                DataField.of(Person.class.getDeclaredField("housePropertyCertificate"));
    }

    @ParameterizedTest
    @MethodSource
    void shouldGetNotNullEntityId(Bag bag, Object expectedId, Class<? extends Exception> exClass, String exMsg) {
        person.setBag(bag);

        if (exClass != null) {
            Exception exception = assertThrows(exClass, () -> bagField.get(person));
            assertEquals(exMsg, exception.getMessage());
        } else {
            Object o = assertDoesNotThrow(() -> bagField.get(person));
            assertEquals(expectedId, o);
        }
    }

    private static Stream<Arguments> shouldGetNotNullEntityId() {
        return Stream.of(
                Arguments.of(null, null, SqlChainRuntimeException.class,
                        "cn.itscloudy.sqlchain.AggregatedEntityDataFieldTest$Person.bag（或其 id）不可为空！"),
                Arguments.of(new Bag(null, "Good"), null, SqlChainRuntimeException.class,
                        "cn.itscloudy.sqlchain.AggregatedEntityDataFieldTest$Person.bag（或其 id）不可为空！"),
                Arguments.of(new Bag(1L, "Good"), 1L, null, null)
        );
    }

    @ParameterizedTest
    @MethodSource
    void shouldGetNullableEntityId(HousePropertyCertificate hpc, Object expectedId) {
        person.setHousePropertyCertificate(hpc);

        Object id = assertDoesNotThrow(() -> housePropertyCertificateField.get(person));
        assertEquals(expectedId, id);
    }

    private static Stream<Arguments> shouldGetNullableEntityId() {
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of(new HousePropertyCertificate("abc", 1L), "abc"),
                Arguments.of(new HousePropertyCertificate("def", 1L), "def")
        );
    }

    @Test
    void shouldSetNotNullEntity() {
        Bag goodBag = new Bag(1L, "good");
        EntityFactory mockEntityFactory = mock(EntityFactory.class);
        SqlChainConfig.entityFactory = mockEntityFactory;
        when(mockEntityFactory.build(Bag.class)).thenReturn(goodBag);
        Mockito.<Object>when(SelectionEntityCache.get(bagField.getType(), 1L, false))
                .thenReturn(goodBag);

        bagField.set(person, 1L);
        assertEquals("good", person.getBag().getDesc());
    }

    @Test
    void shouldThrowWhenSetNullToNotNullEntity() {
        SqlChainRuntimeException ex = assertThrows(SqlChainRuntimeException.class, () -> bagField.set(person, null));
        assertEquals("cn.itscloudy.sqlchain.AggregatedEntityDataFieldTest$Person.bag（或其 id）" +
                "不可设置为空！", ex.getMessage());
    }

    @Test
    void shouldSetNullableEntity() {
        HousePropertyCertificate hpc = new HousePropertyCertificate("x", 1L);
        EntityFactory mockEntityFactory = mock(EntityFactory.class);
        SqlChainConfig.entityFactory = mockEntityFactory;
        when(mockEntityFactory.build(HousePropertyCertificate.class)).thenReturn(hpc);
        Mockito.<Object>when(SelectionEntityCache.get(housePropertyCertificateField.getType(), "x", true))
                .thenReturn(hpc);

        housePropertyCertificateField.set(person, "x");
        assertEquals(1L, person.getHousePropertyCertificate().getExpirationTime());
    }

    @Test
    void shouldNotThrowWhenSetNullToNullableEntity() {
        assertDoesNotThrow(() -> housePropertyCertificateField.set(person, null));
    }

    // 设置可空的实体
    // 立刻获取 Entity
    // 非立刻获取 Entity

    @Getter
    @Setter
    private static class Person {

        @Column(nullable = false)
        @AggregatedEntity
        private Bag bag;

        @Column("hpc")
        @AggregatedEntity(id = "no")
        private HousePropertyCertificate housePropertyCertificate;

    }

    @Getter
    @Setter
    private static class Bag {

        private Long id;

        @Id
        private Long sn;

        private String desc;

        public Bag(Long sn, String desc) {
            this.sn = sn;
            this.desc = desc;
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    private static class HousePropertyCertificate {

        private String no;

        private Long expirationTime;
    }
}
