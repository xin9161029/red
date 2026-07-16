package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.Question;
import com.xxxy.zjx.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    public List<Question> findAll() {
        String sql = "SELECT id, content, option_a, option_b, option_c, option_d, answer, score, type, quiz_type FROM question ORDER BY id ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Question> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Question question = new Question();
                question.setId(rs.getInt("id"));
                question.setContent(rs.getString("content"));
                question.setOptionA(rs.getString("option_a"));
                question.setOptionB(rs.getString("option_b"));
                question.setOptionC(rs.getString("option_c"));
                question.setOptionD(rs.getString("option_d"));
                question.setAnswer(rs.getString("answer"));
                question.setScore(rs.getInt("score"));
                question.setType(rs.getInt("type"));
                question.setQuizType(rs.getInt("quiz_type"));
                list.add(question);
            }
        } catch (SQLException e) {
            System.err.println("QuestionDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public List<Question> findByQuizType(Integer quizType) {
        String sql = "SELECT id, content, option_a, option_b, option_c, option_d, answer, score, type, quiz_type FROM question WHERE quiz_type = ? ORDER BY id ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Question> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quizType);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Question question = new Question();
                question.setId(rs.getInt("id"));
                question.setContent(rs.getString("content"));
                question.setOptionA(rs.getString("option_a"));
                question.setOptionB(rs.getString("option_b"));
                question.setOptionC(rs.getString("option_c"));
                question.setOptionD(rs.getString("option_d"));
                question.setAnswer(rs.getString("answer"));
                question.setScore(rs.getInt("score"));
                question.setType(rs.getInt("type"));
                question.setQuizType(rs.getInt("quiz_type"));
                list.add(question);
            }
        } catch (SQLException e) {
            System.err.println("QuestionDAO.findByQuizType error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public Question findById(Integer id) {
        String sql = "SELECT id, content, option_a, option_b, option_c, option_d, answer, score, type, quiz_type FROM question WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                Question question = new Question();
                question.setId(rs.getInt("id"));
                question.setContent(rs.getString("content"));
                question.setOptionA(rs.getString("option_a"));
                question.setOptionB(rs.getString("option_b"));
                question.setOptionC(rs.getString("option_c"));
                question.setOptionD(rs.getString("option_d"));
                question.setAnswer(rs.getString("answer"));
                question.setScore(rs.getInt("score"));
                question.setType(rs.getInt("type"));
                question.setQuizType(rs.getInt("quiz_type"));
                return question;
            }
        } catch (SQLException e) {
            System.err.println("QuestionDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean add(Question question) {
        String sql = "INSERT INTO question (content, option_a, option_b, option_c, option_d, answer, score, type, quiz_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, question.getContent());
            pstmt.setString(2, question.getOptionA());
            pstmt.setString(3, question.getOptionB());
            pstmt.setString(4, question.getOptionC());
            pstmt.setString(5, question.getOptionD());
            pstmt.setString(6, question.getAnswer());
            pstmt.setInt(7, question.getScore());
            pstmt.setInt(8, question.getType() != null ? question.getType() : 1);
            pstmt.setInt(9, question.getQuizType() != null ? question.getQuizType() : 1);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("QuestionDAO.add error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean update(Question question) {
        String sql = "UPDATE question SET content = ?, option_a = ?, option_b = ?, option_c = ?, option_d = ?, answer = ?, score = ?, type = ?, quiz_type = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, question.getContent());
            pstmt.setString(2, question.getOptionA());
            pstmt.setString(3, question.getOptionB());
            pstmt.setString(4, question.getOptionC());
            pstmt.setString(5, question.getOptionD());
            pstmt.setString(6, question.getAnswer());
            pstmt.setInt(7, question.getScore());
            pstmt.setInt(8, question.getType() != null ? question.getType() : 1);
            pstmt.setInt(9, question.getQuizType() != null ? question.getQuizType() : 1);
            pstmt.setInt(10, question.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("QuestionDAO.update error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM question WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("QuestionDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public List<Integer> getDistinctQuizTypes() {
        String sql = "SELECT DISTINCT quiz_type FROM question ORDER BY quiz_type ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Integer> types = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                types.add(rs.getInt("quiz_type"));
            }
        } catch (SQLException e) {
            System.err.println("QuestionDAO.getDistinctQuizTypes error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return types;
    }

    public int getQuestionCountByQuizType(Integer quizType) {
        String sql = "SELECT COUNT(*) FROM question WHERE quiz_type = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quizType);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("QuestionDAO.getQuestionCountByQuizType error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    public int getMaxQuizType() {
        String sql = "SELECT COALESCE(MAX(quiz_type), 3) FROM question";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("QuestionDAO.getMaxQuizType error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 3;
    }

    public void initQuestions() {
        List<Question> questions = new ArrayList<>();
        
        questions.add(new Question(null, "成为党探索中国社会主义建设道路良好开端的文章，是毛泽东发表的：", "《论人民民主专政》", "《论十大关系》", "《纪念孙中山先生》", "《关于正确处理人民内部矛盾的问题》", "B", 10, 1, 1));
        questions.add(new Question(null, "《论十大关系》的前五条主要讨论经济问题，其中前三条讲重工业和轻工业、农业的关系，沿海工业和内地工业的关系，经济建设和国防建设的关系。这实际上明确提出了：", "中国的工业化道路问题", "中国的经济建设问题", "中国的工业发展问题", "工业发展的平衡问题", "A", 10, 1, 1));
        questions.add(new Question(null, "毛泽东系统论述社会主义社会矛盾理论的著作是：", "《关于正确处理人民内部矛盾的问题》", "《新民主主义论》", "《论十大关系》", "《中国社会各阶级的分析》", "A", 10, 1, 1));
        questions.add(new Question(null, "毛泽东在《关于正确处理人民内部矛盾的问题》的报告中指出，社会主义社会的基本矛盾是：", "人民内部的非对抗性的矛盾", "生产关系和生产力之间、上层建筑和经济基础之间的矛盾", "无产阶级和资产阶级之间、社会主义和资本主义之间的矛盾", "人民日益增长的物质文化需要同落后的社会生产之间的矛盾", "B", 10, 1, 1));
        questions.add(new Question(null, "毛泽东认为社会主义社会基本矛盾的特点是：", "相适应", "相矛盾", "又相适应又相矛盾", "不相适应又不相矛盾", "C", 10, 1, 1));
        
        questions.add(new Question(null, "中国共产党的根本宗旨是：", "实现共产主义", "全心全意为人民服务", "建设社会主义", "实现民族复兴", "B", 10, 1, 2));
        questions.add(new Question(null, "中国共产党的最高理想和最终目标是：", "实现社会主义现代化", "实现共产主义", "实现中华民族伟大复兴", "全面建设小康社会", "B", 10, 1, 2));
        questions.add(new Question(null, "以下哪些是中国共产党的优良作风？", "理论联系实际", "密切联系群众", "批评与自我批评", "以上都是", "D", 10, 2, 2));
        questions.add(new Question(null, "中国共产党成立的时间是：", "1921年7月1日", "1921年7月23日", "1922年7月1日", "1922年7月23日", "B", 10, 1, 2));
        questions.add(new Question(null, "以下哪些属于红船精神的内涵？", "开天辟地、敢为人先的首创精神", "坚定理想、百折不挠的奋斗精神", "立党为公、忠诚为民的奉献精神", "以上都是", "D", 10, 2, 2));
        
        questions.add(new Question(null, "长征精神的核心是：", "不怕牺牲、英勇战斗", "坚定信念、艰苦奋斗", "实事求是、独立自主", "团结互助、顾全大局", "B", 10, 1, 3));
        questions.add(new Question(null, "遵义会议召开的时间是：", "1934年1月", "1935年1月", "1936年1月", "1937年1月", "B", 10, 1, 3));
        questions.add(new Question(null, "以下哪些是长征中的重要事件？", "四渡赤水", "飞夺泸定桥", "爬雪山过草地", "以上都是", "D", 10, 2, 3));
        questions.add(new Question(null, "延安精神的主要内容包括：", "坚定正确的政治方向", "解放思想、实事求是的思想路线", "全心全意为人民服务的根本宗旨", "以上都是", "D", 10, 2, 3));
        questions.add(new Question(null, "抗日民族统一战线正式形成的标志是：", "西安事变的和平解决", "七七事变", "国共合作宣言的发表", "淞沪会战", "C", 10, 1, 3));

        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO question (content, option_a, option_b, option_c, option_d, answer, score, type, quiz_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            for (Question q : questions) {
                pstmt.setString(1, q.getContent());
                pstmt.setString(2, q.getOptionA());
                pstmt.setString(3, q.getOptionB());
                pstmt.setString(4, q.getOptionC());
                pstmt.setString(5, q.getOptionD());
                pstmt.setString(6, q.getAnswer());
                pstmt.setInt(7, q.getScore());
                pstmt.setInt(8, q.getType());
                pstmt.setInt(9, q.getQuizType());
                pstmt.executeUpdate();
            }
            System.out.println("初始化题目数据完成，共添加 " + questions.size() + " 道题目");
        } catch (SQLException e) {
            System.err.println("QuestionDAO.initQuestions error: " + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }
}
