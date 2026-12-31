/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Acer
 */
public class NotificationRepository {

    private final Database database;

    public NotificationRepository(Database database) {
        this.database = database;
    }

    public void save(AcademicEvent event) {
        String sql = "INSERT INTO academic_notifications "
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
                    "Could not save notification", exception);
        }
    }

    public List<AcademicEvent> findAll() {
        String sql = "SELECT event_type, student_id, description, event_date "
                + "FROM academic_notifications ORDER BY event_date DESC, id DESC";

        List<AcademicEvent> events = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                AcademicEvent event = new AcademicEvent(
                        AcademicEvent.EventType.valueOf(rows.getString("event_type")),
                        rows.getInt("student_id"),
                        rows.getString("description"),
                        rows.getTimestamp("event_date").toLocalDateTime()
                );

                events.add(event);
            }

        } catch (SQLException exception) {
            throw new DataAccessException(
                    "Could not list notifications", exception);
        }

        return events;
    }
}