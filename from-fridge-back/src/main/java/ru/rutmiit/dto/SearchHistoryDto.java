package ru.rutmiit.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SearchHistoryDto {
    private Long id;
    private String query;
    private LocalDateTime searchedAt;
}