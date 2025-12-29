package com.yunji.system.config.mybatis;

import lombok.Data;


/**
 * @author : peter-zhu
 * @date : 2024/12/6 11:23
 * @description : TODO
 **/
@Data
public class SqlParseConcat {
    private String column;
    private String concatSql;
    private String symbol;

    public SqlParseConcat(String column, String concatSql) {
        this.column = column;
        this.concatSql = concatSql;
    }

    public SqlParseConcat(String column, String concatSql, String symbol) {
        this.column = column;
        this.concatSql = concatSql;
        this.symbol = symbol;
    }

}
