package pl.piotrzelasko.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateIssueRequest {
    @NotBlank(message = "Summary is required")
    public String summary;
    public String description;
    public String priority;
    public String assignee;
    public List<String> labels;
    @NotBlank(message = "Issue type is required")
    public String issuetype;
    public String parentKey;
    public Integer storyPoint;
}
