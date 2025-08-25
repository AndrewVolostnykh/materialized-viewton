package core.viewton.operator;

import core.viewton.RawWhereClause;
import org.jooq.Condition;
import org.jooq.Field;

public class LessOrEqualsOperator extends Operator {

    public LessOrEqualsOperator() {
        super("<=");
    }

    @Override
    public Condition toCondition(RawWhereClause clause, Field field, Condition cb) {
        return field.lessOrEqual(firstValueToComparable(clause, field).getValue());
    }
}
