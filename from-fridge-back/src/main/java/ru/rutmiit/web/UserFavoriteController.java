package ru.rutmiit.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rutmiit.dto.FavoriteDto;
import ru.rutmiit.services.UserFavoriteService;

import java.security.Principal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/favorites")
public class UserFavoriteController {

    private final UserFavoriteService favoriteService;

    public UserFavoriteController(UserFavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // Получить список избранного текущего пользователя
    @GetMapping
    public ResponseEntity<List<FavoriteDto>> getFavorites(Principal principal) {
        return ResponseEntity.ok(favoriteService.getFavorites(principal.getName()));
    }

    // Добавить рецепт в избранное
    @PostMapping("/{recipeId}")
    public ResponseEntity<?> addFavorite(@PathVariable Long recipeId, Principal principal) {
        favoriteService.addFavorite(principal.getName(), recipeId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Удалить рецепт из избранного
    @DeleteMapping("/{recipeId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long recipeId, Principal principal) {
        favoriteService.removeFavorite(principal.getName(), recipeId);
        return ResponseEntity.noContent().build();
    }
}