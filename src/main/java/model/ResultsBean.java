package model;


import javax.sql.DataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.annotation.Resource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.List;
import java.util.ArrayList;


@ApplicationScoped
public class ResultsBean {

    @Resource(lookup = "java:jboss/datasources/Lab3DS")
    private DataSource dataSource;

    public void addResults(List<PointResult> results) throws SQLException {
        String sql = """
            INSERT INTO point_results (x, y, r, hit)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            connection.setAutoCommit(false);

            try {
                for (PointResult result : results) {
                    statement.setBigDecimal(1, result.getX());
                    statement.setBigDecimal(2, result.getY());
                    statement.setBigDecimal(3, result.getR());
                    statement.setBoolean(4, result.isHit());

                    statement.addBatch();
                }

                statement.executeBatch();
                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<PointResult> getResults() {
        String sql = """
            SELECT x, y, r, hit
            FROM point_results
            ORDER BY id
            """;

        List<PointResult> results = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                PointResult result = new PointResult(
                    resultSet.getBigDecimal("x"),
                    resultSet.getBigDecimal("y"),
                    resultSet.getBigDecimal("r"),
                    resultSet.getBoolean("hit")
                );

                results.add(result);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Не удалось получить историю проверок", e
            );
        }

        return results;
    }

    public void clearResults() throws SQLException {
        String sql = "DELETE FROM point_results";

        try (Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.executeUpdate();
        }
    }
}
