package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.*;
import cn.itscloudy.sqlchain.domain.StringObjectPair;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class UtilTest {

    @Test
    void shouldGetAllAccessibleFields() {
        Field[] fields = Util.allAccessibleFields(HasManyFieldsEntity.class, f -> true);
        assertEquals(8, fields.length);
        assertEquals("id", fields[0].getName());
        assertEquals("fieldToIgnoreWhenInsert", fields[1].getName());
        assertEquals("fieldToIgnoreWhenUpdate", fields[2].getName());
        assertEquals("fieldToIgnoreWhenSelect", fields[3].getName());
        assertEquals("transientField", fields[4].getName());
        assertEquals("staticField", fields[5].getName());
        assertEquals("parentField", fields[6].getName());
        assertEquals("noGetterSetterField", fields[7].getName());
    }

    @Test
    void shouldGetAllInsertableFields() {
        DataField[] fields = Util.allInsertableFields(HasManyFieldsEntity.class);
        assertEquals(4, fields.length);
        assertEquals("id", fields[0].getField().getName());
        assertEquals("fieldToIgnoreWhenUpdate", fields[1].getField().getName());
        assertEquals("fieldToIgnoreWhenSelect", fields[2].getField().getName());
        assertEquals("parentField", fields[3].getField().getName());
    }

    @Test
    void shouldGetAllUpdatableFields() {
        DataField[] fields = Util.allUpdatableFields(HasManyFieldsEntity.class);
        assertEquals(4, fields.length);
        assertEquals("id", fields[0].getField().getName());
        assertEquals("fieldToIgnoreWhenInsert", fields[1].getField().getName());
        assertEquals("fieldToIgnoreWhenSelect", fields[2].getField().getName());
        assertEquals("parentField", fields[3].getField().getName());
    }

    @Test
    void shouldGetAllSelectableFields() {
        DataField[] fields = Util.allSelectableFields(HasManyFieldsEntity.class);
        assertEquals(4, fields.length);
        assertEquals("id", fields[0].getField().getName());
        assertEquals("fieldToIgnoreWhenInsert", fields[1].getField().getName());
        assertEquals("fieldToIgnoreWhenUpdate", fields[2].getField().getName());
        assertEquals("parentField", fields[3].getField().getName());
    }

    @Test
    void shouldGetPairs() {
        // GIVEN
        Field[] fields = TwoFieldsEntity.class.getDeclaredFields();
        DataField[] dataFields = CollectionUtil.list(fields, DataField::of).toArray(new DataField[]{});
        TwoFieldsEntity e = new TwoFieldsEntity(null, false);

        // WHEN
        List<StringObjectPair> pairsExcludeNull = Util.pairsOf(e, dataFields, true);
        List<StringObjectPair> pairsIncludeNull = Util.pairsOf(e, dataFields, false);

        // THEN
        assertEquals(1, pairsExcludeNull.size());
        assertEquals("f2", pairsExcludeNull.get(0).getKey());
        assertEquals(false, pairsExcludeNull.get(0).getValue());
        assertEquals(2, pairsIncludeNull.size());
        assertEquals("f1", pairsIncludeNull.get(0).getKey());
        assertNull(pairsIncludeNull.get(0).getValue());
        assertEquals("f2", pairsIncludeNull.get(1).getKey());
        assertEquals(false, pairsIncludeNull.get(1).getValue());
    }

    @Test
    void shouldGetTableNameOfClass() {
        String tableName0 = Util.tableNameOfClazz(NoAggregateAnnotationEntity.class);
        String tableName1 = Util.tableNameOfClazz(HasAggregateAnnotationEntity.class);
        assertEquals("no_aggregate_annotation_entity", tableName0);
        assertEquals("test_db.test_table", tableName1);
    }


    @Test
    void shouldJoin() {
        TwoFieldsEntity e0 = new TwoFieldsEntity("JACK", true);
        TwoFieldsEntity e1 = new TwoFieldsEntity("ROSE", false);
        List<TwoFieldsEntity> list = Arrays.asList(e0, e1);
        TwoFieldsEntity[] array = list.toArray(new TwoFieldsEntity[]{});

        shouldJoin((sb) -> Util.join(list, TwoFieldsEntity::getF1, sb, "<", "_"),
                "<JACK_ROSE");
        shouldJoin((sb) -> Util.join(array, TwoFieldsEntity::getF1, sb, "[", ",", "]"),
                "[JACK,ROSE]");
        shouldJoin((sb) -> Util.join(list, TwoFieldsEntity::getF1, sb, "<", "_", ">"),
                "<JACK_ROSE>");
        shouldJoin((sb) -> Util.join(list, sb, "<", "_"),
                "<{JACK-true}_{ROSE-false}");
        shouldJoin((sb) -> Util.join(list, sb, "<", "_", ">"),
                "<{JACK-true}_{ROSE-false}>");
    }

    void shouldJoin(Function<StringBuilder, Boolean> joiner, String expected) {
        StringBuilder sb = new StringBuilder();
        Boolean joined = joiner.apply(sb);
        assertTrue(joined);
        assertEquals(expected, sb.toString());
    }

    @Test
    void shouldGetIfFieldIsStatic() throws NoSuchFieldException {
        Field field = HasManyFieldsEntity.class.getDeclaredField("staticField");

        boolean notStaticField = Util.isNotStaticField(field);
        assertFalse(notStaticField);
    }

    @Test
    void shouldGetActualArgumentsOfGenericInterface() {
        Class<?>[] args0 = Util
                .actualTypeArgumentsOfGenericInterface(StringIntGenericClass.class, GenericInterface.class);
        Class<?>[] args1 = Util
                .actualTypeArgumentsOfGenericInterface(FloatBoolGenericClass.class, GenericInterface.class);

        assertEquals(String.class, args0[0]);
        assertEquals(Integer.class, args0[1]);
        assertEquals(Float.class, args1[0]);
        assertEquals(Boolean.class, args1[1]);
    }

    @Test
    void shouldGetGetterAndSetter() throws NoSuchFieldException, InvocationTargetException, IllegalAccessException {
        HasManyFieldsEntity e = new HasManyFieldsEntity();
        e.setParentField(true);
        e.setId(1L);

        Optional<Method> idGetter = Util.findGetter(HasManyFieldsEntity.class.getDeclaredField("id"));
        Optional<Method> idSetter = Util.findSetter(HasManyFieldsEntity.class.getDeclaredField("id"));
        Optional<Method> parentFieldGetter = Util
                .findGetter(ParentOfHasManyFieldsEntity.class.getDeclaredField("parentField"));
        Optional<Method> parentFieldSetter = Util
                .findSetter(ParentOfHasManyFieldsEntity.class.getDeclaredField("parentField"));
        Optional<Method> noGetterSetterFieldGetter = Util
                .findGetter(ParentOfHasManyFieldsEntity.class.getDeclaredField("noGetterSetterField"));
        Optional<Method> noGetterSetterFieldSetter = Util
                .findSetter(ParentOfHasManyFieldsEntity.class.getDeclaredField("noGetterSetterField"));

        assertTrue(idGetter.isPresent());
        assertTrue(idSetter.isPresent());
        assertTrue(parentFieldGetter.isPresent());
        assertTrue(parentFieldSetter.isPresent());
        assertFalse(noGetterSetterFieldGetter.isPresent());
        assertFalse(noGetterSetterFieldSetter.isPresent());
        assertEquals("getId", idGetter.get().getName());
        assertEquals("setId", idSetter.get().getName());
        assertEquals("isParentField", parentFieldGetter.get().getName());
        assertEquals("setParentField", parentFieldSetter.get().getName());
        assertDoesNotThrow(() -> idSetter.get().invoke(e, 2L));
        assertDoesNotThrow(() -> parentFieldSetter.get().invoke(e, false));
        assertEquals(2L, idGetter.get().invoke(e));
        assertEquals(false, parentFieldGetter.get().invoke(e));
    }

    @Test
    void shouldFindFields() {
        List<Field> fields = Util.findFields(HasManyFieldsEntity.class, f -> f.getName().startsWith("fieldTo"));
        assertEquals(3, fields.size());
        assertEquals("fieldToIgnoreWhenInsert", fields.get(0).getName());
        assertEquals("fieldToIgnoreWhenUpdate", fields.get(1).getName());
        assertEquals("fieldToIgnoreWhenSelect", fields.get(2).getName());
    }

    @Test
    void shouldFindField() {
        Optional<Field> opTransientField = Util.findField(HasManyFieldsEntity.class, "transientField");
        Optional<Field> opNonExistsField = Util.findField(HasManyFieldsEntity.class, "nonExistsField");
        assertTrue(opTransientField.isPresent());
        assertFalse(opNonExistsField.isPresent());
    }

    @Test
    void shouldGetAnnotationOnFieldOrType() throws NoSuchFieldException {
        Field idField = HasManyFieldsEntity.class.getDeclaredField("id");
        Field parentField = ParentOfHasManyFieldsEntity.class.getDeclaredField("parentField");
        Id id = Util.getAnnotationOnFieldOrType(idField, Id.class);
        DataObjectSuper dataObjectSuper = Util.getAnnotationOnFieldOrType(parentField, DataObjectSuper.class);
        IgnoreWhenInsert ignoreWhenInsert = Util.getAnnotationOnFieldOrType(idField, IgnoreWhenInsert.class);

        assertNotNull(id);
        assertNotNull(dataObjectSuper);
        assertNull(ignoreWhenInsert);
    }

    @ParameterizedTest
    @CsvSource({
            "nickname, nickname",
            "creationTime, creation_time",
            "targetUserId, target_user_id"
    })
    void shouldChangeLowerCamelToLowerUnderscore(String lowerCame, String lowerUnderscore) {
        assertEquals(lowerUnderscore, Util.lowerCamelToLowerUnderscore(lowerCame));
    }

    // --- classes ---

    @Getter
    @Setter
    private static class HasManyFieldsEntity extends ParentOfHasManyFieldsEntity {

        @Id
        private Long id;

        @IgnoreWhenInsert
        private String fieldToIgnoreWhenInsert;

        @IgnoreWhenUpdate
        private String fieldToIgnoreWhenUpdate;

        @IgnoreWhenSelect
        private String fieldToIgnoreWhenSelect;

        @Transient
        private String transientField;

        private static String staticField;
    }

    @DataObjectSuper
    private static class ParentOfHasManyFieldsEntity {

        @Getter
        @Setter
        private boolean parentField;

        @Transient
        private String noGetterSetterField;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    private static class TwoFieldsEntity {

        private String f1;

        private boolean f2;

        @Override
        public String toString() {
            return "{" + f1 + "-" + f2 + "}";
        }
    }

    private static class NoAggregateAnnotationEntity {
    }

    @Aggregate(table = "test_db.test_table")
    private static class HasAggregateAnnotationEntity {
    }

    private interface GenericInterface<A, B> {
    }

    private static class StringIntGenericClass implements GenericInterface<String, Integer> {
    }

    private static class FloatBoolGenericClass implements GenericInterface<Float, Boolean> {
    }

}
