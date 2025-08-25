package core.viewton.operator;

import core.viewton.RawWhereClause;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.impl.DSL;
import core.viewton.operator.common.EqualBasedOperator;

public class OrOperator extends EqualBasedOperator {

    public OrOperator() {
        super("|");
    }

    @Override
    public Condition toCondition(RawWhereClause clause, Field field, Condition cb) {
        return valueToComparable(clause, field).stream()
                .map(fieldValue -> convertEquals(fieldValue, field, cb))
                .reduce(DSL.falseCondition(), Condition::or);
    }
}
