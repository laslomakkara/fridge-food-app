package ru.rutmiit.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rutmiit.models.entities.UserIngredient;

import java.util.List;

@Repository
public interface UserIngredientRepository extends JpaRepository<UserIngredient, Long> {
    List<UserIngredient> findByUserId(Long userId);
    boolean existsByUserIdAndIngredientId(Long userId, Long ingredientId);
    void deleteByUserIdAndIngredientId(Long userId, Long ingredientId);
}