package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.SystemIssue;
import com.mch.health.repository.SystemIssueRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SystemIssueService {

    private final SystemIssueRepository systemIssueRepository;

    public PageResponse<SystemIssue> searchIssues(String keyword, Integer status, String category, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return PageResponse.from(systemIssueRepository.searchIssues(keyword, status, category, pageable));
    }

    public SystemIssue getIssue(Long id) {
        return systemIssueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("故障反馈不存在"));
    }

    @Transactional
    public SystemIssue handleIssue(Long id, Long handlerId, SystemIssue handleInfo) {
        SystemIssue issue = getIssue(id);
        issue.setStatus(handleInfo.getStatus() == null ? 2 : handleInfo.getStatus());
        issue.setHandleResult(handleInfo.getHandleResult());
        issue.setHandlerId(handlerId);
        issue.setHandleTime(LocalDateTime.now());
        return systemIssueRepository.save(issue);
    }

    @Transactional
    public SystemIssue recordException(String category, Throwable throwable, HttpServletRequest request, Long userId) {
        SystemIssue issue = new SystemIssue();
        issue.setCategory(category);
        issue.setSeverity(throwable instanceof RuntimeException ? "普通" : "严重");
        issue.setTitle(resolveTitle(throwable));
        issue.setDetail(throwable.getMessage());
        issue.setStackTrace(limitStackTrace(throwable));
        issue.setExceptionType(throwable.getClass().getName());
        issue.setUserId(userId);
        if (request != null) {
            issue.setRequestUri(request.getRequestURI());
            issue.setRequestMethod(request.getMethod());
        }
        return systemIssueRepository.save(issue);
    }

    private String resolveTitle(Throwable throwable) {
        String message = throwable.getMessage();
        if (message == null || message.isBlank()) {
            message = throwable.getClass().getSimpleName();
        }
        return message.length() > 120 ? message.substring(0, 120) : message;
    }

    private String limitStackTrace(Throwable throwable) {
        StringWriter stringWriter = new StringWriter();
        throwable.printStackTrace(new PrintWriter(stringWriter));
        String trace = stringWriter.toString();
        return trace.length() > 4000 ? trace.substring(0, 4000) : trace;
    }
}
