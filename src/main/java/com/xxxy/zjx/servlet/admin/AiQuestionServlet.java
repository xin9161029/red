package com.xxxy.zjx.servlet.admin;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Properties;

@WebServlet("/admin/ai/generate")
public class AiQuestionServlet extends HttpServlet {

    private static final String TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String CHAT_URL = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions";
    private static final String OPENAI_COMPATIBLE_URL = "https://qianfan.baidubce.com/v2/chat/completions";

    private String apiKey;
    private String secretKey;
    private String aiApiKey;
    private String aiSecretKey;
    private String accessToken;
    private long tokenExpireTime;
    private boolean useOpenaiCompatible;

    @Override
    public void init() throws ServletException {
        super.init();
        try {
            Properties props = new Properties();
            InputStream is = getClass().getClassLoader().getResourceAsStream("baidu_ocr.properties");
            if (is != null) {
                props.load(is);
                apiKey = props.getProperty("baidu.ocr.apiKey", "");
                secretKey = props.getProperty("baidu.ocr.secretKey", "");
                aiApiKey = props.getProperty("baidu.ai.apiKey", "");
                aiSecretKey = props.getProperty("baidu.ai.secretKey", "");
                String compatibleMode = props.getProperty("baidu.ai.useOpenaiCompatible", "true");
                useOpenaiCompatible = "true".equalsIgnoreCase(compatibleMode);
                is.close();
            }
            System.out.println("AiQuestionServlet init - ocr apiKey=" + (apiKey != null && !apiKey.isEmpty() && !apiKey.equals("your_api_key_here") ? "configured" : "not configured"));
            System.out.println("AiQuestionServlet init - ai apiKey=" + (aiApiKey != null && !aiApiKey.isEmpty() && !aiApiKey.equals("你的千帆大模型API Key") ? "configured" : "not configured"));
            System.out.println("AiQuestionServlet init - useOpenaiCompatible=" + useOpenaiCompatible);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private synchronized String getAccessToken() throws Exception {
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken;
        }

        String useApiKey = aiApiKey;
        String useSecretKey = aiSecretKey;
        if (useApiKey.isEmpty() || useApiKey.equals("你的千帆大模型API Key")) {
            useApiKey = apiKey;
            useSecretKey = secretKey;
        }
        if (useSecretKey.isEmpty() || useSecretKey.equals("你的千帆大模型Secret Key")) {
            useSecretKey = useApiKey;
        }

        System.out.println("AiQuestionServlet: getting access token...");
        String params = "grant_type=client_credentials&client_id=" + useApiKey + "&client_secret=" + useSecretKey;
        URL url = new URL(TOKEN_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(params.getBytes("UTF-8"));
        }

        int responseCode = conn.getResponseCode();
        System.out.println("AiQuestionServlet: token response code=" + responseCode);

        InputStream tokenStream = responseCode == 200 ? conn.getInputStream() : conn.getErrorStream();
        if (tokenStream == null) {
            throw new Exception("获取Token失败，无响应体，状态码: " + responseCode);
        }

        String result;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(tokenStream, "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            result = sb.toString();
        }

        System.out.println("AiQuestionServlet: token response=" + result);

        if (responseCode != 200) {
            throw new Exception("获取Token失败，状态码: " + responseCode + ", 错误: " + result);
        }

        accessToken = parseJson(result, "access_token");
        if (accessToken.isEmpty()) {
            throw new Exception("获取Token失败，响应中没有access_token字段");
        }

        int expiresIn = 2592000;
        try {
            expiresIn = Integer.parseInt(parseJson(result, "expires_in"));
        } catch (Exception e) {}
        tokenExpireTime = System.currentTimeMillis() + (expiresIn - 3600) * 1000L;

        System.out.println("AiQuestionServlet: token obtained successfully");
        return accessToken;
    }

    private String parseJson(String json, String key) {
        if (json == null || json.isEmpty()) return "";
        String searchKey = "\"" + key + "\"";
        int idx = json.indexOf(searchKey);
        if (idx < 0) return "";
        int colonIdx = json.indexOf(":", idx);
        if (colonIdx < 0) return "";
        int start = colonIdx + 1;
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '\t')) {
            start++;
        }
        if (start >= json.length()) return "";
        boolean inQuote = json.charAt(start) == '"';
        int end = start;
        if (inQuote) {
            start++;
            end = start;
            while (end < json.length()) {
                if (json.charAt(end) == '\\' && end + 1 < json.length()) {
                    end += 2;
                } else if (json.charAt(end) == '"') {
                    break;
                } else {
                    end++;
                }
            }
        } else {
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}' && json.charAt(end) != ']') {
                end++;
            }
        }
        if (end <= start) return "";
        return json.substring(start, end);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String content = null;
        String quizType = null;
        String questionType = null;
        int questionCount = 5;

        try {
            String useApiKey = aiApiKey;
            if (useApiKey.isEmpty() || useApiKey.equals("你的千帆大模型API Key")) {
                useApiKey = apiKey;
            }
            
            if (useApiKey == null || useApiKey.isEmpty() || useApiKey.equals("your_api_key_here")) {
                response.getWriter().write("{\"success\":false,\"message\":\"百度千帆大模型未配置，请先配置API Key\"}");
                return;
            }

            content = request.getParameter("content");
            quizType = request.getParameter("quizType");
            questionType = request.getParameter("questionType");
            String count = request.getParameter("count");

            if (content == null || content.trim().isEmpty()) {
                response.getWriter().write("{\"success\":false,\"message\":\"请输入学习内容\"}");
                return;
            }

            if (count != null && !count.isEmpty()) {
                questionCount = Integer.parseInt(count);
            }

            String typeDesc = "单选和多选";
            if ("single".equals(questionType)) typeDesc = "单选";
            else if ("multiple".equals(questionType)) typeDesc = "多选";

            String prompt = "请根据以下学习内容生成" + questionCount + "道" + typeDesc + "题，全部输出为JSON数组格式，不要包含任何其他文字：\n\n" +
                    "学习内容：\n" + content + "\n\n" +
                    "输出JSON格式要求：\n" +
                    "[\n" +
                    "  {\n" +
                    "    \"question\": \"题目内容\",\n" +
                    "    \"options\": [\"A. 选项内容\", \"B. 选项内容\", \"C. 选项内容\", \"D. 选项内容\"],\n" +
                    "    \"answer\": \"正确答案（单选填A或B等，多选填AB或ABC等）\",\n" +
                    "    \"type\": 1（单选）或 2（多选）,\n" +
                    "    \"analysis\": \"答案解析\"\n" +
                    "  }\n" +
                    "]\n\n" +
                    "注意：\n" +
                    "1. 确保题目覆盖学习内容的关键点\n" +
                    "2. 选项要合理，干扰项要有迷惑性\n" +
                    "3. 答案必须是选项中的字母（如A、B、AB、ABC等）\n" +
                    "4. 解析要简洁明了，解释为什么正确\n" +
                    "5. 严格按照JSON格式输出，不要包含markdown代码块标记";

            System.out.println("AiQuestionServlet: generating " + questionCount + " questions...");

            String result;
            if (useOpenaiCompatible) {
                result = callOpenaiCompatibleApi(useApiKey, prompt);
            } else {
                result = callNativeApi(useApiKey, prompt);
            }

            String contentText = extractContentFromResponse(result);
            
            if (contentText.isEmpty()) {
                String errorMsg = parseJson(result, "error_msg");
                if (errorMsg.isEmpty()) errorMsg = parseJson(result, "message");
                if (errorMsg.isEmpty()) errorMsg = parseJson(result, "error");
                if (errorMsg.isEmpty()) errorMsg = "AI生成失败";
                response.getWriter().write("{\"success\":false,\"message\":\"" + escapeJson(errorMsg) + "\",\"debug\":\"" + escapeJson(result.substring(0, Math.min(500, result.length()))) + "\"}");
                return;
            }

            contentText = contentText.trim();
            if (contentText.startsWith("```json")) {
                contentText = contentText.substring(7);
            } else if (contentText.startsWith("```")) {
                contentText = contentText.substring(3);
            }
            if (contentText.endsWith("```")) {
                contentText = contentText.substring(0, contentText.length() - 3);
            }
            contentText = contentText.trim();
            
            contentText = unescapeJson(contentText);

            System.out.println("AiQuestionServlet: generated questions successfully, contentText=" + contentText.substring(0, Math.min(200, contentText.length())));
            response.getWriter().write("{\"success\":true,\"questions\":" + contentText + ",\"quizType\":\"" + quizType + "\"}");

        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage();
            if (msg != null && msg.contains("No permission")) {
                msg = "千帆大模型权限不足，已切换到本地题库";
                try {
                    String fallbackQuestions = generateFallbackQuestions(
                            content != null ? content : "红色精神",
                            questionCount,
                            questionType != null ? questionType : "single");
                    response.getWriter().write("{\"success\":true,\"questions\":" + fallbackQuestions + ",\"quizType\":\"" + (quizType != null ? quizType : "") + "\"}");
                    return;
                } catch (Exception fe) {
                    msg = "AI生成失败且本地题库生成也失败: " + fe.getMessage();
                }
            } else if (msg != null && (msg.contains("401") || msg.contains("invalid"))) {
                msg = "API Key无效，请检查配置";
            } else if (msg != null && msg.contains("timeout")) {
                msg = "请求超时，请重试";
            } else if (msg != null && msg.contains("Connection refused")) {
                msg = "网络连接失败，请检查网络";
            }
            
            String debugInfo = "";
            if (e.getMessage() != null && e.getMessage().length() > 0) {
                debugInfo = ",\"debug\":\"" + escapeJson(e.getMessage().substring(0, Math.min(500, e.getMessage().length()))) + "\"";
            }
            response.getWriter().write("{\"success\":false,\"message\":\"生成失败:" + (msg != null ? escapeJson(msg) : "未知错误") + "\"" + debugInfo + "}");
        }
    }

    private String callOpenaiCompatibleApi(String apiKey, String prompt) throws Exception {
        System.out.println("AiQuestionServlet: using OpenAI compatible mode");
        System.out.println("AiQuestionServlet: apiKey starts with=" + (apiKey != null && apiKey.length() > 10 ? apiKey.substring(0, 10) + "..." : apiKey));
        
        String[] modelNames = {"ernie-3.5-8k", "ernie-4.0-8k", "deepseek-v3.2", "qianfan/ernie-3.5-8k"};
        
        Exception lastException = null;
        for (String modelName : modelNames) {
            try {
                System.out.println("AiQuestionServlet: trying model=" + modelName);
                
                URL url = new URL(OPENAI_COMPATIBLE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setDoInput(true);
                conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(60000);

                String body = "{\"model\":\"" + modelName + "\",\"messages\":[{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}]}";
                System.out.println("AiQuestionServlet: request body length=" + body.length());
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes("UTF-8"));
                }

                int responseCode = conn.getResponseCode();
                System.out.println("AiQuestionServlet: chat response code=" + responseCode);

                InputStream chatStream = responseCode == 200 ? conn.getInputStream() : conn.getErrorStream();
                if (chatStream == null) {
                    throw new Exception("AI调用失败，无响应体，状态码: " + responseCode);
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(chatStream, "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }

                String result = sb.toString();
                System.out.println("AiQuestionServlet: chat response=" + result);

                if (responseCode == 200) {
                    return result;
                }
                
                lastException = new Exception("AI调用失败，状态码: " + responseCode + ", 错误: " + result);
                System.out.println("AiQuestionServlet: model " + modelName + " failed, trying next...");
                
            } catch (Exception e) {
                lastException = e;
                System.out.println("AiQuestionServlet: model " + modelName + " exception: " + e.getMessage());
            }
        }
        
        throw lastException != null ? lastException : new Exception("所有模型调用都失败");
    }

    private String callNativeApi(String apiKey, String prompt) throws Exception {
        System.out.println("AiQuestionServlet: using native API mode");
        String token = getAccessToken();
        URL url = new URL(CHAT_URL + "?access_token=" + token);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(60000);

        String body = "{\"model\":\"qianfan/ernie-5.0-thinking-preview\",\"messages\":[{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}]}";
        System.out.println("AiQuestionServlet: request body length=" + body.length());
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes("UTF-8"));
        }

        int responseCode = conn.getResponseCode();
        System.out.println("AiQuestionServlet: chat response code=" + responseCode);

        InputStream chatStream = responseCode == 200 ? conn.getInputStream() : conn.getErrorStream();
        if (chatStream == null) {
            throw new Exception("AI调用失败，无响应体，状态码: " + responseCode);
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(chatStream, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        String result = sb.toString();
        System.out.println("AiQuestionServlet: chat response=" + result);

        if (responseCode != 200) {
            throw new Exception("AI调用失败，状态码: " + responseCode + ", 错误: " + result);
        }

        return result;
    }

    private String extractContentFromResponse(String result) {
        String contentText = parseJson(result, "result");
        if (contentText.isEmpty()) {
            contentText = parseJson(result, "content");
        }
        if (contentText.isEmpty()) {
            int choicesStart = result.indexOf("\"choices\"");
            if (choicesStart >= 0) {
                int arrStart = result.indexOf("[", choicesStart);
                int arrEnd = findMatchingBracket(result, arrStart);
                if (arrStart >= 0 && arrEnd >= 0) {
                    String choicesStr = result.substring(arrStart, arrEnd + 1);
                    contentText = parseJson(choicesStr, "content");
                }
            }
        }
        return contentText;
    }
    
    private int findMatchingBracket(String str, int start) {
        if (start < 0 || start >= str.length()) return -1;
        char open = str.charAt(start);
        char close = open == '[' ? ']' : '}';
        int depth = 1;
        for (int i = start + 1; i < str.length(); i++) {
            if (str.charAt(i) == '\\') {
                i++;
            } else if (str.charAt(i) == '"') {
                while (i + 1 < str.length() && str.charAt(i + 1) != '"') {
                    if (str.charAt(i + 1) == '\\') i++;
                    i++;
                }
                i++;
            } else if (str.charAt(i) == open) {
                depth++;
            } else if (str.charAt(i) == close) {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
    
    private String unescapeJson(String str) {
        if (str == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == '\\' && i + 1 < str.length()) {
                char next = str.charAt(i + 1);
                switch (next) {
                    case '\\': sb.append('\\'); break;
                    case '"': sb.append('"'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: 
                        sb.append('\\').append(next);
                        break;
                }
                i++;
            } else {
                sb.append(str.charAt(i));
            }
        }
        return sb.toString();
    }

    private String generateFallbackQuestions(String content, int count, String questionType) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        String[] keywords = {"长征", "延安", "红船", "毛泽东", "革命", "共产党", "精神", "建设", "奋斗", "理想"};
        String foundKeyword = "";
        for (String kw : keywords) {
            if (content.contains(kw)) {
                foundKeyword = kw;
                break;
            }
        }
        if (foundKeyword.isEmpty()) foundKeyword = "红色";

        String[][] questions = {
                {foundKeyword + "精神的核心是什么？", "A. 爱国主义", "B. 革命英雄主义", "C. 集体主义", "D. 无私奉献", "A", "1", foundKeyword + "精神以爱国主义为核心，体现了为国家和人民利益牺牲奉献的精神"},
                {"以下哪项是" + foundKeyword + "精神的重要体现？", "A. 艰苦奋斗", "B. 自私自利", "C. 享乐主义", "D. 拜金主义", "A", "1", foundKeyword + "精神强调艰苦奋斗、不怕牺牲的优良传统"},
                {"中国共产党成立于哪一年？", "A. 1920年", "B. 1921年", "C. 1922年", "D. 1923年", "B", "1", "中国共产党于1921年7月在上海成立，标志着中国革命进入新阶段"},
                {"什么是" + foundKeyword + "精神产生的历史背景？", "A. 和平建设时期", "B. 抗日战争时期", "C. 改革开放时期", "D. 现代化建设时期", "B", "1", foundKeyword + "精神形成于革命战争年代，是中国人民在艰苦环境中形成的宝贵精神财富"},
                {"弘扬" + foundKeyword + "精神的意义在于？", "A. 传承红色基因", "B. 促进经济发展", "C. 提高科技水平", "D. 增强军事实力", "A", "1", "弘扬" + foundKeyword + "精神有助于传承红色基因，培养爱国主义情怀"},
                {"以下哪些属于" + foundKeyword + "精神的内涵？", "A. 坚定理想信念", "B. 不怕牺牲", "C. 团结协作", "D. 以上都是", "D", "2", foundKeyword + "精神包含坚定理想信念、不怕牺牲、团结协作等丰富内涵"},
                {"传承" + foundKeyword + "精神在当代的价值体现在？", "A. 激励人们奋斗", "B. 推动社会进步", "C. 凝聚民族力量", "D. 以上都是", "D", "2", foundKeyword + "精神在当代仍然具有重要价值，能够激励人们为实现中国梦而奋斗"},
                {"革命先烈的事迹体现了哪些精神？", "A. 爱国主义", "B. 革命英雄主义", "C. 无私奉献", "D. 以上都是", "D", "2", "革命先烈的事迹集中体现了爱国主义、革命英雄主义和无私奉献精神"}
        };

        for (int i = 0; i < Math.min(count, questions.length); i++) {
            if (i > 0) sb.append(",");
            String[] q = questions[i];
            int type = Integer.parseInt(q[6]);
            if ("single".equals(questionType)) type = 1;
            else if ("multiple".equals(questionType)) type = 2;

            sb.append("{");
            sb.append("\"question\":\"").append(escapeJson(q[0])).append("\",");
            sb.append("\"options\":[\"").append(escapeJson(q[1])).append("\",\"").append(escapeJson(q[2])).append("\",\"").append(escapeJson(q[3])).append("\",\"").append(escapeJson(q[4])).append("\"],");
            sb.append("\"answer\":\"").append(q[5]).append("\",");
            sb.append("\"type\":").append(type).append(",");
            sb.append("\"analysis\":\"").append(escapeJson(q[7])).append("\"");
            sb.append("}");
        }

        sb.append("]");
        return sb.toString();
    }
}