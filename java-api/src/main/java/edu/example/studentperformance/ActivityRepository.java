/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
/**
 *
 * @author Acer
 */
public class ActivityRepository {

    private final Database database;

    public ActivityRepository(Database database) {
        this.database = database;
    }

    public void save(AcademicEvent event) {
        String sql = "INSERT INTO academic_activity_log "
                + "(event_type, student_id, description, event_date) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, event.getType().name());
            statement.setInt(2, event.getStudentId());
            statement.setString(3, event.getDescription());
            statement.setTimestamp(4, Timestamp.valueOf(event.getDateTime()));

            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new DataAccessException(
                    "Could not save activity", exception);
        }
    }
}

