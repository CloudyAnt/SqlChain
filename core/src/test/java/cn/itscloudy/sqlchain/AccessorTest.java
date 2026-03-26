package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.Access;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AccessorTest {

    @Test
    void shouldGet() throws NoSuchFieldException {
        TestingClass testingInstance = new TestingClass();
        int noAnnotationFieldValue = 0;
        int fieldModelFieldValue = 1;
        int propertyModeFieldValue = 2;
        testingInstance.fieldModelField = fieldModelFieldValue;
        testingInstance.noAnnotationField = noAnnotationFieldValue;
        testingInstance.propertyModeField = propertyModeFieldValue;
        TestingClass spyTestingInstance = Mockito.spy(testingInstance);

        Field fieldModelField = TestingClass.class.getDeclaredField("fieldModelField");
        Field noAnnotationField = TestingClass.class.getDeclaredField("noAnnotationField");
        Field propertyModeField = TestingClass.class.getDeclaredField("propertyModeField");
        Accessor fieldModelFieldAccessor = new Accessor(fieldModelField);
        Accessor noAnnotationFieldAccessor = new Accessor(noAnnotationField);
        Accessor propertyFieldAccessor = new Accessor(propertyModeField);
        Object gotFieldModelFieldValue = fieldModelFieldAccessor.get(spyTestingInstance);
        Object gotNoAnnotationFieldValue = noAnnotationFieldAccessor.get(spyTestingInstance);
        Object gotPropertyFieldValue = propertyFieldAccessor.get(spyTestingInstance);

        assertEquals(fieldModelFieldValue, gotFieldModelFieldValue);
        assertEquals(noAnnotationFieldValue, gotNoAnnotationFieldValue);
        assertEquals(propertyModeFieldValue, gotPropertyFieldValue);
        verify(spyTestingInstance, never()).getFieldModelField();
        verify(spyTestingInstance, times(1)).getNoAnnotationField();
        verify(spyTestingInstance, times(1)).getPropertyModeField();
    }

    @Test
    void shouldSet() throws NoSuchFieldException {
        TestingClass testingInstance = new TestingClass();
        int noAnnotationFieldValue = 0;
        int fieldModelFieldValue = 1;
        int propertyModeFieldValue = 2;
        TestingClass spyTestingInstance = Mockito.spy(testingInstance);

        Field fieldModelField = TestingClass.class.getDeclaredField("fieldModelField");
        Field noAnnotationField = TestingClass.class.getDeclaredField("noAnnotationField");
        Field propertyModeField = TestingClass.class.getDeclaredField("propertyModeField");
        Accessor fieldModelFieldAccessor = new Accessor(fieldModelField);
        Accessor noAnnotationFieldAccessor = new Accessor(noAnnotationField);
        Accessor propertyFieldAccessor = new Accessor(propertyModeField);
        fieldModelFieldAccessor.set(spyTestingInstance, fieldModelFieldValue);
        noAnnotationFieldAccessor.set(spyTestingInstance, noAnnotationFieldValue);
        propertyFieldAccessor.set(spyTestingInstance, propertyModeFieldValue);

        assertEquals(fieldModelFieldValue, spyTestingInstance.fieldModelField);
        assertEquals(noAnnotationFieldValue, spyTestingInstance.noAnnotationField);
        assertEquals(propertyModeFieldValue, spyTestingInstance.propertyModeField);
        verify(spyTestingInstance, never()).setFieldModelField(anyInt());
        verify(spyTestingInstance, times(1)).setNoAnnotationField(noAnnotationFieldValue);
        verify(spyTestingInstance, times(1)).setPropertyModeField(propertyModeFieldValue);
    }

    @Getter
    @Setter
    public static class TestingClass {

        @Access(AccessType.FIELD)
        private Integer fieldModelField;

        private Integer noAnnotationField;

        @Access(AccessType.PROPERTY)
        private Integer propertyModeField;

    }

}
