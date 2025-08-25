package core.viewton.type;

import core.viewton.dto.ComparableValue;
import core.viewton.dto.RawValue;

import java.math.BigInteger;

public class BigIntegerConverter implements RawToJavaTypeConverter {
    @Override
    public boolean requiredType(Class<?> javaType) {
        return BigInteger.class == javaType;
    }

    @Override
    public ComparableValue convert(RawValue rawValue) {
        return new ComparableValue(new BigInteger(rawValue.getValue()), rawValue.isIgnoreCase());
    }
}
