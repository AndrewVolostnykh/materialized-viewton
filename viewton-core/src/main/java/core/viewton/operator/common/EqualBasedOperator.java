package core.viewton.operator.common;

import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.dto.ComparableValue;
import core.viewton.operator.Operator;

public abstract class EqualBasedOperator extends Operator {
    public EqualBasedOperator(String value) {
        super(value);
    }

    protected Condition convertEquals(ComparableValue comparableValue, Field field, Condition whereCondition) {
        Comparable value = comparableValue.getValue();

        if ("null".equals(value)) {
            return field.isNull();
        }

        Class<?> javaType = field.getDataType().getType();
        if (String.class.isAssignableFrom(javaType)) {
            if (comparableValue.isIgnoreCase()) {
                return field.like(value.toString());
            } else {
                return field.likeIgnoreCase(value.toString().toLowerCase());
            }
        }

        return field.equal(value);
    }

}
