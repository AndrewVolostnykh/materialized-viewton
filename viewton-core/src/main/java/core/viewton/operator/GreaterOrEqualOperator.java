package core.viewton.operator;

import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.RawWhereClause;

public class GreaterOrEqualOperator extends Operator {

    public GreaterOrEqualOperator() {
        super(">=");
    }

    /**
     * Converts a "greater than or equal to" operator to a {@link Predicate}.
     *
     * @param clause The {@link RawWhereClause} containing the greater-than-or-equal condition.
     * @param path   The {@link Path} to the entity field.
     * @param cb     The {@link CriteriaBuilder} used to create the predicate.
     * @return A Criteria API predicate representing the greater-than-or-equal comparison.
     */
    @Override
    public Condition toCondition(RawWhereClause clause, Field field, Condition cb) {
        return field.greaterOrEqual(firstValueToComparable(clause, field).getValue());
    }
}
