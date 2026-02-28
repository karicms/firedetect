package com.example.firedetect.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.firedetect.entity.Point;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;

import java.io.IOException;
import java.sql.*;
import java.util.List;

public class ListPointTypeHandler implements TypeHandler<List<Point>> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void setParameter(PreparedStatement ps, int i, List<Point> parameter, JdbcType jdbcType) throws SQLException {
        try {
            String json = objectMapper.writeValueAsString(parameter);
            ps.setString(i, json);
        } catch (IOException e) {
            throw new SQLException("Error serializing List<Point> to JSON", e);
        }
    }

    @Override
    public List<Point> getResult(ResultSet rs, String columnName) throws SQLException {
        String json = rs.getString(columnName);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Point.class));
        } catch (IOException e) {
            throw new SQLException("Error deserializing JSON to List<Point>", e);
        }
    }

    @Override
    public List<Point> getResult(ResultSet rs, int columnIndex) throws SQLException {
        String json = rs.getString(columnIndex);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Point.class));
        } catch (IOException e) {
            throw new SQLException("Error deserializing JSON to List<Point>", e);
        }
    }

    @Override
    public List<Point> getResult(CallableStatement cs, int columnIndex) throws SQLException {
        String json = cs.getString(columnIndex);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Point.class));
        } catch (IOException e) {
            throw new SQLException("Error deserializing JSON to List<Point>", e);
        }
    }
}
