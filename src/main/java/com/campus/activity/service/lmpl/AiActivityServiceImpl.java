package com.campus.activity.service.lmpl;

import com.campus.activity.config.TongyiConfig;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.service.AiActivityService;
import com.campus.activity.vo.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI活动服务实现类
 * 实现AI活动生成、历史风格化生成、AI智能推荐三大核心能力
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiActivityServiceImpl implements AiActivityService {

    private final TongyiConfig tongyiConfig;
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== AI 普通生成 ====================
    /**
     * 普通AI生成活动
     * 核心逻辑：构建系统提示词 → 拼接用户输入 → 调用通义千问API → 解析响应结果
     */
    @Override
    public AiGenerateResult generateActivity(AiGenerateRequest request) {
        try {
            String systemPrompt = buildSystemPrompt(request.getPreferredCategory()); // 构建通用生成提示词
            String userPrompt = request.getPrompt();
            String aiResponse = callTongyiApi(systemPrompt, userPrompt); // 调用通义千问API
            return parseAiResponse(aiResponse); // 解析AI返回的JSON格式活动数据
        } catch (Exception e) {
            log.error("AI 生成活动失败", e);
            AiGenerateResult result = new AiGenerateResult();
            result.setStatus("failed");
            result.setErrorMessage("生成失败：" + e.getMessage());
            return result;
        }
    }

    // ==================== 基于历史风格生成 ====================
    /**
     * 基于用户历史活动风格生成活动（增强版）
     * 核心逻辑：获取历史活动 → 分析风格特征 → 构建增强提示词 → 调用AI生成 → 补充历史关联信息
     */
    @Override
    public AiGenerateResult generateFromHistory(Long userId, String theme,
                                                List<Long> historyIds,
                                                String preferredCategory,
                                                String targetDept) {
        try {
            // 1. 获取用户历史活动（指定ID/默认最近3个）
            List<Activity> historyActivities = getHistoryActivities(userId, historyIds);

            // 2. 无历史活动则降级为普通生成
            if (historyActivities.isEmpty()) {
                log.info("用户 {} 没有历史活动，使用普通生成", userId);
                AiGenerateRequest request = new AiGenerateRequest();
                request.setPrompt(theme);
                request.setPreferredCategory(preferredCategory);
                request.setTargetDept(targetDept);
                return generateActivity(request);
            }

            // 3. 分析历史活动风格（评分、参与人数、标签、分类等）
            HistoryStyleAnalysis styleAnalysis = analyzeActivities(historyActivities);

            // 4. 构建融合历史风格的增强提示词
            String enhancedPrompt = buildHistoryBasedPrompt(theme, styleAnalysis,
                    historyActivities, preferredCategory, targetDept);

            // 5. 调用AI生成活动
            String systemPrompt = buildSystemPrompt(preferredCategory);
            String aiResponse = callTongyiApi(systemPrompt, enhancedPrompt);
            AiGenerateResult result = parseAiResponse(aiResponse);

            // 6. 补充历史关联信息（来源、对比分析等）
            if ("success".equals(result.getStatus())) {
                enrichResultWithHistoryInfo(result, historyActivities, styleAnalysis);
            }

            return result;

        } catch (Exception e) {
            log.error("基于历史生成活动失败", e);
            AiGenerateResult result = new AiGenerateResult();
            result.setStatus("failed");
            result.setErrorMessage("基于历史生成失败：" + e.getMessage());
            return result;
        }
    }

    /**
     * 获取用户历史活动列表（支持状态筛选）
     * 为历史风格分析提供原始数据
     */
    @Override
    public List<Activity> getUserHistoryActivities(Long userId, String status) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getOrganizerId, userId);

        // 状态筛选：2=已发布/已完成
        if ("completed".equals(status)) {
            wrapper.ge(Activity::getStatus, 2);
        }

        wrapper.orderByDesc(Activity::getCreateTime);
        return activityMapper.selectList(wrapper);
    }

    /**
     * 分析指定历史活动的风格特征
     * 对外暴露的风格分析入口，适配接口调用
     */
    @Override
    public HistoryStyleAnalysis analyzeHistoryStyle(Long userId, List<Long> activityIds) {
        List<Activity> activities = activityMapper.selectBatchIds(activityIds);
        return analyzeActivities(activities);
    }

    // ==================== 用户端AI智能推荐 ====================
    /**
     * AI对话式活动推荐
     * 核心逻辑：解析用户对话 → 调用AI理解需求 → 提取活动分类 → 查询推荐活动 → 构建响应
     */
    @Override
    public AiChatResponse chatRecommend(AiChatRequest request) {
        AiChatResponse response = new AiChatResponse();

        try {
            String userMessage = request.getMessage();
            if (userMessage == null || userMessage.trim().isEmpty()) {
                response.setSuccess(false);
                response.setErrorMessage("消息不能为空");
                return response;
            }

            // 1. 构建对话场景系统提示词（限定回复风格、活动类型）
            String systemPrompt = buildChatSystemPrompt();

            // 2. 拼接历史对话+当前问题，构建完整用户输入
            String userPrompt = buildChatUserPrompt(request);

            // 3. 调用通义千问API获取回复
            String aiResponse = callTongyiApi(systemPrompt, userPrompt);

            // 4. 从AI回复中提取活动分类关键词
            String category = extractCategoryFromResponse(aiResponse);

            // 5. 查询对应分类的优质活动（默认返回3个）
            List<Activity> activities = getRecommendedActivities(3, category);

            // 6. 构建最终响应（回复语+推荐活动列表）
            response.setSuccess(true);
            response.setReply(aiResponse);
            response.setActivities(activities);

            log.info("AI 对话推荐成功，推荐活动数：{}", activities.size());

        } catch (Exception e) {
            log.error("AI 对话推荐失败", e);
            response.setSuccess(false);
            response.setErrorMessage("推荐失败：" + e.getMessage());
        }

        return response;
    }

    /**
     * 获取推荐的优秀活动列表
     * 核心逻辑：筛选已发布+审核通过的活动 → 按分类过滤 → 随机排序返回指定数量
     */
    @Override
    public List<Activity> getRecommendedActivities(Integer pageSize, String category) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        // 核心筛选条件：已发布（status=2）+ 审核通过（auditStatus=1）
        wrapper.eq(Activity::getStatus, 2)
                .eq(Activity::getAuditStatus, 1);

        // 可选分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }

        // 随机排序，返回指定数量
        wrapper.last("ORDER BY RAND() LIMIT " + pageSize);

        return activityMapper.selectList(wrapper);
    }

    // ==================== 通用辅助方法 ====================
    /**
     * 保存AI生成的活动到数据库
     * 核心逻辑：VO转Entity → 补充默认值 → 持久化
     */
    @Override
    public Activity saveGeneratedActivity(AiGenerateResult result, Long userId) {
        Activity activity = new Activity();
        // 基础信息赋值
        activity.setTitle(result.getTitle());
        activity.setDescription(result.getDescription());
        activity.setCategory(result.getCategory());

        // 标签转换（List→JSON字符串）
        try {
            activity.setTags(objectMapper.writeValueAsString(result.getTags()));
        } catch (Exception e) {
            activity.setTags("[\"活动\"]");
        }

        // 评分、参与人数等数值赋值
        activity.setScore(result.getScore());
        activity.setMaxParticipants(result.getMaxParticipants());
        activity.setCurrentParticipants(0);
        activity.setViewCount(0);
        activity.setLikeCount(0);

        // 状态默认值：草稿（1）、未审核（0）
        activity.setStatus(1);
        activity.setAuditStatus(0);

        // 组织者信息
        activity.setOrganizerId(userId);
        User user = userMapper.selectById(userId);
        if (user != null) {
            activity.setOrganizerName(Optional.ofNullable(user.getNickname()).orElse(user.getUsername()));
        }

        // 时间默认值：当前时间+1天 14:00 开始，默认时长2小时
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.plusDays(1).withHour(14).withMinute(0);
        activity.setStartTime(startTime);
        activity.setEndTime(startTime.plusHours(Optional.ofNullable(result.getDuration()).orElse(2)));


        // 持久化
        activityMapper.insert(activity);
        return activity;
    }

    // ==================== 私有工具方法（按场景归类）====================
    // --- 历史生成相关 ---
    /**
     * 获取用户历史活动（指定ID/默认最近3个）
     */
    private List<Activity> getHistoryActivities(Long userId, List<Long> historyIds) {
        if (historyIds != null && !historyIds.isEmpty()) {
            return activityMapper.selectBatchIds(historyIds);
        } else {
            return activityMapper.selectList(
                    new LambdaQueryWrapper<Activity>()
                            .eq(Activity::getOrganizerId, userId)
                            .orderByDesc(Activity::getCreateTime)
                            .last("LIMIT 3")
            );
        }
    }

    /**
     * 分析活动列表，提取风格特征（评分、参与人数、标签、分类等）
     */
    private HistoryStyleAnalysis analyzeActivities(List<Activity> activities) {
        HistoryStyleAnalysis analysis = new HistoryStyleAnalysis();

        // 1. 平均评分、平均参与人数统计
        analysis.setAvgScore((int) activities.stream()
                .mapToInt(a -> Optional.ofNullable(a.getScore()).orElse(0))
                .average().orElse(3));
        analysis.setAvgParticipants((int) activities.stream()
                .mapToInt(a -> Optional.ofNullable(a.getMaxParticipants()).orElse(50))
                .average().orElse(50));

        // 2. 最主要活动分类（按数量统计）
        Map<String, Long> categoryCount = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory, Collectors.counting()));
        String mainCategory = categoryCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("学术");
        analysis.setMainCategory(mainCategory);

        // 3. 提取高频标签（去重，最多取5个）
        Set<String> allTags = new HashSet<>();
        for (Activity act : activities) {
            if (act.getTags() != null) {
                parseActivityTags(act.getTags(), allTags);
            }
        }
        analysis.setCommonTags(new ArrayList<>(allTags).subList(0, Math.min(5, allTags.size())));

        // 4. 风格特征、成功因素、优化建议（固定模板+动态分类）
        analysis.setStyleCharacteristics(String.format("以%s为主，注重%s",
                mainCategory, "学术".equals(mainCategory) ? "知识深度" : "参与互动"));
        analysis.setSuccessFactors("组织有序，内容丰富");
        analysis.setImprovements("可增加互动环节，提升参与感");

        return analysis;
    }

    /**
     * 解析活动标签（兼容JSON数组/逗号分隔字符串）
     */
    private void parseActivityTags(String tagsStr, Set<String> allTags) {
        try {
            JsonNode tags = objectMapper.readTree(tagsStr);
            if (tags.isArray()) {
                tags.forEach(t -> allTags.add(t.asText()));
            }
        } catch (Exception e) {
            // 非JSON格式则按逗号分割
            allTags.addAll(Arrays.asList(tagsStr.split(",")));
        }
    }

    /**
     * 构建基于历史的增强提示词（融合历史风格+用户需求）
     */
    private String buildHistoryBasedPrompt(String theme, HistoryStyleAnalysis style,
                                           List<Activity> historyActivities,
                                           String preferredCategory,
                                           String targetDept) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("基于以下用户历史活动风格，生成一个新的活动方案：\n\n");
        prompt.append("【用户主题需求】\n").append(theme).append("\n\n");
        prompt.append("【历史风格特征分析】\n");
        prompt.append("- 主要活动类型：").append(style.getMainCategory()).append("\n");
        prompt.append("- 平均活动积分：").append(style.getAvgScore()).append("分\n");
        prompt.append("- 平均参与人数：").append(style.getAvgParticipants()).append("人\n");
        prompt.append("- 常用标签：").append(String.join(", ", style.getCommonTags())).append("\n");
        prompt.append("- 风格特征：").append(style.getStyleCharacteristics()).append("\n");
        prompt.append("- 成功要素：").append(style.getSuccessFactors()).append("\n");

        prompt.append("\n【历史活动参考】\n");
        for (int i = 0; i < Math.min(3, historyActivities.size()); i++) {
            Activity act = historyActivities.get(i);
            prompt.append(i + 1).append(". ").append(act.getTitle()).append("（").append(act.getCategory()).append("）\n");
        }

        if (preferredCategory != null && !preferredCategory.isEmpty()) {
            prompt.append("\n【用户偏好类型】").append(preferredCategory);
        }
        if (targetDept != null && !targetDept.isEmpty()) {
            prompt.append("\n【目标院系】").append(targetDept);
        }

        prompt.append("\n\n【生成要求】\n");
        prompt.append("1. 新活动应该继承历史活动的风格特征\n");
        prompt.append("2. 保持类似的参与人数规模（").append(style.getAvgParticipants()).append("人左右）\n");
        prompt.append("3. 积分设置参考历史水平（").append(style.getAvgScore()).append("分）\n");
        prompt.append("4. 在活动描述中体现与历史活动风格的延续性\n");
        prompt.append("5. 同时要有创新性，不能完全重复历史活动");

        return prompt.toString();
    }

    /**
     * 为生成结果补充历史关联信息
     */
    private void enrichResultWithHistoryInfo(AiGenerateResult result,
                                             List<Activity> historyActivities,
                                             HistoryStyleAnalysis analysis) {
        result.setGeneratedFromHistory(true);
        result.setReferencedHistoryIds(historyActivities.stream().map(Activity::getId).collect(Collectors.toList()));

        // 历史风格分析
        AiGenerateResult.HistoryAnalysis ha = new AiGenerateResult.HistoryAnalysis();
        ha.setStyleCharacteristics(analysis.getStyleCharacteristics());
        ha.setSuccessFactors(analysis.getSuccessFactors());
        ha.setImprovements(analysis.getImprovements());
        result.setHistoryAnalysis(ha);

        // 参与人数对比分析
        AiGenerateResult.HistoryComparison hc = new AiGenerateResult.HistoryComparison();
        int avgHistoryParticipants = analysis.getAvgParticipants();
        int predicted = result.getMaxParticipants();

        hc.setPredictedParticipants(predicted);
        if (predicted > avgHistoryParticipants * 1.2) {
            hc.setParticipantTrend("up");
            hc.setParticipantAnalysis("预计参与人数高于历史平均水平，建议加强宣传");
        } else if (predicted < avgHistoryParticipants * 0.8) {
            hc.setParticipantTrend("down");
            hc.setParticipantAnalysis("预计参与人数较保守，可适当扩大规模");
        } else {
            hc.setParticipantTrend("flat");
            hc.setParticipantAnalysis("预计参与人数与历史水平相当");
        }

        hc.setPredictedPopularity(4.0);
        hc.setSimilarityScore("85%");
        result.setHistoryComparison(hc);
    }

    // --- 普通生成相关 ---
    /**
     * 构建普通生成的系统提示词（限定返回JSON格式、活动规则）
     */
    private String buildSystemPrompt(String preferredCategory) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是一个专业的校园活动策划助手。请根据用户的需求生成完整的活动方案。\n\n");
        sb.append("请严格按照以下 JSON 格式返回结果（不要包含 markdown 代码块标记）：\n");
        sb.append("{\n");
        sb.append("  \"title\": \"活动标题（简洁有力，20 字以内）\",\n");
        sb.append("  \"description\": \"活动详细描述（包含活动目的、内容、流程等，200 字左右）\",\n");
        sb.append("  \"category\": \"活动分类（学术/文体/志愿/社团之一）\",\n");
        sb.append("  \"tags\": [\"标签 1\", \"标签 2\", \"标签 3\"],\n");
        sb.append("  \"score\": 积分数字（3 或 5）,\n");
        sb.append("  \"duration\": 活动时长小时数（1-4 小时）,\n");
        sb.append("  \"maxParticipants\": 最大参与人数（20-500 之间）\n");
        sb.append("}\n\n");

        if (preferredCategory != null && !preferredCategory.isEmpty()) {
            sb.append("用户偏好的活动类型是：").append(preferredCategory).append("，请优先考虑此类型。\n");
        }

        sb.append("要求：\n");
        sb.append("1. 标题要吸引人，符合大学生口味\n");
        sb.append("2. 描述要详细具体，包含活动亮点\n");
        sb.append("3. 标签要精准，便于搜索和推荐\n");
        sb.append("4. 积分设置要合理：普通活动 3 分，重要活动 5 分\n");
        sb.append("5. 参与人数要符合活动性质");

        return sb.toString();
    }

    // --- 智能推荐相关 ---
    /**
     * 构建对话场景的系统提示词（限定回复风格、活动类型说明）
     */
    private String buildChatSystemPrompt() {
        return "你是一个校园活动推荐助手。请根据用户的需求推荐合适的校园活动。\n\n" +
                "你需要：\n" +
                "1. 理解用户的兴趣和需求\n" +
                "2. 用友好、热情的语气回复\n" +
                "3. 在回复中暗示活动类型（学术/文体/志愿/社团），方便系统查询\n" +
                "4. 回复简洁明了，100 字以内\n\n" +
                "活动类型说明：\n" +
                "- 学术：讲座、研讨会、学习分享等\n" +
                "- 文体：比赛、演出、体育活动等\n" +
                "- 志愿：公益、服务、义工等\n" +
                "- 社团：兴趣小组、社团活动等";
    }

    /**
     * 构建对话场景的用户提示词（拼接历史对话+当前问题）
     */
    private String buildChatUserPrompt(AiChatRequest request) {
        StringBuilder userPrompt = new StringBuilder();
        if (request.getHistory() != null && !request.getHistory().isEmpty()) {
            userPrompt.append("【历史对话】\n");
            for (AiChatRequest.ChatMessage msg : request.getHistory()) {
                userPrompt.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
            }
            userPrompt.append("\n");
        }
        userPrompt.append("【当前问题】\n").append(request.getMessage());
        return userPrompt.toString();
    }

    /**
     * 从AI回复中提取活动分类关键词（用于后续推荐）
     */
    private String extractCategoryFromResponse(String response) {
        if (response == null) return "";

        String lower = response.toLowerCase();
        if (lower.contains("学术") || lower.contains("讲座") || lower.contains("学习")) {
            return "学术";
        } else if (lower.contains("文体") || lower.contains("比赛") || lower.contains("音乐") || lower.contains("体育")) {
            return "文体";
        } else if (lower.contains("志愿") || lower.contains("公益") || lower.contains("服务")) {
            return "志愿";
        } else if (lower.contains("社团") || lower.contains("兴趣")) {
            return "社团";
        }
        return "";
    }

    // --- 通用AI调用相关 ---
    /**
     * 调用通义千问API（硬编码配置，适配新版接口）
     */
    private String callTongyiApi(String systemPrompt, String userPrompt) {
        // 硬编码配置（实际应从配置类读取，此处为调试用）
        String apiKey = "sk-41f8f40399354426942196630bb1d1b1";
        String model = "qwen-turbo";
        String apiUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

        // 日志输出配置信息
        log.info("=== 通义千问配置（硬编码）===");
        log.info("apiKey: {}", apiKey != null && !apiKey.isEmpty() ? "已配置" : "未配置");
        log.info("model: {}", model);
        log.info("apiUrl: {}", apiUrl);
        log.info("==================");

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new RuntimeException("通义千问 API Key 未配置");
        }

        try {
            // 构建请求头（Authorization + JSON格式）
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            // 构建请求体（模型+消息列表）
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(createMessage("system", systemPrompt));
            messages.add(createMessage("user", userPrompt));
            requestBody.put("messages", messages);

            // 发送POST请求
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

            // 处理响应
            if (response.getStatusCode().is2xxSuccessful()) {
                return extractContentFromResponse(response.getBody());
            } else {
                throw new RuntimeException("API 调用失败：" + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("API 调用失败：" + e.getMessage(), e);
        }
    }

    /**
     * 提取AI响应中的内容（剥离JSON结构，只取回复文本）
     */
    private String extractContentFromResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                String content = choices.get(0).path("message").path("content").asText();
                if (content == null || content.isEmpty()) {
                    throw new RuntimeException("API 返回内容为空");
                }
                return content;
            }
            throw new RuntimeException("API 响应格式异常");
        } catch (Exception e) {
            throw new RuntimeException("解析 API 响应失败：" + e.getMessage());
        }
    }

    /**
     * 解析AI返回的JSON字符串，转换为AiGenerateResult
     */
    private AiGenerateResult parseAiResponse(String aiResponse) {
        AiGenerateResult result = new AiGenerateResult();
        result.setRawContent(aiResponse);

        try {
            // 清理JSON字符串（移除markdown代码块标记）
            String cleanJson = aiResponse.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("^```\\s*", "")
                    .replaceAll("``` $ ", "")
                    .trim();

            // 解析JSON
            JsonNode json = objectMapper.readTree(cleanJson);
            result.setTitle(json.path("title").asText());
            result.setDescription(json.path("description").asText());
            result.setCategory(json.path("category").asText());

            // 解析标签数组
            JsonNode tagsNode = json.path("tags");
            List<String> tags = new ArrayList<>();
            if (tagsNode.isArray()) {
                tagsNode.forEach(t -> tags.add(t.asText()));
            }
            result.setTags(tags.isEmpty() ? Arrays.asList("活动", "校园") : tags);

            // 解析数值字段（带默认值）
            result.setScore(json.path("score").asInt(3));
            result.setDuration(json.path("duration").asInt(2));
            result.setMaxParticipants(json.path("maxParticipants").asInt(50));
            result.setStatus("success");

        } catch (Exception e) {
            result.setStatus("failed");
            result.setErrorMessage("解析 AI 响应失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * 构建通义千问的消息体（role+content）
     */
    private Map<String, String> createMessage(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }
}