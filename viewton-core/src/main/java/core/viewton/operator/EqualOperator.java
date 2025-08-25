package core.viewton.operator;

import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.RawWhereClause;
import core.viewton.operator.common.EqualBasedOperator;

public class EqualOperator extends EqualBasedOperator {

    public EqualOperator() {
        super("");
    }

    @Override
    public Condition toCondition(RawWhereClause clause, Field path, Condition whereCondition) {
        return convertEquals(firstValueToComparable(clause, path), path, whereCondition);
    }
}
