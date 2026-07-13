package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.AnswerRecord;
import com.xxxy.zjx.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnswerRecordDAO {

    public List<AnswerRecord> findByUserId(Integer userId) {
        String sql = "SELECT ar.*, q.content as question_content FROM answer_record ar LEFT JOIN question q ON ar.question_id = q.id WHERE ar.user_id = ? ORDER BY ar.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<AnswerRecord> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                AnswerRecord record = new AnswerRecord();
                record.setId(rs.getInt("id"));
                record.setUserId(rs.getInt("user_id"));
                record.setQuestionId(rs.getInt("question_id"));
                record.setUserAnswer(rs.getString("user_answer"));
                record.setIsCorrect(rs.getInt("is_correct"));
                record.setScore(rs.getInt("score"));
                record.setCreateTime(rs.getTimestamp("create_time"));
                record.setQuestionContent(rs.getString("question_content"));
                record.setQuizType(rs.getInt("quiz_type"));
                record.setBatchId(rs.getString("batch_id"));
                list.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public Integer getTotalScore(Integer userId) {
        String sql = "SELECT COALESCE(SUM(score), 0) FROM answer_record WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    public void deleteByUserIdAndQuizType(Integer userId, Integer quizType) {
        String sql = "DELETE FROM answer_record WHERE user_id = ? AND quiz_type = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, quizType);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }
    
    public boolean add(AnswerRecord record) {
        String sql = "INSERT INTO answer_record (user_id, question_id, user_answer, is_correct, score, quiz_type, batch_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, record.getUserId());
            pstmt.setInt(2, record.getQuestionId());
            pstmt.setString(3, record.getUserAnswer());
            pstmt.setInt(4, record.getIsCorrect());
            pstmt.setInt(5, record.getScore());
            pstmt.setInt(6, record.getQuizType() != null ? record.getQuizType() : 1);
            pstmt.setString(7, record.getBatchId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    
    public Integer getTotalScoreByQuizType(Integer userId, Integer quizType) {
        String sql = "SELECT COALESCE(SUM(score), 0) FROM answer_record WHERE user_id = ? AND quiz_type = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, quizType);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    public Integer getLatestScoreByQuizType(Integer userId, Integer quizType) {
        String sql = "SELECT COALESCE(SUM(score), 0) FROM answer_record " +
                     "WHERE user_id = ? AND quiz_type = ? AND batch_id = (" +
                     "SELECT batch_id FROM answer_record WHERE user_id = ? AND quiz_type = ? " +
                     "ORDER BY create_time DESC LIMIT 1)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, quizType);
            pstmt.setInt(3, userId);
            pstmt.setInt(4, quizType);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }
    
    public List<AnswerRecord> findByUserIdAndQuizType(Integer userId, Integer quizType) {
        String sql = "SELECT ar.*, q.content as question_content FROM answer_record ar LEFT JOIN question q ON ar.question_id = q.id WHERE ar.user_id = ? AND ar.quiz_type = ? ORDER BY ar.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<AnswerRecord> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, quizType);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                AnswerRecord record = new AnswerRecord();
                record.setId(rs.getInt("id"));
                record.setUserId(rs.getInt("user_id"));
                record.setQuestionId(rs.getInt("question_id"));
                record.setUserAnswer(rs.getString("user_answer"));
                record.setIsCorrect(rs.getInt("is_correct"));
                record.setScore(rs.getInt("score"));
                record.setCreateTime(rs.getTimestamp("create_time"));
                record.setQuestionContent(rs.getString("question_content"));
                record.setQuizType(rs.getInt("quiz_type"));
                list.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }
}