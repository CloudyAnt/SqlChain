package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.Column;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataObjectFactoryTest {

    @Test
    void shouldBuildWithDefaultMode() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("age", 1);
        map.put("name", "JACK");
        map.put("nick", "J");

        Optional<Person> builtPerson = DataObjectFactory.build(map, Person.class);

        assertTrue(builtPerson.isPresent());
        Person person = builtPerson.get();
        assertEquals(1, person.getAge());
        assertEquals("JACK", person.getName());
    }

    @Test
    void shouldBuildUsingStrictMode() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("age", 1);
        map.put("name", "JACK");
        map.put("nick", "J");

        Optional<Person> builtPerson = DataObjectFactory.build(map, Person.class, ObjectBuildingMode.STRICT);

        assertTrue(builtPerson.isPresent());
        Person person = builtPerson.get();
        assertEquals(1, person.getAge());
        assertEquals("JACK", person.getName());
    }

//    @Test
//    void shouldThrowWhenMissingValueUnderStrictMode() {
//        HashMap<String, Object> map = new HashMap<>();
//        map.put("age", 1);
//
//        DataUtilRuntimeException ex = assertThrows(DataUtilRuntimeException.class,
//                () -> DataObjectFactory.build(map, Person.class, ObjectBuildingMode.STRICT));
//
//        assertEquals("无法给 cn.itscloudy.sqlchain.DataObjectFactoryTest$Person.name 赋值，" +
//                "结果集中缺少对应的 key 'name'。（严格模式）", ex.getMessage());
//
//    }

    @Test
    void shouldBuildWithPopulationMode() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("age", 1);
        map.put("name", "JACK");
        map.put("nick", "J");

        Optional<Person> builtPerson = DataObjectFactory.build(map, Person.class, ObjectBuildingMode.POPULATION);

        assertTrue(builtPerson.isPresent());
        Person person = builtPerson.get();
        assertEquals(1, person.getAge());
        assertEquals("JACK", person.getName());

    }

    @Test
    void shouldNotThrowWhenMissingValueUnderPopulationMode() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("age", 1);

        Optional<Person> opPerson = assertDoesNotThrow(() ->
                DataObjectFactory.build(map, Person.class, ObjectBuildingMode.POPULATION));

        assertTrue(opPerson.isPresent());
        Person person = opPerson.get();
        assertEquals(1, person.getAge());
    }

    @Test
    void shouldPopulateObject() {
        Person person = new Person();

        HashMap<String, Object> map = new HashMap<>();
        map.put("age", 1);
        map.put("name", "JACK");
        map.put("nick", "J");

        DataObjectFactory.populate(map, person);

        assertEquals(1, person.getAge());
        assertEquals("JACK", person.getName());

    }

    @Getter
    @Setter
    @ToString
    private static class Person {

        private Integer age;

        @Column(nullable = false)
        private String name;

    }
}
