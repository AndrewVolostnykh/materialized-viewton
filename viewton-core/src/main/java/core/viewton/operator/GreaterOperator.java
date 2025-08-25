package core.viewton.operator;

import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.RawWhereClause;

public class GreaterOperator extends Operator {
    public GreaterOperator() {
        super(">");
    }

    @Override
    public Condition toCondition(RawWhereClause clause, Field field, Condition whereCondition) {
        return field.greaterThan(firstValueToComparable(clause, field).getValue());
    }
}
