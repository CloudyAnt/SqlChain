package cn.itscloudy.sqlchain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntityFactoryTest {

    @Mock
    private ApplicationContext context;

    @Mock
    private AutowireCapableBeanFactory autowireCapableBeanFactory;

    @Spy
    @InjectMocks
    private EntityFactory entityFactory;

    @Test
    void shouldAutowire() {
        Object bean = new Object();
        Object autowiredBean = entityFactory.autowire(bean);
        verify(autowireCapableBeanFactory, times(1)).autowireBean(bean);
        assertEquals(bean, autowiredBean);
    }

    @Test
    void shouldBuildNewBean() {
        entityFactory.build(Object.class);
        verify(context, times(1)).getBean(Object.class);
    }

    @Test
    void shouldBuildEntity() throws NoSuchFieldException {
        HashMap<String, Object> map = new HashMap<>();
        map.put("age", 1);
        map.put("name", "JACK");

        doReturn(new Person(), new Person()).when(context).getBean(Person.class);

        DataField ageDataField = DataField.of(Person.class.getDeclaredField("age"));
        DataField nameDataField = DataField.of(Person.class.getDeclaredField("name"));
        DataField[] dataFields = new DataField[]{ageDataField, nameDataField};

        Optional<Person> optionalPerson = entityFactory.build(map, Person.class, dataFields);
        assertTrue(optionalPerson.isPresent());
        verify(context, times(1)).getBean(Person.class);
    }

    @Test
    void shouldBuildEntityList() throws NoSuchFieldException {
        HashMap<String, Object> map1 = new HashMap<>();
        map1.put("age", 1);
        map1.put("name", "JACK");

        HashMap<String, Object> map2 = new HashMap<>();
        map2.put("age", 2);
        map2.put("name", "ROSE");

        ArrayList<Map<String, Object>> maps = new ArrayList<>();
        maps.add(map1);
        maps.add(map2);

        doReturn(new Person(), new Person()).when(context).getBean(Person.class);

        DataField ageDataField = DataField.of(Person.class.getDeclaredField("age"));
        DataField nameDataField = DataField.of(Person.class.getDeclaredField("name"));
        DataField[] dataFields = new DataField[]{ageDataField, nameDataField};

        List<Person> persons = entityFactory.build(maps, Person.class, dataFields);
        assertEquals(1, persons.get(0).getAge());
        assertEquals("JACK", persons.get(0).getName());
        assertEquals(2, persons.get(1).getAge());
        assertEquals("ROSE", persons.get(1).getName());
        verify(entityFactory, times(2)).build(anyMap(), any(), any());
        verify(context, times(2)).getBean(Person.class);
    }


    @Getter
    @Setter
    @ToString
    private static class Person {

        private Integer age;

        private String name;

    }

}
