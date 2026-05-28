package ru.rutmiit.services;

import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.dto.AddRecipeDto;
import ru.rutmiit.dto.IngredientWithQuantityDto;
import ru.rutmiit.dto.ShowDetailedRecipeInfoDto;
import ru.rutmiit.dto.ShowRecipeInfoDto;
import ru.rutmiit.models.entities.Ingredient;
import ru.rutmiit.models.entities.Recipe;
import ru.rutmiit.models.entities.RecipeIngredient;
import ru.rutmiit.repositories.IngredientRepository;
import ru.rutmiit.repositories.RecipeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final SearchHistoryService searchHistoryService;
    private final ModelMapper mapper;

    public RecipeServiceImpl(RecipeRepository recipeRepository,
                             IngredientRepository ingredientRepository,
                             SearchHistoryService searchHistoryService,
                             ModelMapper mapper) {
        this.recipeRepository = recipeRepository;
        this.ingredientRepository = ingredientRepository;
        this.searchHistoryService = searchHistoryService;
        this.mapper = mapper;
    }

    private String imageUrlFor(Long id) {
        return "/img/" + id + ".jpg";
    }

    @Override
    @Transactional
    public void addRecipe(AddRecipeDto dto) {
        Recipe recipe = new Recipe();
        recipe.setTitle(dto.getTitle());
        recipe.setCategory(dto.getCategory());
        recipe.setCountry(dto.getCountry());
        recipe.setInstructions(dto.getInstructions());

        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
        if (dto.getIngredientsWithQuantity() != null) {
            for (String ingStr : dto.getIngredientsWithQuantity()) {
                String[] parts = ingStr.split(",", 2);
                String ingredientName = parts[0].trim();
                String quantity = parts.length > 1 ? parts[1].trim() : null;

                Ingredient ingredient = ingredientRepository.findByName(ingredientName).orElse(null);
                if (ingredient == null) {
                    ingredient = new Ingredient();
                    ingredient.setName(ingredientName);
                    ingredient = ingredientRepository.save(ingredient);
                }

                RecipeIngredient ri = new RecipeIngredient();
                ri.setRecipe(recipe);
                ri.setIngredient(ingredient);
                ri.setQuantity(quantity);
                recipeIngredients.add(ri);
            }
        }
        recipe.setRecipeIngredients(recipeIngredients);
        recipeRepository.save(recipe);
    }

    @Override
    public List<ShowRecipeInfoDto> getAllRecipes() {
        return recipeRepository.findAll().stream()
                .map(this::toShowDto)
                .collect(Collectors.toList());
    }

    @Override
    public ShowDetailedRecipeInfoDto getRecipeDetails(String title) {
        Recipe recipe = recipeRepository.findByTitle(title).orElse(null);
        if (recipe == null) return null;

        ShowDetailedRecipeInfoDto details = new ShowDetailedRecipeInfoDto();
        details.setId(recipe.getId());
        details.setTitle(recipe.getTitle());
        details.setCategory(recipe.getCategory());
        details.setCountry(recipe.getCountry());
        details.setInstructions(recipe.getInstructions());
        details.setImageUrl(imageUrlFor(recipe.getId()));

        List<IngredientWithQuantityDto> ingredients = recipe.getRecipeIngredients().stream()
                .map(ri -> {
                    IngredientWithQuantityDto d = new IngredientWithQuantityDto();
                    d.setName(ri.getIngredient().getName());
                    d.setQuantity(ri.getQuantity());
                    return d;
                })
                .collect(Collectors.toList());
        details.setIngredients(ingredients);
        return details;
    }

    @Override
    @Transactional
    public void deleteRecipe(String title) {
        recipeRepository.findByTitle(title).ifPresent(recipeRepository::delete);
    }

    @Override
    public List<ShowRecipeInfoDto> searchRecipes(String query, String email) {
        if (email != null) {
            searchHistoryService.saveSearch(email, query);
        }
        return recipeRepository.searchByTitle(query).stream()
                .map(this::toShowDto)
                .collect(Collectors.toList());
    }

    private ShowRecipeInfoDto toShowDto(Recipe recipe) {
        ShowRecipeInfoDto dto = new ShowRecipeInfoDto();
        dto.setId(recipe.getId());
        dto.setTitle(recipe.getTitle());
        dto.setCategory(recipe.getCategory());
        dto.setCountry(recipe.getCountry());
        dto.setCreatedAt(recipe.getCreatedAt());
        dto.setImageUrl(imageUrlFor(recipe.getId()));
        return dto;
    }
}