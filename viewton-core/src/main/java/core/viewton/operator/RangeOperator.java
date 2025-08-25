package core.viewton.operator;

import core.viewton.RawWhereClause;
import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.dto.ComparableValue;

import java.util.List;

public class RangeOperator extends Operator {

    public RangeOperator() {
        super("..");
    }

    @Override
    public Condition toCondition(RawWhereClause clause, Field field, Condition cb) {
        List<ComparableValue> pair = valueToComparable(clause, field);
        if (pair.size() != 2) {
            throw new IllegalArgumentException("Invalid range clause: " + clause);
        }

        return field.between(pair.get(0).getValue(), pair.get(1).getValue());
    }
}
