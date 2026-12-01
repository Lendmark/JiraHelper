package pl.piotrzelasko.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;
import pl.piotrzelasko.backend.config.JiraConfig;
import pl.piotrzelasko.backend.dto.CreateIssueRequest;
import pl.piotrzelasko.backend.dto.SearchRequest;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class JiraService {

    private final RestTemplate restTemplate;
    private final JiraConfig jiraConfig;
    private final ObjectMapper objectMapper;
    @Value("${project.name}")
    private final String projectName;

    public String searchIssue(SearchRequest request) {
        log.info("Search query : " + request.toString());
        int limit = 20;

        String url = jiraConfig.getBaseUrl() + "/issue/picker?query=" + UriUtils.encode(request.getValue(), StandardCharsets.UTF_8) + "&maxResults=" + limit;

        HttpEntity<Void> entity = new HttpEntity<>(jiraConfig.auth());
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);

        List<Map<String, Object>> sections = (List<Map<String, Object>>) response.getBody().get("sections");
        if (sections == null || sections.isEmpty()) {
            return "{\"issues\":[]}";
        }

        List<Map<String, Object>> issues = (List<Map<String, Object>>) sections.get(0).get("issues");
        if (issues == null) {
            return "{\"issues\":[]}";
        }

        List<Map<String, Object>> filtered = issues.stream()
                .filter(issue -> filterIssue(issue, request.getType(), request.getValue()))
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("issues", filtered);

        try {
            return new ObjectMapper().writeValueAsString(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private boolean filterIssue(Map<String, Object> issue, String type, String value) {
        String summary = (String) issue.get("summary");
        if (summary == null) return false;

        String lower = summary.toLowerCase();
        String val = value.toLowerCase();

        return switch (type) {
            case "summary" -> lower.contains(val);
            case "label" -> lower.contains(val);
            case "assignee" -> lower.contains(val);
            case "sprint" -> lower.contains(val);
            default -> throw new IllegalStateException("Unexpected value: " + type);
        };
    }

    public String createIssue(CreateIssueRequest request) {
        List<String> labels = request.getLabels();

        if (labels == null || labels.isEmpty() || labels.size() == 1) {
            return createSimpleIssue(request);
        }

        return createManyIssue(request);
    }

    private String sendCreate(Map<String, Object> fieldsMap) {
        String url = jiraConfig.getBaseUrl() + "/issue";

        Map<String, Object> body = Map.of("fields", fieldsMap);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, jiraConfig.auth());

        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
        log.info("Jira response: {}", response.getBody());

        return (String) response.getBody().get("key");
    }

    private String createSimpleIssue(CreateIssueRequest request) {
        Map<String, Object> fieldsMap = buildFieldMap(request);

        Map<String, Object> issueType = new HashMap<>();
        issueType.put("name", request.getIssuetype());
        fieldsMap.put("issuetype", issueType);

        if (request.getLabels() != null && !request.getLabels().isEmpty()) {
            fieldsMap.put("labels", request.getLabels());
        }
        log.info("📦 SIMPLE issue fields: {}", fieldsMap);

        return sendCreate(fieldsMap);
    }

    private String createManyIssue(CreateIssueRequest request) {
        Map<String, Object> mainTaskMap = buildFieldMap(request);
        List<String> labels = request.getLabels();

        Map<String, Object> issueType = new HashMap<>();
        issueType.put("name", request.getIssuetype());
        mainTaskMap.put("issuetype", issueType);
        String mainIssue = sendCreate(mainTaskMap);

        for (String label : labels) {
            Map<String, Object> subTaskMap = buildFieldMap(request);
            subTaskMap.put("summary", "[" + label + "] " + request.getSummary());

            Map<String, Object> subTaskType = new HashMap<>();
            subTaskType.put("name", "Subtask");
            subTaskMap.put("issuetype", subTaskType);

            Map<String, Object> parentTask = new HashMap<>();
            parentTask.put("key", mainIssue);
            subTaskMap.put("parent", parentTask);

            subTaskMap.put("labels", List.of(label));

            log.info("📦 SUBTASK fields for label {}: {}", label, subTaskMap);

            sendCreate(subTaskMap);
        }

        return mainIssue;
    }

    private Map<String, Object> buildFieldMap(CreateIssueRequest request) {
        Map<String, Object> fieldMap = new HashMap<>();
        fieldMap.put("summary", request.getSummary());
        fieldMap.put("description", buildDesc(request.getDescription()));

        Map<String, Object> projectMap = new HashMap<>();
        projectMap.put("key", projectName);
        fieldMap.put("project", projectMap);

        Map<String, Object> priorityMap = new HashMap<>();
        priorityMap.put("name", request.getPriority());
        fieldMap.put("priority", priorityMap);

        if (request.getAssignee() != null && !request.getAssignee().isEmpty()) {
            Map<String, Object> assigneeMap = new HashMap<>();
            String accountId = request.getAssignee().contains("@") ? findAccountIdByEmail(request.getAssignee()) : request.getAssignee();
            assigneeMap.put("accountId", accountId);
            fieldMap.put("assignee", assigneeMap);
        }

        if (request.getParentKey() != null && !request.getParentKey().isEmpty()) {
            Map<String, Object> parentMap = new HashMap<>();
            parentMap.put("key", request.getParentKey());
            fieldMap.put("parent", parentMap);
        }

        if (request.getStoryPoint() != null) {
            fieldMap.put("customfield_10016", request.getStoryPoint());
        }

        return fieldMap;
    }

    private ObjectNode buildDesc(String str) {
        ObjectNode text = objectMapper.createObjectNode();
        text.put("type", "text");
        text.put("text", str);

        ObjectNode paragraph = objectMapper.createObjectNode();
        paragraph.put("type", "paragraph");
        paragraph.set("content", objectMapper.createArrayNode().add(text));

        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", "doc");
        node.put("version", 1);
        node.set("content", objectMapper.createArrayNode().add(paragraph));

        return node;
    }


    public String findAccountIdByEmail(String email) {
        try {
            String url = jiraConfig.getBaseUrl() + "/user/search?query=" + email;

            HttpEntity<Void> entity = new HttpEntity<>(jiraConfig.auth());
            ResponseEntity<List> response = restTemplate.exchange(url, HttpMethod.GET, entity, List.class);

            if (response.getBody().isEmpty()) {
                return null;
            }

            Map user = (Map) response.getBody().get(0);
            return (String) user.get("accountId");

        } catch (Exception e) {
            log.error("Error fetching accountId for email {}", email, e);
            return null;
        }
    }

    public void deleteIssues(List<String> ids) {
        List<String> issueIds = disJoinIds(ids);
        for(String issueId : issueIds){
            deleteSingleIssue(issueId);
        }
        log.info("Issue deleted: {}", issueIds);
    }

    private void deleteSingleIssue(String id) {
        String url = jiraConfig.getBaseUrl() + "/issue/" + id;
        HttpEntity<Void> entity = new HttpEntity<>(jiraConfig.auth());
        restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }

    private List<String> disJoinIds(List<String> str) {
        List<String> list = new ArrayList<>();

        for (String id : str) {
            id = id.trim();

            if (id.contains("->")) {
                String[] range = id.split("->");
                String start = range[0];
                String prefix = start.split("-")[0];
                int startNum = Integer.parseInt(start.split("-")[1]);
                int endNum = Integer.parseInt(range[1]);

                for (int i = startNum; i <= endNum; i++) {
                    list.add(prefix + "-" + i);
                }
            } else {
                list.add(id);
            }
        }
        return list;
    }

    public void closeIssues(List<String> ids) {
        List<String> expanded = disJoinIds(ids);

        for (String issueId : expanded) {
            transitionToClosed(issueId);
        }

        log.info("Closed issues: {}", expanded);
    }

    private void transitionToClosed(String issueId) {
        String url = jiraConfig.getBaseUrl() + "/issue/" + issueId + "/transitions";

        HttpEntity<Void> entity = new HttpEntity<>(jiraConfig.auth());
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);

        List<Map<String, Object>> transitions = (List<Map<String, Object>>) response.getBody().get("transitions");

        String transitionId = transitions.stream()
                .filter(t -> {
                    String name = ((String) t.get("name")).toLowerCase();
                    return name.contains("done") || name.contains("close");
                })
                .map(t -> (String) t.get("id"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No CLOSE transition found for " + issueId));

        Map<String, Object> body = Map.of("transition", Map.of("id", transitionId));
        HttpEntity<Map<String, Object>> transitionEntity = new HttpEntity<>(body, jiraConfig.auth());

        restTemplate.postForEntity(url, transitionEntity, String.class);
    }
}

