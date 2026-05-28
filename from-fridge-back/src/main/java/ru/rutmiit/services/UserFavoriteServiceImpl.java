package ru.rutmiit.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.dto.FavoriteDto;
import ru.rutmiit.models.entities.Recipe;
import ru.rutmiit.models.entities.User;
import ru.rutmiit.models.entities.UserFavorite;
import ru.rutmiit.repositories.RecipeRepository;
import ru.rutmiit.repositories.UserFavoriteRepository;
import ru.rutmiit.repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserFavoriteServiceImpl implements UserFavoriteService {

    private final UserFavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;

    public UserFavoriteServiceImpl(UserFavoriteRepository favoriteRepository,
                                   UserRepository userRepository,
                                   RecipeRepository recipeRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override
    public List<FavoriteDto> getFavorites(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return favoriteRepository.findByUserId(user.getId()).stream()
                .map(f -> {
                    FavoriteDto dto = new FavoriteDto();
                    dto.setId(f.getId());
                    dto.setRecipeId(f.getRecipe().getId());
                    dto.setRecipeTitle(f.getRecipe().getTitle());
                    dto.setAddedAt(f.getAddedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addFavorite(String email, Long recipeId) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow();

        if (!favoriteRepository.existsByUserIdAndRecipeId(user.getId(), recipeId)) {
            UserFavorite favorite = new UserFavorite();
            favorite.setUser(user);
            favorite.setRecipe(recipe);
            favorite.setAddedAt(LocalDateTime.now());
            favoriteRepository.save(favorite);
        }
    }

    @Override
    @Transactional
    public void removeFavorite(String email, Long recipeId) {
        User user = userRepository.findByEmail(email).orElseThrow();
        favoriteRepository.deleteByUserIdAndRecipeId(user.getId(), recipeId);
    }
}