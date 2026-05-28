// IngredientServiceImpl.java
package ru.rutmiit.services;

import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rutmiit.dto.IngredientDto;
import ru.rutmiit.models.entities.Ingredient;
import ru.rutmiit.repositories.IngredientRepository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;
    private final ModelMapper mapper;

    public IngredientServiceImpl(IngredientRepository ingredientRepository, ModelMapper mapper) {
        this.ingredientRepository = ingredientRepository;
        this.mapper = mapper;
        log.info("IngredientServiceImpl инициализирован");
    }

    @Override
    public List<IngredientDto> getAllIngredients() {
        log.debug("Получение всех ингредиентов");
        List<IngredientDto> ingredients = ingredientRepository.findAll().stream()
                .map(ingredient -> mapper.map(ingredient, IngredientDto.class))
                .collect(Collectors.toList());
        log.debug("Найдено ингредиентов: {}", ingredients.size());
        return ingredients;
    }

    @Override
    @Transactional
    public void addIngredient(String name) {
        log.debug("Добавление ингредиента: {}", name);
        if (!ingredientRepository.existsByName(name)) {
            Ingredient ingredient = new Ingredient();
            ingredient.setName(name);
            ingredientRepository.save(ingredient);
            log.info("Ингредиент добавлен: {}", name);
        }
    }

    @Override
    @Transactional
    public void deleteIngredient(String name) {
        log.debug("Удаление ингредиента: {}", name);
        ingredientRepository.findByName(name).ifPresent(ingredientRepository::delete);
        log.info("Ингредиент удален: {}", name);
    }
}