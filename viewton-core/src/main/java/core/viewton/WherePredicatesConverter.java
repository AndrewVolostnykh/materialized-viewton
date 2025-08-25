package core.viewton;

import org.jooq.Condition;
import org.jooq.Field;
import core.viewton.operator.EqualOperator;
import core.viewton.operator.GreaterOperator;
import core.viewton.operator.GreaterOrEqualOperator;
import core.viewton.operator.LessOperator;
import core.viewton.operator.LessOrEqualsOperator;
import core.viewton.operator.NotEqualOperator;
import core.viewton.operator.OrOperator;
import core.viewton.operator.RangeOperator;

import java.util.List;
import java.util.Map;

/**
 * A utility class that converts a list of {@link RawWhereClause} objects to a list of {@link Predicate} objects
 * for use with the Criteria API in Java Persistence Query Language (JPQL).
 *
 * <p>The `WherePredicatesConverter` class provides methods to register and convert different types of where clauses
 * (e.g., equality, inequality, range, and logical operators) into `Predicate` objects that can be used to build
 * a SQL query dynamically using the Criteria API.</p>
 *
 * <p>The class supports various operators, including:
 * <ul>
 *   <li>{@link LessOrEqualsOperator}</li>
 *   <li>{@link GreaterOrEqualOperator}</li>
 *   <li>{@link LessOperator}</li>
 *   <li>{@link GreaterOperator}</li>
 *   <li>{@link NotEqualOperator}</li>
 *   <li>{@link OrOperator}</li>
 *   <li>{@link RangeOperator}</li>
 *   <li>{@link EqualOperator}</li>
 * </ul>
 * </p>
 *
 * <p>This allows you to dynamically build JPQL queries based on the parsed where clauses.</p>
 */
public class WherePredicatesConverter {

    public static List<Condition> convert(
            List<? extends RawWhereClause> whereClauses,
            Map<String, ? extends Field> fields,
            Condition cb
    ) {
        return whereClauses.stream()
                .map(clause -> clause.getOperator()
                        .toCondition(
                                clause,
                                fields.get(clause.getFieldName()),
                                cb)
                )
                .toList();
    }

}