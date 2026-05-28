package ru.rutmiit.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.dto.SearchHistoryDto;
import ru.rutmiit.models.entities.SearchHistory;
import ru.rutmiit.models.entities.User;
import ru.rutmiit.repositories.SearchHistoryRepository;
import ru.rutmiit.repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SearchHistoryServiceImpl implements SearchHistoryService {

    private final SearchHistoryRepository searchHistoryRepository;
    private final UserRepository userRepository;

    public SearchHistoryServiceImpl(SearchHistoryRepository searchHistoryRepository,
                                    UserRepository userRepository) {
        this.searchHistoryRepository = searchHistoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<SearchHistoryDto> getHistory(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return searchHistoryRepository.findByUserIdOrderBySearchedAtDesc(user.getId()).stream()
                .map(h -> {
                    SearchHistoryDto dto = new SearchHistoryDto();
                    dto.setId(h.getId());
                    dto.setQuery(h.getQuery());
                    dto.setSearchedAt(h.getSearchedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void saveSearch(String email, String query) {
        User user = userRepository.findByEmail(email).orElseThrow();
        SearchHistory history = new SearchHistory();
        history.setUser(user);
        history.setQuery(query);
        history.setSearchedAt(LocalDateTime.now());
        searchHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public void clearHistory(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        searchHistoryRepository.findByUserIdOrderBySearchedAtDesc(user.getId())
                .forEach(searchHistoryRepository::delete);
    }
}