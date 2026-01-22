package com.project.tuneMySQL.ai;

import com.project.tuneMySQL.ai.enums.QueryIntent;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.statement.select.PlainSelect;
import org.springframework.stereotype.Component;

@Component
public class QueryIntentDetector {

    public QueryIntent detect(ParsedQuery q) {
        PlainSelect select = q.getPlainSelect();
        if (select.getGroupBy() != null || select.getHaving() != null) {
            return QueryIntent.ANALYTICS;
        }

        if (select.getLimit() != null && select.getOrderByElements() != null) {
            return QueryIntent.OLTP;
        }

        if (select.getWhere() != null) {
            return QueryIntent.REPORTING;
        }

        return QueryIntent.OLTP;
    }
}