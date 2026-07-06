package com.library.dao;

import com.library.config.Database;
import com.library.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MemberDao {
    public void add(Member member) throws SQLException {
        String sql = "INSERT INTO members (name, phone, email) VALUES (?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getName());
            statement.setString(2, member.getPhone());
            statement.setString(3, member.getEmail());
            statement.executeUpdate();
        }
    }

    public boolean update(Member member) throws SQLException {
        String sql = "UPDATE members SET name = ?, phone = ?, email = ? WHERE member_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getName());
            statement.setString(2, member.getPhone());
            statement.setString(3, member.getEmail());
            statement.setInt(4, member.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int memberId) throws SQLException {
        String sql = "DELETE FROM members WHERE member_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, memberId);
            return statement.executeUpdate() > 0;
        }
    }

    public Optional<Member> findById(int memberId) throws SQLException {
        String sql = "SELECT * FROM members WHERE member_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Member> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM members WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY member_id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            statement.setString(1, like);
            statement.setString(2, like);
            statement.setString(3, like);
            try (ResultSet result = statement.executeQuery()) {
                return mapAll(result);
            }
        }
    }

    public List<Member> findAll() throws SQLException {
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM members ORDER BY member_id")) {
            return mapAll(result);
        }
    }

    private List<Member> mapAll(ResultSet result) throws SQLException {
        List<Member> members = new ArrayList<>();
        while (result.next()) {
            members.add(map(result));
        }
        return members;
    }

    private Member map(ResultSet result) throws SQLException {
        return new Member(
                result.getInt("member_id"),
                result.getString("name"),
                result.getString("phone"),
                result.getString("email")
        );
    }
}
