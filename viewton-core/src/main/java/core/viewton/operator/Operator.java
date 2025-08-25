package core.viewton.operator;

import lombok.Getter;
import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.RawWhereClause;
import core.viewton.dto.ComparableValue;
import core.viewton.type.JavaTypeToComparableResolver;

import java.util.List;

/**
 * Abstract base class representing an operator used for querying and filtering in requests.
 * <p>
 * Operators are typically used to perform specific operations (like comparison or range checking)
 * on fields in query parameters. This class encapsulates the operator value and provides common functionality
 * for all operator types.
 * </p>
 */
@Getter
public abstract class Operator {

    private final String value;

    public Operator(String value) {
        this.value = value;
    }

    public boolean contains(String condition) {
        return condition.contains(value);
    }

    public abstract Condition toCondition(RawWhereClause clause, Field<?> field, Condition whereCondition);

    protected List<ComparableValue> valueToComparable(RawWhereClause clause, Field<?> field) {
        return clause.getValues()
                .stream()
                .map((rawValue -> {
                    rawValue.setJavaType(field.getDataType().getType());
                    return JavaTypeToComparableResolver.toJavaComparable(rawValue);
                }))
                .toList();
    }

    protected ComparableValue firstValueToComparable(RawWhereClause clause, Field<?> path) {
        return this.valueToComparable(clause, path)
                .getFirst();
    }
}
