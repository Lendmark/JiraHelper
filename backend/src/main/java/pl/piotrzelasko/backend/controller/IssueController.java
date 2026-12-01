package pl.piotrzelasko.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.piotrzelasko.backend.dto.CreateIssueRequest;
import pl.piotrzelasko.backend.dto.CloseDeleteRequest;
import pl.piotrzelasko.backend.dto.SearchRequest;
import pl.piotrzelasko.backend.service.JiraService;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class IssueController {

    private final JiraService jiraService;

    @PostMapping("/search")
    public ResponseEntity<String> search(@RequestBody SearchRequest request) {
        return ResponseEntity.ok(jiraService.searchIssue(request));
    }

    @PostMapping("")
    public ResponseEntity<String> create(@Valid @RequestBody CreateIssueRequest request) {
        return ResponseEntity.ok(jiraService.createIssue(request));
    }

    @PostMapping("/delete")
    public ResponseEntity<String> delete(@RequestBody CloseDeleteRequest request) {
        jiraService.deleteIssues(request.getIssues());
        return ResponseEntity.ok("Issue deleted");
    }

    @PostMapping("/close")
    public ResponseEntity<String> close(@RequestBody CloseDeleteRequest request) {
        jiraService.closeIssues(request.getIssues());
        return ResponseEntity.ok("Issues closed");
    }
}

