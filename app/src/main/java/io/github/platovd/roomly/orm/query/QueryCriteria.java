package io.github.platovd.roomly.orm.query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class QueryCriteria {
    private final List<Condition> conditions = new ArrayList<>();

    private QueryCriteria() {
    }

    public static QueryCriteria empty() {
        return new QueryCriteria();
    }

    public static QueryCriteria where(String column, Operator operator, Object value) {
        return new QueryCriteria().and(column, operator, value);
    }

    public QueryCriteria and(String column, Operator operator, Object value) {
        conditions.add(new Condition(column, operator, value));
        return this;
    }

    public List<Condition> conditions() {
        return Collections.unmodifiableList(conditions);
    }
}
