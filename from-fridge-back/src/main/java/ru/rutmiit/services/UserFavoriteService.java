package ru.rutmiit.services;

import ru.rutmiit.dto.FavoriteDto;

import java.util.List;

public interface UserFavoriteService {
    List<FavoriteDto> getFavorites(String email);
    void addFavorite(String email, Long recipeId);
    void removeFavorite(String email, Long recipeId);
}