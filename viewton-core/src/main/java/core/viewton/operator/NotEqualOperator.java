package core.viewton.operator;

import core.viewton.RawWhereClause;
import core.viewton.operator.common.EqualBasedOperator;
import org.jooq.Condition;
import org.jooq.Field;

public class NotEqualOperator extends EqualBasedOperator {

    public NotEqualOperator() {
        super("<>");
    }


    @Override
    public Condition toCondition(RawWhereClause clause, Field field, Condition cb) {
        // FIXME: should be not + convertEquals
        return field.notEqual(firstValueToComparable(clause, field).getValue());
    }
}
