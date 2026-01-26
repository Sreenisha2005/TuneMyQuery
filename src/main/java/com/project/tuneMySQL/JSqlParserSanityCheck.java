package com.project.tuneMySQL;

import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectItem;

public class JSqlParserSanityCheck {

    public static void main(String[] args) throws Exception {

        String sql = "SELECT * FROM users";

        Select select = (Select) CCJSqlParserUtil.parse(sql);
        PlainSelect ps = (PlainSelect) select.getSelectBody();

        SelectItem<?> item = ps.getSelectItems().get(0);

        System.out.println(item.getClass().getName());
    }
}