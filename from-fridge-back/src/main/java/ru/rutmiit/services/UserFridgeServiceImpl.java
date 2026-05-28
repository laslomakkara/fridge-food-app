package ru.rutmiit.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.dto.FridgeItemDto;
import ru.rutmiit.dto.MatchedRecipeDto;
import ru.rutmiit.dto.RecipeMatchDto;
import ru.rutmiit.models.entities.*;
import ru.rutmiit.repositories.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserFridgeServiceImpl implements UserFridgeService {

    private final UserIngredientRepository userIngredientRepository;
    private final UserRepository userRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;

    public UserFridgeServiceImpl(UserIngredientRepository userIngredientRepository,
                                 UserRepository userRepository,
                                 IngredientRepository ingredientRepository,
                                 RecipeRepository recipeRepository) {
        this.userIngredientRepository = userIngredientRepository;
        this.userRepository = userRepository;
        this.ingredientRepository = ingredientRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override
    public List<FridgeItemDto> getFridge(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return userIngredientRepository.findByUserId(user.getId()).stream()
                .map(ui -> {
                    FridgeItemDto dto = new FridgeItemDto();
                    dto.setIngredientId(ui.getIngredient().getId());
                    dto.setIngredientName(ui.getIngredient().getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addToFridge(String email, Long ingredientId) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Ingredient ingredient = ingredientRepository.findById(ingredientId).orElseThrow();

        if (!userIngredientRepository.existsByUserIdAndIngredientId(user.getId(), ingredientId)) {
            UserIngredient ui = new UserIngredient();
            ui.setUser(user);
            ui.setIngredient(ingredient);
            ui.setAddedAt(LocalDateTime.now());
            userIngredientRepository.save(ui);
        }
    }

    @Override
    @Transactional
    public void removeFromFridge(String email, Long ingredientId) {
        User user = userRepository.findByEmail(email).orElseThrow();
        userIngredientRepository.deleteByUserIdAndIngredientId(user.getId(), ingredientId);
    }

    public RecipeMatchDto matchRecipes(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();

        Set<Long> fridgeIds = userIngredientRepository.findByUserId(user.getId()).stream()
                .map(ui -> ui.getIngredient().getId())
                .collect(Collectors.toSet());

        List<MatchedRecipeDto> canCookNow = new ArrayList<>();
        List<MatchedRecipeDto> needToBuy = new ArrayList<>();

        List<Recipe> recipes = recipeRepository.findAll();  // ← было findNotArchived()

        for (Recipe recipe : recipes) {
            List<RecipeIngredient> required = recipe.getRecipeIngredients();
            if (required.isEmpty()) continue;

            List<String> missing = required.stream()
                    .filter(ri -> !fridgeIds.contains(ri.getIngredient().getId()))
                    .map(ri -> ri.getIngredient().getName())
                    .collect(Collectors.toList());

            int totalRequired = required.size();
            int matched = totalRequired - missing.size();
            int percent = (int) Math.round((double) matched / totalRequired * 100);

            MatchedRecipeDto dto = new MatchedRecipeDto();
            dto.setId(recipe.getId());
            dto.setTitle(recipe.getTitle());
            dto.setCountry(recipe.getCountry());          // ← было setCuisine
            dto.setCategory(recipe.getCategory());        // ← новое поле
            dto.setImageUrl("/img/" + recipe.getId() + ".jpg");
            dto.setMatchPercent(percent);
            dto.setMissingIngredients(missing);

            if (missing.isEmpty()) {
                canCookNow.add(dto);
            } else {
                needToBuy.add(dto);
            }
        }

        needToBuy.sort((a, b) -> b.getMatchPercent() - a.getMatchPercent());

        RecipeMatchDto result = new RecipeMatchDto();
        result.setCanCookNow(canCookNow);
        result.setNeedToBuy(needToBuy);
        return result;
    }
}