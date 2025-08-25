package core.viewton.operator;

import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.RawWhereClause;

public class LessOperator extends Operator {

    public LessOperator() {
        super("<");
    }

    @Override
    public Condition toCondition(RawWhereClause clause, Field field, Condition cb) {
        return field.lessThan(firstValueToComparable(clause, field).getValue());
    }
}
