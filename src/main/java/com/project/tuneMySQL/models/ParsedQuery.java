package com.project.tuneMySQL.models;

import lombok.Data;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;

import java.util.ArrayList;
import java.util.List;

@Data
public class ParsedQuery {

    private final Select select;

    public ParsedQuery(Select select) {
        this.select = select;
    }

    public Select getSelect() {
        return select;
    }

    public PlainSelect getPlainSelect() {
        return select.getPlainSelect();
    }
}