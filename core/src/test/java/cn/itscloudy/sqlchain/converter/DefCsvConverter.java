package cn.itscloudy.sqlchain.converter;

import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.params.converter.ArgumentConversionException;
import org.junit.jupiter.params.converter.ArgumentConverter;

public class DefCsvConverter implements ArgumentConverter {

    @Override
    public Object convert(Object o, ParameterContext parameterContext) throws ArgumentConversionException {
        if ("null" .equals(o)) {
            return null;
        }
        if (Integer.class.equals(parameterContext.getParameter().getType())) {
            return Integer.parseInt(o.toString());
        }
        return o;
    }
}