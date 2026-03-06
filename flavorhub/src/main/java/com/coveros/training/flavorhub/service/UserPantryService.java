package com.coveros.training.flavorhub.service;

import com.coveros.training.flavorhub.exception.EntityNotFoundException;
import com.coveros.training.flavorhub.model.UserPantry;
import com.coveros.training.flavorhub.repository.UserPantryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service for managing user pantry
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserPantryService {
    
    private final UserPantryRepository userPantryRepository;
    
    @Transactional(readOnly = true)
    public List<UserPantry> getUserPantry(Long userId) {
        Objects.requireNonNull(userId, "User id cannot be null");
        
        log.debug("Fetching pantry items for user: {}", userId);
        List<UserPantry> pantryItems = userPantryRepository.findByUserId(userId);
        log.debug("Found {} pantry items for user: {}", pantryItems.size(), userId);
        return pantryItems;
    }
    
    @Transactional(readOnly = true)
    public Optional<UserPantry> getPantryItemById(Long id) {
        Objects.requireNonNull(id, "Pantry item id cannot be null");
        
        log.debug("Fetching pantry item with id: {}", id);
        Optional<UserPantry> pantryItem = userPantryRepository.findById(id);
        if (pantryItem.isPresent()) {
            log.debug("Pantry item found with id: {}", id);
        } else {
            log.warn("Pantry item not found with id: {}", id);
        }
        return pantryItem;
    }
    
    @Transactional
    public UserPantry addPantryItem(UserPantry pantryItem) {
        Objects.requireNonNull(pantryItem, "Pantry item cannot be null");
        
        if (pantryItem.getQuantity() == null || pantryItem.getQuantity() < 0) {
            throw new IllegalArgumentException("Pantry item quantity must be non-negative");
        }
        
        log.info("Adding pantry item for user: {}", pantryItem.getUserId());
        UserPantry saved = userPantryRepository.save(pantryItem);
        log.info("Pantry item added with id: {}", saved.getId());
        return saved;
    }
    
    @Transactional
    public UserPantry updatePantryItem(Long id, UserPantry updatedPantryItem) {
        Objects.requireNonNull(id, "Pantry item id cannot be null");
        Objects.requireNonNull(updatedPantryItem, "Updated pantry item cannot be null");
        
        if (updatedPantryItem.getQuantity() != null && updatedPantryItem.getQuantity() < 0) {
            throw new IllegalArgumentException("Pantry item quantity must be non-negative");
        }
        
        log.info("Updating pantry item with id: {}", id);
        UserPantry updated = userPantryRepository.findById(id)
            .map(existing -> {
                existing.setQuantity(updatedPantryItem.getQuantity());
                existing.setUnit(updatedPantryItem.getUnit());
                existing.setNotes(updatedPantryItem.getNotes());
                return userPantryRepository.save(existing);
            })
            .orElseThrow(() -> {
                log.error("Pantry item not found with id: {}", id);
                return new EntityNotFoundException("Pantry item not found with id: " + id);
            });
        
        log.info("Pantry item updated with id: {}", id);
        return updated;
    }
    
    @Transactional
    public void deletePantryItem(Long id) {
        Objects.requireNonNull(id, "Pantry item id cannot be null");
        
        log.info("Deleting pantry item with id: {}", id);
        userPantryRepository.deleteById(id);
        log.info("Pantry item deleted with id: {}", id);
    }
    
    @Transactional
    public void clearUserPantry(Long userId) {
        Objects.requireNonNull(userId, "User id cannot be null");
        
        log.info("Clearing pantry for user: {}", userId);
        userPantryRepository.deleteByUserId(userId);
        log.info("Pantry cleared for user: {}", userId);
    }
    
    /**
     * Check if user has sufficient quantity of an ingredient
     * NOTE: This method is intentionally left incomplete for workshop participants
     */
    // TODO: Implement method to check if user has enough of an ingredient
    
    /**
     * Get list of ingredient names that user has in pantry
     * NOTE: Workshop participants will implement this using Copilot
     */
    // TODO: Implement method to get ingredient names from user's pantry
}
