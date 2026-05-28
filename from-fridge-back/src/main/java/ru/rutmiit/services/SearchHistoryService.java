package ru.rutmiit.services;

import ru.rutmiit.dto.SearchHistoryDto;

import java.util.List;

public interface SearchHistoryService {
    List<SearchHistoryDto> getHistory(String email);
    void saveSearch(String email, String query);
    void clearHistory(String email);
}