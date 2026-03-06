package com.coveros.training.flavorhub.service;

import com.coveros.training.flavorhub.model.Recipe;
import com.coveros.training.flavorhub.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive test class for RecipeService
 * Tests all public methods including happy path, error cases, and boundary conditions
 */
@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {
    
    @Mock
    private RecipeRepository recipeRepository;
    
    @InjectMocks
    private RecipeService recipeService;
    
    private Recipe testRecipe1;
    private Recipe testRecipe2;
    private Recipe testRecipe3;
    
    @BeforeEach
    void setUp() {
        testRecipe1 = new Recipe();
        testRecipe1.setId(1L);
        testRecipe1.setName("Pasta Carbonara");
        testRecipe1.setDescription("Classic Italian pasta dish");
        testRecipe1.setPrepTime(10);
        testRecipe1.setCookTime(15);
        testRecipe1.setServings(4);
        testRecipe1.setDifficultyLevel("Easy");
        testRecipe1.setCuisineType("Italian");
        
        testRecipe2 = new Recipe();
        testRecipe2.setId(2L);
        testRecipe2.setName("Chicken Tikka Masala");
        testRecipe2.setDescription("Spicy Indian curry");
        testRecipe2.setPrepTime(20);
        testRecipe2.setCookTime(30);
        testRecipe2.setServings(6);
        testRecipe2.setDifficultyLevel("Medium");
        testRecipe2.setCuisineType("Indian");
        
        testRecipe3 = new Recipe();
        testRecipe3.setId(3L);
        testRecipe3.setName("Beef Wellington");
        testRecipe3.setDescription("Elegant British dish");
        testRecipe3.setPrepTime(45);
        testRecipe3.setCookTime(60);
        testRecipe3.setServings(8);
        testRecipe3.setDifficultyLevel("Hard");
        testRecipe3.setCuisineType("British");
    }
    
    // ==================== getAllRecipes Tests ====================
    
    @Test
    void testGetAllRecipes_WhenRecipesExist_ThenReturnsAllRecipes() {
        // Arrange
        List<Recipe> mockRecipes = Arrays.asList(testRecipe1, testRecipe2, testRecipe3);
        when(recipeRepository.findAll()).thenReturn(mockRecipes);
        
        // Act
        List<Recipe> result = recipeService.getAllRecipes();
        
        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Pasta Carbonara", result.get(0).getName());
        assertEquals("Chicken Tikka Masala", result.get(1).getName());
        assertEquals("Beef Wellington", result.get(2).getName());
        verify(recipeRepository).findAll();
    }
    
    @Test
    void testGetAllRecipes_WhenNoRecipesExist_ThenReturnsEmptyList() {
        // Arrange
        when(recipeRepository.findAll()).thenReturn(Collections.emptyList());
        
        // Act
        List<Recipe> result = recipeService.getAllRecipes();
        
        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(recipeRepository).findAll();
    }
    
    // ==================== getRecipeById Tests ====================
    
    @Test
    void testGetRecipeById_WhenRecipeExists_ThenReturnsRecipe() {
        // Arrange
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(testRecipe1));
        
        // Act
        Optional<Recipe> result = recipeService.getRecipeById(1L);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals("Pasta Carbonara", result.get().getName());
        assertEquals("Italian", result.get().getCuisineType());
        verify(recipeRepository).findById(1L);
    }
    
    @Test
    void testGetRecipeById_WhenRecipeDoesNotExist_ThenReturnsEmpty() {
        // Arrange
        when(recipeRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act
        Optional<Recipe> result = recipeService.getRecipeById(999L);
        
        // Assert
        assertFalse(result.isPresent());
        verify(recipeRepository).findById(999L);
    }
    
    // ==================== getRecipesByDifficulty Tests ====================
    
    @Test
    void testGetRecipesByDifficulty_WhenDifficultyMatches_ThenReturnsMatchingRecipes() {
        // Arrange
        List<Recipe> easyRecipes = Collections.singletonList(testRecipe1);
        when(recipeRepository.findByDifficultyLevel("Easy")).thenReturn(easyRecipes);
        
        // Act
        List<Recipe> result = recipeService.getRecipesByDifficulty("Easy");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Easy", result.get(0).getDifficultyLevel());
        verify(recipeRepository).findByDifficultyLevel("Easy");
    }
    
    @Test
    void testGetRecipesByDifficulty_WhenNoDifficultyMatches_ThenReturnsEmptyList() {
        // Arrange
        when(recipeRepository.findByDifficultyLevel("Impossible")).thenReturn(Collections.emptyList());
        
        // Act
        List<Recipe> result = recipeService.getRecipesByDifficulty("Impossible");
        
        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(recipeRepository).findByDifficultyLevel("Impossible");
    }
    
    @Test
    void testGetRecipesByDifficulty_WhenMultipleRecipesMatch_ThenReturnsAllMatching() {
        // Arrange
        Recipe anotherMediumRecipe = new Recipe();
        anotherMediumRecipe.setId(4L);
        anotherMediumRecipe.setName("Pad Thai");
        anotherMediumRecipe.setDifficultyLevel("Medium");
        
        List<Recipe> mediumRecipes = Arrays.asList(testRecipe2, anotherMediumRecipe);
        when(recipeRepository.findByDifficultyLevel("Medium")).thenReturn(mediumRecipes);
        
        // Act
        List<Recipe> result = recipeService.getRecipesByDifficulty("Medium");
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> "Medium".equals(r.getDifficultyLevel())));
        verify(recipeRepository).findByDifficultyLevel("Medium");
    }
    
    // ==================== getRecipesByCuisine Tests ====================
    
    @Test
    void testGetRecipesByCuisine_WhenCuisineMatches_ThenReturnsMatchingRecipes() {
        // Arrange
        List<Recipe> italianRecipes = Collections.singletonList(testRecipe1);
        when(recipeRepository.findByCuisineType("Italian")).thenReturn(italianRecipes);
        
        // Act
        List<Recipe> result = recipeService.getRecipesByCuisine("Italian");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Italian", result.get(0).getCuisineType());
        verify(recipeRepository).findByCuisineType("Italian");
    }
    
    @Test
    void testGetRecipesByCuisine_WhenNoCuisineMatches_ThenReturnsEmptyList() {
        // Arrange
        when(recipeRepository.findByCuisineType("French")).thenReturn(Collections.emptyList());
        
        // Act
        List<Recipe> result = recipeService.getRecipesByCuisine("French");
        
        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(recipeRepository).findByCuisineType("French");
    }
    
    // ==================== searchRecipes Tests ====================
    
    @Test
    void testSearchRecipes_WhenSearchTermMatchesName_ThenReturnsMatchingRecipes() {
        // Arrange
        List<Recipe> searchResults = Collections.singletonList(testRecipe1);
        when(recipeRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "Pasta", "Pasta", "Pasta")).thenReturn(searchResults);
        
        // Act
        List<Recipe> result = recipeService.searchRecipes("Pasta");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getName().contains("Pasta"));
        verify(recipeRepository).findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "Pasta", "Pasta", "Pasta");
    }
    
    @Test
    void testSearchRecipes_WhenSearchTermMatchesCuisine_ThenReturnsMatchingRecipes() {
        // Arrange
        List<Recipe> searchResults = Collections.singletonList(testRecipe2);
        when(recipeRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "Indian", "Indian", "Indian")).thenReturn(searchResults);
        
        // Act
        List<Recipe> result = recipeService.searchRecipes("Indian");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Indian", result.get(0).getCuisineType());
        verify(recipeRepository).findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "Indian", "Indian", "Indian");
    }
    
    @Test
    void testSearchRecipes_WhenSearchTermMatchesDescription_ThenReturnsMatchingRecipes() {
        // Arrange
        List<Recipe> searchResults = Collections.singletonList(testRecipe3);
        when(recipeRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "Elegant", "Elegant", "Elegant")).thenReturn(searchResults);
        
        // Act
        List<Recipe> result = recipeService.searchRecipes("Elegant");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getDescription().contains("Elegant"));
        verify(recipeRepository).findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "Elegant", "Elegant", "Elegant");
    }
    
    @Test
    void testSearchRecipes_WhenNoMatches_ThenReturnsEmptyList() {
        // Arrange
        when(recipeRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "NonExistent", "NonExistent", "NonExistent")).thenReturn(Collections.emptyList());
        
        // Act
        List<Recipe> result = recipeService.searchRecipes("NonExistent");
        
        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(recipeRepository).findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "NonExistent", "NonExistent", "NonExistent");
    }
    
    @Test
    void testSearchRecipes_WhenSearchTermIsEmpty_ThenCallsRepository() {
        // Arrange
        when(recipeRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "", "", "")).thenReturn(Collections.emptyList());
        
        // Act
        List<Recipe> result = recipeService.searchRecipes("");
        
        // Assert
        assertNotNull(result);
        verify(recipeRepository).findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            "", "", "");
    }
    
    // ==================== saveRecipe Tests ====================
    
    @Test
    void testSaveRecipe_WhenNewRecipe_ThenSavesAndReturnsRecipe() {
        // Arrange
        Recipe newRecipe = new Recipe();
        newRecipe.setName("Tacos");
        newRecipe.setDescription("Mexican tacos");
        newRecipe.setDifficultyLevel("Easy");
        newRecipe.setCuisineType("Mexican");
        
        Recipe savedRecipe = new Recipe();
        savedRecipe.setId(4L);
        savedRecipe.setName("Tacos");
        savedRecipe.setDescription("Mexican tacos");
        savedRecipe.setDifficultyLevel("Easy");
        savedRecipe.setCuisineType("Mexican");
        
        when(recipeRepository.save(newRecipe)).thenReturn(savedRecipe);
        
        // Act
        Recipe result = recipeService.saveRecipe(newRecipe);
        
        // Assert
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Tacos", result.getName());
        verify(recipeRepository).save(newRecipe);
    }
    
    @Test
    void testSaveRecipe_WhenUpdatingExistingRecipe_ThenUpdatesAndReturnsRecipe() {
        // Arrange
        testRecipe1.setDescription("Updated description");
        when(recipeRepository.save(testRecipe1)).thenReturn(testRecipe1);
        
        // Act
        Recipe result = recipeService.saveRecipe(testRecipe1);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Updated description", result.getDescription());
        verify(recipeRepository).save(testRecipe1);
    }
    
    // ==================== deleteRecipe Tests ====================
    
    @Test
    void testDeleteRecipe_WhenRecipeExists_ThenDeletesRecipe() {
        // Arrange
        doNothing().when(recipeRepository).deleteById(1L);
        
        // Act
        recipeService.deleteRecipe(1L);
        
        // Assert
        verify(recipeRepository).deleteById(1L);
    }
    
    @Test
    void testDeleteRecipe_WhenRecipeDoesNotExist_ThenCallsRepositoryAnyway() {
        // Arrange
        doNothing().when(recipeRepository).deleteById(999L);
        
        // Act
        recipeService.deleteRecipe(999L);
        
        // Assert
        verify(recipeRepository).deleteById(999L);
    }
    
    // ==================== getRecipeOfTheDay Tests ====================
    
    @Test
    void testGetRecipeOfTheDay_WhenRecipesExist_ThenReturnsRecipe() {
        // Arrange
        List<Recipe> allRecipes = Arrays.asList(testRecipe1, testRecipe2, testRecipe3);
        when(recipeRepository.count()).thenReturn(3L);
        when(recipeRepository.findAll()).thenReturn(allRecipes);
        
        // Act
        Optional<Recipe> result = recipeService.getRecipeOfTheDay();
        
        // Assert
        assertTrue(result.isPresent());
        assertNotNull(result.get());
        verify(recipeRepository).count();
        verify(recipeRepository).findAll();
    }
    
    @Test
    void testGetRecipeOfTheDay_WhenNoRecipesExist_ThenReturnsEmpty() {
        // Arrange
        when(recipeRepository.count()).thenReturn(0L);
        
        // Act
        Optional<Recipe> result = recipeService.getRecipeOfTheDay();
        
        // Assert
        assertFalse(result.isPresent());
        verify(recipeRepository).count();
        verify(recipeRepository, never()).findAll();
    }
    
    @Test
    void testGetRecipeOfTheDay_WhenOnlyOneRecipe_ThenReturnsTheRecipe() {
        // Arrange
        List<Recipe> singleRecipe = Collections.singletonList(testRecipe1);
        when(recipeRepository.count()).thenReturn(1L);
        when(recipeRepository.findAll()).thenReturn(singleRecipe);
        
        // Act
        Optional<Recipe> result = recipeService.getRecipeOfTheDay();
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals(testRecipe1.getId(), result.get().getId());
        verify(recipeRepository).count();
        verify(recipeRepository).findAll();
    }
    
    @Test
    void testGetRecipeOfTheDay_ConsistentForSameDay_ThenReturnsSameRecipe() {
        // Arrange
        List<Recipe> allRecipes = Arrays.asList(testRecipe1, testRecipe2, testRecipe3);
        when(recipeRepository.count()).thenReturn(3L);
        when(recipeRepository.findAll()).thenReturn(allRecipes);
        
        // Act - Call twice on same day
        Optional<Recipe> result1 = recipeService.getRecipeOfTheDay();
        Optional<Recipe> result2 = recipeService.getRecipeOfTheDay();
        
        // Assert - Should return same recipe both times
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals(result1.get().getId(), result2.get().getId());
        verify(recipeRepository, times(2)).count();
        verify(recipeRepository, times(2)).findAll();
    }
    
    @Test
    void testGetRecipeOfTheDay_DeterministicSelection_ThenCalculatesCorrectIndex() {
        // Arrange
        List<Recipe> allRecipes = Arrays.asList(testRecipe1, testRecipe2, testRecipe3);
        when(recipeRepository.count()).thenReturn(3L);
        when(recipeRepository.findAll()).thenReturn(allRecipes);
        
        // Act
        Optional<Recipe> result = recipeService.getRecipeOfTheDay();
        
        // Assert
        assertTrue(result.isPresent());
        // The recipe should be deterministically selected based on today's date
        long daysSinceEpoch = LocalDate.now().toEpochDay();
        int expectedIndex = (int) (daysSinceEpoch % 3);
        assertEquals(allRecipes.get(expectedIndex).getId(), result.get().getId());
        verify(recipeRepository).count();
        verify(recipeRepository).findAll();
    }
}
