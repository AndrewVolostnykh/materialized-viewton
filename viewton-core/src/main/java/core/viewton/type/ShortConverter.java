package core.viewton.type;

import core.viewton.dto.ComparableValue;
import core.viewton.dto.RawValue;

public class ShortConverter implements RawToJavaTypeConverter {
    @Override
    public boolean requiredType(Class<?> javaType) {
        return Short.class == javaType || short.class == javaType;
    }

    @Override
    public ComparableValue convert(RawValue rawValue) {
        return new ComparableValue(Short.valueOf(rawValue.getValue()), rawValue.isIgnoreCase());
    }
}
