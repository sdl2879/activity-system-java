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
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI活动生成与推荐服务实现类
 * 修复点：适配通义千问兼容OpenAI接口，解决messages/prompt参数错误
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiActivityServiceImpl implements AiActivityService {

    private final TongyiConfig tongyiConfig;
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // ==================== AI 普通活动生成 ====================
    @Override
    public AiGenerateResult generateActivity(AiGenerateRequest request) {
        try {
            // 参数校验
            if (request == null) {
                throw new IllegalArgumentException("生成请求不能为空");
            }

            String userPrompt = request.getPrompt();
            if (!StringUtils.hasText(userPrompt)) {
                userPrompt = "生成一个优质的校园活动方案";
            }

            // 构建系统提示词和调用AI
            String systemPrompt = buildSystemPrompt(request.getPreferredCategory());
            String aiResponse = callTongyiApi(systemPrompt, userPrompt);

            // 解析AI返回结果
            return parseAiResponse(aiResponse);

        } catch (Exception e) {
            log.error("AI 生成活动失败", e);
            AiGenerateResult result = new AiGenerateResult();
            result.setStatus("failed");
            result.setErrorMessage("生成失败：" + e.getMessage());
            return result;
        }
    }

    // ==================== 基于历史活动的AI生成 ====================
    @Override
    public AiGenerateResult generateFromHistory(Long userId, String theme,
                                                List<Long> historyIds,
                                                String preferredCategory,
                                                String targetDept) {
        try {
            // 参数校验
            if (userId == null) {
                throw new IllegalArgumentException("用户ID不能为空");
            }
            if (!StringUtils.hasText(theme)) {
                theme = "生成符合用户历史风格的校园活动";
            }

            // 获取用户历史活动
            List<Activity> historyActivities = getHistoryActivities(userId, historyIds);

            // 无历史活动则走普通生成
            if (historyActivities.isEmpty()) {
                log.info("用户 {} 无历史活动，使用普通生成", userId);
                AiGenerateRequest request = new AiGenerateRequest();
                request.setPrompt(theme);
                request.setPreferredCategory(preferredCategory);
                request.setTargetDept(targetDept);
                return generateActivity(request);
            }

            // 分析历史活动风格
            HistoryStyleAnalysis styleAnalysis = analyzeActivities(historyActivities);

            // 构建增强提示词
            String enhancedPrompt = buildHistoryBasedPrompt(theme, styleAnalysis,
                    historyActivities, preferredCategory, targetDept);

            // 调用AI生成
            String systemPrompt = buildSystemPrompt(preferredCategory);
            String aiResponse = callTongyiApi(systemPrompt, enhancedPrompt);
            AiGenerateResult result = parseAiResponse(aiResponse);

            // 补充历史相关信息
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

    // ==================== 用户历史活动查询 ====================
    @Override
    public List<Activity> getUserHistoryActivities(Long userId, String status) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getOrganizerId, userId);

        // 筛选已完成的活动
        if ("completed".equals(status)) {
            wrapper.ge(Activity::getStatus, 2);
        }

        wrapper.orderByDesc(Activity::getCreateTime);
        return activityMapper.selectList(wrapper);
    }

    // ==================== 历史活动风格分析 ====================
    @Override
    public HistoryStyleAnalysis analyzeHistoryStyle(Long userId, List<Long> activityIds) {
        List<Activity> activities = activityMapper.selectBatchIds(activityIds);
        return analyzeActivities(activities);
    }

    // ==================== AI智能推荐 ====================
    @Override
    public AiChatResponse chatRecommend(AiChatRequest request) {
        AiChatResponse response = new AiChatResponse();

        try {
            // 参数校验
            String userMessage = request.getMessage();
            if (!StringUtils.hasText(userMessage)) {
                response.setSuccess(false);
                response.setErrorMessage("消息不能为空");
                return response;
            }

            // 构建提示词并调用AI
            String systemPrompt = buildChatSystemPrompt();
            String userPrompt = buildChatUserPrompt(request);
            String aiResponse = callTongyiApi(systemPrompt, userPrompt);

            // 提取推荐分类并查询活动
            String category = extractCategoryFromResponse(aiResponse);
            List<Activity> activities = getRecommendedActivities(3, category);

            // 组装返回结果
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

    // ==================== 推荐活动查询 ====================
    @Override
    public List<Activity> getRecommendedActivities(Integer pageSize, String category) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        // 只推荐已发布的活动
        wrapper.eq(Activity::getStatus, 2)
                .eq(Activity::getAuditStatus, 1);

        // 按分类筛选
        if (StringUtils.hasText(category)) {
            wrapper.eq(Activity::getCategory, category);
        }

        // 随机推荐
        wrapper.last("ORDER BY RAND() LIMIT " + (pageSize != null ? pageSize : 3));

        return activityMapper.selectList(wrapper);
    }

    // ==================== 保存生成的活动 ====================
    @Override
    public Activity saveGeneratedActivity(AiGenerateResult result, Long userId) {
        Activity activity = new Activity();

        // 基础信息
        activity.setTitle(result.getTitle());
        activity.setDescription(result.getDescription());
        activity.setCategory(result.getCategory());

        // 扩展信息
        try {
            activity.setTags(objectMapper.writeValueAsString(result.getTags()));
        } catch (Exception e) {
            activity.setTags("[\"活动\",\"校园\"]");
        }

        activity.setScore(result.getScore());
        activity.setMaxParticipants(result.getMaxParticipants());
        activity.setCurrentParticipants(0);
        activity.setViewCount(0);
        activity.setLikeCount(0);

        // 状态信息
        activity.setStatus(1); // 草稿状态
        activity.setAuditStatus(0); // 待审核

        // 创建人信息
        activity.setOrganizerId(userId);
        User user = userMapper.selectById(userId);
        if (user != null) {
            activity.setOrganizerName(Optional.ofNullable(user.getNickname()).orElse(user.getUsername()));
        }

        // 时间信息
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.plusDays(1).withHour(14).withMinute(0);
        activity.setStartTime(startTime);
        activity.setEndTime(startTime.plusHours(result.getDuration()));
        activity.setCreateTime(now);
        activity.setUpdateTime(now);

        // 保存到数据库
        activityMapper.insert(activity);

        return activity;
    }

    // ==================== 私有工具方法 ====================
    /**
     * 获取用户历史活动（指定ID或最近3条）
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
     * 分析活动风格
     */
    private HistoryStyleAnalysis analyzeActivities(List<Activity> activities) {
        HistoryStyleAnalysis analysis = new HistoryStyleAnalysis();

        // 计算平均积分和参与人数
        int avgScore = (int) activities.stream()
                .mapToInt(Activity::getScore)
                .average()
                .orElse(3);

        int avgParticipants = (int) activities.stream()
                .mapToInt(Activity::getMaxParticipants)
                .average()
                .orElse(50);

        // 统计最常出现的分类
        Map<String, Long> categoryCount = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory, Collectors.counting()));

        String mainCategory = categoryCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("学术");

        // 提取所有标签
        Set<String> allTags = new HashSet<>();
        activities.forEach(activity -> {
            if (StringUtils.hasText(activity.getTags())) {
                try {
                    JsonNode tagsNode = objectMapper.readTree(activity.getTags());
                    tagsNode.forEach(tagNode -> allTags.add(tagNode.asText()));
                } catch (Exception e) {
                    // 解析失败则按逗号分割
                    String[] tags = activity.getTags().replace("[", "").replace("]", "").split(",");
                    Arrays.stream(tags).map(String::trim).forEach(allTags::add);
                }
            }
        });

        // 组装分析结果
        analysis.setAvgScore(avgScore);
        analysis.setAvgParticipants(avgParticipants);
        analysis.setMainCategory(mainCategory);
        analysis.setCommonTags(new ArrayList<>(allTags).subList(0, Math.min(allTags.size(), 5)));
        analysis.setStyleCharacteristics(String.format("以%s为主，注重%s",
                mainCategory, "学术".equals(mainCategory) ? "知识深度" : "参与互动"));
        analysis.setSuccessFactors("组织有序，内容丰富");
        analysis.setImprovements("可增加互动环节，提升参与感");

        return analysis;
    }

    /**
     * 构建历史活动增强提示词
     */
    private String buildHistoryBasedPrompt(String theme, HistoryStyleAnalysis style,
                                           List<Activity> historyActivities,
                                           String preferredCategory,
                                           String targetDept) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("基于以下用户历史活动风格，生成一个新的活动方案：\n\n");
        prompt.append("【用户主题需求】\n").append(theme).append("\n\n");
        prompt.append("【历史风格特征】\n");
        prompt.append("- 主要活动类型：").append(style.getMainCategory()).append("\n");
        prompt.append("- 平均活动积分：").append(style.getAvgScore()).append("分\n");
        prompt.append("- 平均参与人数：").append(style.getAvgParticipants()).append("人\n");
        prompt.append("- 常用标签：").append(String.join(", ", style.getCommonTags())).append("\n");
        prompt.append("- 风格特征：").append(style.getStyleCharacteristics()).append("\n\n");

        prompt.append("【历史活动参考】\n");
        for (int i = 0; i < Math.min(historyActivities.size(), 3); i++) {
            Activity act = historyActivities.get(i);
            prompt.append(i + 1).append(". ").append(act.getTitle())
                    .append("（").append(act.getCategory()).append("）\n");
        }

        if (StringUtils.hasText(preferredCategory)) {
            prompt.append("\n【偏好类型】").append(preferredCategory).append("\n");
        }
        if (StringUtils.hasText(targetDept)) {
            prompt.append("\n【目标院系】").append(targetDept).append("\n");
        }

        prompt.append("\n【生成要求】\n");
        prompt.append("1. 继承历史活动的风格特征\n");
        prompt.append("2. 参与人数规模与历史平均接近\n");
        prompt.append("3. 积分设置合理（3-5分）\n");
        prompt.append("4. 保持创新性，不重复历史活动\n");
        prompt.append("5. 严格按照指定JSON格式返回");

        return prompt.toString();
    }

    /**
     * 补充历史相关信息到生成结果
     */
    private void enrichResultWithHistoryInfo(AiGenerateResult result,
                                             List<Activity> historyActivities,
                                             HistoryStyleAnalysis style) {
        result.setGeneratedFromHistory(true);
        result.setReferencedHistoryIds(historyActivities.stream()
                .map(Activity::getId)
                .collect(Collectors.toList()));

        AiGenerateResult.HistoryAnalysis historyAnalysis = new AiGenerateResult.HistoryAnalysis();
        historyAnalysis.setStyleCharacteristics(style.getStyleCharacteristics());
        historyAnalysis.setSuccessFactors(style.getSuccessFactors());
        historyAnalysis.setImprovements(style.getImprovements());
        result.setHistoryAnalysis(historyAnalysis);

        AiGenerateResult.HistoryComparison comparison = new AiGenerateResult.HistoryComparison();
        int avgParticipants = style.getAvgParticipants();
        int predicted = result.getMaxParticipants();

        comparison.setPredictedParticipants(predicted);
        if (predicted > avgParticipants * 1.2) {
            comparison.setParticipantTrend("up");
            comparison.setParticipantAnalysis("预计参与人数高于历史平均水平");
        } else if (predicted < avgParticipants * 0.8) {
            comparison.setParticipantTrend("down");
            comparison.setParticipantAnalysis("预计参与人数低于历史平均水平");
        } else {
            comparison.setParticipantTrend("flat");
            comparison.setParticipantAnalysis("预计参与人数与历史平均水平相当");
        }
        comparison.setPredictedPopularity(4.0);
        comparison.setSimilarityScore("85%");

        result.setHistoryComparison(comparison);
    }

    /**
     * 构建活动生成系统提示词
     */
    private String buildSystemPrompt(String preferredCategory) {
        StringBuilder sb = new StringBuilder();

        sb.append("你是一个专业的校园活动策划助手，严格按照以下要求生成活动方案：\n\n");
        sb.append("【输出格式要求】\n");
        sb.append("必须返回JSON格式，不包含任何markdown标记、解释性文字：\n");
        sb.append("{\n");
        sb.append("  \"title\": \"活动标题（20字以内）\",\n");
        sb.append("  \"description\": \"活动详细描述（200字左右）\",\n");
        sb.append("  \"category\": \"活动分类（学术/文体/志愿/社团）\",\n");
        sb.append("  \"tags\": [\"标签1\", \"标签2\", \"标签3\"],\n");
        sb.append("  \"score\": 3, // 积分（3或5）\n");
        sb.append("  \"duration\": 2, // 时长（小时，1-4）\n");
        sb.append("  \"maxParticipants\": 50 // 最大参与人数（20-500）\n");
        sb.append("}\n\n");

        if (StringUtils.hasText(preferredCategory)) {
            sb.append("【偏好分类】优先生成").append(preferredCategory).append("类活动\n");
        }

        sb.append("【内容要求】\n");
        sb.append("1. 标题吸引人，符合大学生审美\n");
        sb.append("2. 描述详细具体，包含活动目的、流程、亮点\n");
        sb.append("3. 标签精准，便于搜索\n");
        sb.append("4. 积分和参与人数设置合理\n");
        sb.append("5. 内容符合校园场景，积极向上");

        return sb.toString();
    }

    /**
     * 构建聊天推荐系统提示词
     */
    private String buildChatSystemPrompt() {
        return "你是一个友好的校园活动推荐助手，按以下要求回复：\n\n" +
                "1. 理解用户需求，推荐合适的校园活动\n" +
                "2. 回复语气友好、简洁（100字以内）\n" +
                "3. 明确暗示活动类型（学术/文体/志愿/社团）\n" +
                "4. 不使用markdown格式，纯文本回复\n" +
                "\n活动类型说明：\n" +
                "- 学术：讲座、研讨会、竞赛、学习分享\n" +
                "- 文体：运动会、文艺演出、比赛、健身活动\n" +
                "- 志愿：公益服务、社区帮扶、环保活动\n" +
                "- 社团：社团招新、主题活动、兴趣交流";
    }

    /**
     * 构建聊天用户提示词
     */
    private String buildChatUserPrompt(AiChatRequest request) {
        StringBuilder prompt = new StringBuilder();

        // 历史对话
        if (request.getHistory() != null && !request.getHistory().isEmpty()) {
            prompt.append("【历史对话】\n");
            request.getHistory().forEach(msg ->
                    prompt.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n"));
            prompt.append("\n");
        }

        // 当前问题
        prompt.append("【用户需求】\n").append(request.getMessage());

        return prompt.toString();
    }

    /**
     * 从AI回复中提取活动分类
     */
    private String extractCategoryFromResponse(String response) {
        if (!StringUtils.hasText(response)) return "";

        String lower = response.toLowerCase();
        if (lower.contains("学术") || lower.contains("讲座") || lower.contains("竞赛") || lower.contains("学习")) {
            return "学术";
        } else if (lower.contains("文体") || lower.contains("比赛") || lower.contains("演出") || lower.contains("体育")) {
            return "文体";
        } else if (lower.contains("志愿") || lower.contains("公益") || lower.contains("服务") || lower.contains("环保")) {
            return "志愿";
        } else if (lower.contains("社团") || lower.contains("兴趣") || lower.contains("招新") || lower.contains("交流")) {
            return "社团";
        }

        return "";
    }

    // ==================== 核心修复：通义千问API调用 ====================
    /**
     * 调用通义千问API（兼容OpenAI接口）
     */
    private String callTongyiApi(String systemPrompt, String userPrompt) {
        // 保底提示词，防止为空
        if (!StringUtils.hasText(systemPrompt)) {
            systemPrompt = "你是专业校园活动策划助手，严格按要求返回JSON格式内容。";
        }
        if (!StringUtils.hasText(userPrompt)) {
            userPrompt = "生成一个优质的校园活动方案";
        }

        // 获取配置
        String apiKey = tongyiConfig.getApiKey();
        String model = tongyiConfig.getModel();
        String apiUrl = tongyiConfig.getApiUrl();

        // 配置校验
        if (!StringUtils.hasText(apiKey)) {
            throw new RuntimeException("通义千问API Key未配置，请检查application.yml");
        }
        log.info("通义千问调用配置 - model: {}, apiUrl: {}", model, apiUrl);

        try {
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            // 构建请求体（兼容OpenAI格式）
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("temperature", 0.7); // 随机性
            requestBody.put("top_p", 0.8);       // 采样阈值
            requestBody.put("max_tokens", 1500); // 最大生成长度
            requestBody.put("stream", false);    // 非流式返回

            // 构建messages数组（核心：必须包含role和content）
            List<Map<String, String>> messages = new ArrayList<>();

            // 系统消息
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            // 用户消息
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userPrompt);
            messages.add(userMsg);

            requestBody.put("messages", messages);

            // 发送请求
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, requestEntity, String.class);

            // 处理响应
            if (response.getStatusCode().is2xxSuccessful()) {
                return extractContentFromResponse(response.getBody());
            } else {
                throw new RuntimeException(String.format("API调用失败，状态码：%s，响应：%s",
                        response.getStatusCode(), response.getBody()));
            }

        } catch (HttpClientErrorException.BadRequest e) {
            String errorMsg = "参数错误：" + e.getResponseBodyAsString();
            log.error("通义千问API 400错误：{}", errorMsg);
            throw new RuntimeException(errorMsg, e);
        } catch (Exception e) {
            log.error("通义千问API调用异常", e);
            throw new RuntimeException("AI服务调用失败：" + e.getMessage(), e);
        }
    }

    /**
     * 解析AI响应内容
     */
    private String extractContentFromResponse(String responseBody) {
        try {
            if (!StringUtils.hasText(responseBody)) {
                throw new RuntimeException("AI返回内容为空");
            }

            // 解析JSON响应
            JsonNode root = objectMapper.readTree(responseBody);

            // 检查错误
            if (root.has("error")) {
                String errorMsg = root.path("error").path("message").asText("未知错误");
                throw new RuntimeException("AI返回错误：" + errorMsg);
            }

            // 提取生成的内容
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                return choices.get(0).path("message").path("content").asText().trim();
            } else {
                throw new RuntimeException("AI返回格式异常，无choices字段");
            }

        } catch (Exception e) {
            log.error("解析AI响应失败", e);
            throw new RuntimeException("解析AI返回结果失败：" + e.getMessage(), e);
        }
    }

    /**
     * 解析AI生成的活动JSON
     */
    private AiGenerateResult parseAiResponse(String aiResponse) {
        AiGenerateResult result = new AiGenerateResult();

        try {
            // 清理响应内容（移除可能的markdown标记）
            String cleanJson = aiResponse.replaceAll("```json", "").replaceAll("```", "").trim();

            // 解析JSON
            JsonNode json = objectMapper.readTree(cleanJson);

            // 填充结果
            result.setTitle(json.path("title").asText("未命名活动"));
            result.setDescription(json.path("description").asText("暂无描述"));
            result.setCategory(json.path("category").asText("学术"));

            // 解析标签
            List<String> tags = new ArrayList<>();
            JsonNode tagsNode = json.path("tags");
            if (tagsNode.isArray()) {
                tagsNode.forEach(tagNode -> tags.add(tagNode.asText()));
            }
            result.setTags(tags.isEmpty() ? Arrays.asList("活动", "校园") : tags);

            // 数值字段（带默认值）
            result.setScore(json.path("score").asInt(3));
            result.setDuration(json.path("duration").asInt(2));
            result.setMaxParticipants(json.path("maxParticipants").asInt(50));

            // 成功状态
            result.setStatus("success");
            result.setErrorMessage("");

        } catch (Exception e) {
            log.error("解析活动JSON失败", e);
            result.setStatus("failed");
            result.setErrorMessage("解析AI生成结果失败：" + e.getMessage());
            // 设置默认值
            result.setTitle("活动生成失败");
            result.setDescription("AI返回格式不符合要求");
            result.setCategory("学术");
            result.setTags(Arrays.asList("生成失败"));
            result.setScore(3);
            result.setDuration(2);
            result.setMaxParticipants(50);
        }

        return result;
    }
}