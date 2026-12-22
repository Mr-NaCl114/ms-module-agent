package com.lods.agent.infrastructure.repo;

import com.lods.agent.domain.model.provider.ReasoningEffort;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ReasoningEffort 与数据库小写 wire 值的转换。
 * 核心跳转：Provider Mapper -> ReasoningEffort。
 */
@MappedTypes(ReasoningEffort.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class ReasoningEffortTypeHandler extends BaseTypeHandler<ReasoningEffort> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int index,
                                    ReasoningEffort parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(index, parameter.code());
    }

    @Override
    public ReasoningEffort getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return ReasoningEffort.fromCode(rs.getString(columnName));
    }

    @Override
    public ReasoningEffort getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return ReasoningEffort.fromCode(rs.getString(columnIndex));
    }

    @Override
    public ReasoningEffort getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return ReasoningEffort.fromCode(cs.getString(columnIndex));
    }
}
