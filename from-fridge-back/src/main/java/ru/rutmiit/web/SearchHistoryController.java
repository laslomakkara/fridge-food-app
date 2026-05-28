package ru.rutmiit.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rutmiit.dto.SearchHistoryDto;
import ru.rutmiit.services.SearchHistoryService;

import java.security.Principal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/search-history")
public class SearchHistoryController {

    private final SearchHistoryService searchHistoryService;

    public SearchHistoryController(SearchHistoryService searchHistoryService) {
        this.searchHistoryService = searchHistoryService;
    }

    // Получить историю поиска текущего пользователя
    @GetMapping
    public ResponseEntity<List<SearchHistoryDto>> getHistory(Principal principal) {
        return ResponseEntity.ok(searchHistoryService.getHistory(principal.getName()));
    }

    // Очистить историю поиска
    @DeleteMapping
    public ResponseEntity<?> clearHistory(Principal principal) {
        searchHistoryService.clearHistory(principal.getName());
        return ResponseEntity.noContent().build();
    }
}