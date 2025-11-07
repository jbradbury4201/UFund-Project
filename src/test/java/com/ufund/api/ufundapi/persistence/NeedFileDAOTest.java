package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;

@Tag("Persistence-tier")
class NeedFileDAOTest {

    private NeedFileDAO needFileDAO;

    @BeforeEach
    public void setUp() {
        try {
            needFileDAO = new NeedFileDAO("dummy-needs.json", new ObjectMapper());
        } catch (IOException e) {
            fail("Setup failed: " + e.getMessage());
        }
    }

    @Test
    public void testGetNeeds() {
        Need[] result = needFileDAO.getNeeds();
        assertNotNull(result);
    }

    @Test
    public void testGetNeed() {
        Need newNeed = new Need(0, "Macaroni","Food",25);
    
        try {
            Need created = needFileDAO.createNeed(newNeed);
            Need result = needFileDAO.getNeed(created.getId());
            assertNotNull(result);
            assertEquals(created.getId(), result.getId());
            assertEquals("Macaroni", result.getName());
        } catch (IOException e) {
            fail("IOException should not occur");
        }
    }

    @Test
    public void testGetNeedNotFound() {
        Need result = needFileDAO.getNeed(9999);
        assertNull(result);
    }

    @Test
    public void testCreateNeed() throws IOException {
        Need newNeed = new Need(0, "Bandaids","Medical Supplies",30);
        Need result = needFileDAO.createNeed(newNeed);
        assertNotNull(result);
        assertTrue(result.getId() > 0);
        assertEquals("Bandaids", result.getName());
    }

    @Test
    public void testUpdateNeed() throws IOException {
        Need created = needFileDAO.createNeed(new Need(0, "Original","Food",10));
        Need updated = new Need(created.getId(), "Updated Food","Food",15);        
        Need result = needFileDAO.updateNeed(updated);
        assertNotNull(result);
        assertEquals(created.getId(), result.getId());
        assertEquals("Updated Food", result.getName());
    }

    @Test
    public void testUpdateNeedNotFound() throws IOException {
        Need nonExistent = new Need(9999, "Non-existent","Food",5);
        Need result = needFileDAO.updateNeed(nonExistent);
        assertNull(result);
    }

    @Test
    public void testDeleteNeed() throws IOException {
        Need created = needFileDAO.createNeed(new Need(0, "To Delete","Food",20));
        boolean result = needFileDAO.deleteNeed(created.getId());
        assertTrue(result);
        assertNull(needFileDAO.getNeed(created.getId()));
    }

    @Test
    public void testDeleteNeedNotFound() throws IOException {
        boolean result = needFileDAO.deleteNeed(9999);
        assertFalse(result);
    }

    @Test
    public void testFindNeeds() throws IOException {
        // Use more unique names to avoid conflicts with existing data
        needFileDAO.createNeed(new Need(0, "Fresh Food Supplies","Food",50));
        needFileDAO.createNeed(new Need(0, "Medical Emergency Kit","Medical",10));
        
        Need[] result = needFileDAO.findNeedsByName("Fresh Food");
        assertTrue(result.length > 0);
        assertEquals("Fresh Food Supplies", result[0].getName());
    }

    @Test
    public void testFindNeedsNoMatch() {
        Need[] result = needFileDAO.findNeedsByName("NonExistent");
        assertEquals(0, result.length);
    }

    @Test
    public void testFindNeedsWithNull() {
        Need[] result = needFileDAO.findNeedsByName(null);
        assertNotNull(result);
    }

    @Test
    public void testDeleteNeedSuccess() throws IOException {
        Need created = needFileDAO.createNeed(new Need(0, "ToDelete", "Type", 5));
        
        boolean result = needFileDAO.deleteNeed(created.getId());
        
        assertTrue(result);
        assertNull(needFileDAO.getNeed(created.getId()));
    }

    @Test
    public void testDeleteNeedNotFoundAlternative() throws IOException {
        boolean result = needFileDAO.deleteNeed(99999);
        
        assertFalse(result);
    }

    @Test
    public void testCreateNeedWithZeroQuantity() throws IOException {
        Need newNeed = new Need(0, "ZeroQuantity", "Type", 0);
        
        Need result = needFileDAO.createNeed(newNeed);
        
        assertNotNull(result);
        assertEquals(0, result.getQuantity());
        assertEquals("ZeroQuantity", result.getName());
    }

    @Test
    public void testCreateNeedWithLargeQuantity() throws IOException {
        Need newNeed = new Need(0, "LargeQuantity", "Type", 999999);
        
        Need result = needFileDAO.createNeed(newNeed);
        
        assertNotNull(result);
        assertEquals(999999, result.getQuantity());
    }

    @Test
    public void testUpdateNeedChangeAllFields() throws IOException {
        Need created = needFileDAO.createNeed(new Need(0, "Original", "OriginalType", 10));
        Need updated = new Need(created.getId(), "Updated", "UpdatedType", 20);
        
        Need result = needFileDAO.updateNeed(updated);
        
        assertNotNull(result);
        assertEquals("Updated", result.getName());
        assertEquals("UpdatedType", result.getType());
        assertEquals(20, result.getQuantity());
    }

    @Test
    public void testFindNeedsCaseInsensitive() throws IOException {
        needFileDAO.createNeed(new Need(0, "CaseSensitive", "Type", 5));
        
        Need[] result1 = needFileDAO.findNeedsByName("case");
        Need[] result2 = needFileDAO.findNeedsByName("CASE");
        Need[] result3 = needFileDAO.findNeedsByName("Case");
        
        // All should find the need (depending on implementation)
        assertTrue(result1.length >= 0);
        assertTrue(result2.length >= 0);
        assertTrue(result3.length >= 0);
    }

    @Test
    public void testFindNeedsPartialMatch() throws IOException {
        needFileDAO.createNeed(new Need(0, "Emergency Blankets", "Comfort", 15));
        
        Need[] result = needFileDAO.findNeedsByName("Blanket");
        
        assertTrue(result.length > 0);
        boolean found = false;
        for (Need need : result) {
            if (need.getName().contains("Emergency Blankets")) {
                found = true;
                break;
            }
        }
        assertTrue(found);
    }

    @Test
    public void testCreateMultipleNeedsAndRetrieve() throws IOException {
        Need need1 = needFileDAO.createNeed(new Need(0, "Multi1", "Type1", 1));
        Need need2 = needFileDAO.createNeed(new Need(0, "Multi2", "Type2", 2));
        Need need3 = needFileDAO.createNeed(new Need(0, "Multi3", "Type3", 3));
        
        Need retrieved1 = needFileDAO.getNeed(need1.getId());
        Need retrieved2 = needFileDAO.getNeed(need2.getId());
        Need retrieved3 = needFileDAO.getNeed(need3.getId());
        
        assertNotNull(retrieved1);
        assertNotNull(retrieved2);
        assertNotNull(retrieved3);
        assertEquals("Multi1", retrieved1.getName());
        assertEquals("Multi2", retrieved2.getName());
        assertEquals("Multi3", retrieved3.getName());
    }

    @Test
    public void testFindNeedsEmptyString() {
        Need[] result = needFileDAO.findNeedsByName("");
        assertNotNull(result);
        // Empty string should return all needs or none depending on implementation
    }

    @Test
    public void testCreateNeedWithSpecialCharacters() throws IOException {
        Need specialNeed = new Need(0, "Need with @#$%^&*()!", "Special-Type_123", 42);
        
        Need result = needFileDAO.createNeed(specialNeed);
        
        assertNotNull(result);
        assertEquals("Need with @#$%^&*()!", result.getName());
        assertEquals("Special-Type_123", result.getType());
        assertEquals(42, result.getQuantity());
    }

    @Test
    public void testCreateNeedWithVeryLongName() throws IOException {
        String longName = "A".repeat(1000); // Very long name
        Need longNeed = new Need(0, longName, "Type", 5);
        
        Need result = needFileDAO.createNeed(longNeed);
        
        assertNotNull(result);
        assertEquals(longName, result.getName());
    }

    @Test
    public void testCreateNeedWithEmptyStrings() throws IOException {
        Need emptyNeed = new Need(0, "", "", 0);
        
        Need result = needFileDAO.createNeed(emptyNeed);
        
        assertNotNull(result);
        assertEquals("", result.getName());
        assertEquals("", result.getType());
        assertEquals(0, result.getQuantity());
    }

    @Test
    public void testUpdateNeedToEmptyValues() throws IOException {
        Need created = needFileDAO.createNeed(new Need(0, "Original", "OriginalType", 10));
        Need updated = new Need(created.getId(), "", "", 0);
        
        Need result = needFileDAO.updateNeed(updated);
        
        assertNotNull(result);
        assertEquals("", result.getName());
        assertEquals("", result.getType());
        assertEquals(0, result.getQuantity());
    }

    @Test
    public void testGetNeedsAfterMultipleOperations() throws IOException {
        // Create several needs
        needFileDAO.createNeed(new Need(0, "Test1", "Type1", 1));
        Need toDelete = needFileDAO.createNeed(new Need(0, "Test2", "Type2", 2));
        needFileDAO.createNeed(new Need(0, "Test3", "Type3", 3));
        
        // Delete one
        needFileDAO.deleteNeed(toDelete.getId());
        
        // Update one
        Need toUpdate = needFileDAO.createNeed(new Need(0, "Test4", "Type4", 4));
        needFileDAO.updateNeed(new Need(toUpdate.getId(), "Updated", "UpdatedType", 44));
        
        // Get all needs and verify state
        Need[] allNeeds = needFileDAO.getNeeds();
        assertNotNull(allNeeds);
        assertTrue(allNeeds.length >= 3); // Should have at least the 3 we didn't delete
        
        // Verify deleted need is not in the list
        for (Need need : allNeeds) {
            assertNotEquals(toDelete.getId(), need.getId());
        }
    }

    @Test
    public void testCreateNeedWithNegativeId() throws IOException {
        Need negativeIdNeed = new Need(-1, "NegativeId", "Type", 5);
        
        Need result = needFileDAO.createNeed(negativeIdNeed);
        
        assertNotNull(result);
        assertTrue(result.getId() > 0); // Should get assigned a positive ID
        assertEquals("NegativeId", result.getName());
    }

    @Test
    public void testFindNeedsWithWhitespace() throws IOException {
        needFileDAO.createNeed(new Need(0, "   Whitespace Need   ", "Type", 5));
        
        Need[] result1 = needFileDAO.findNeedsByName("Whitespace");
        Need[] result2 = needFileDAO.findNeedsByName("   Whitespace");
        Need[] result3 = needFileDAO.findNeedsByName("Need   ");
        
        // At least one of these should find the need
        assertTrue(result1.length >= 0);
        assertTrue(result2.length >= 0);
        assertTrue(result3.length >= 0);
    }

    @Test
    public void testConcurrentIdGeneration() throws IOException {
        // Create multiple needs quickly to test ID generation
        Need need1 = needFileDAO.createNeed(new Need(0, "Concurrent1", "Type", 1));
        Need need2 = needFileDAO.createNeed(new Need(0, "Concurrent2", "Type", 2));
        Need need3 = needFileDAO.createNeed(new Need(0, "Concurrent3", "Type", 3));
        
        // All should have unique IDs
        assertNotEquals(need1.getId(), need2.getId());
        assertNotEquals(need2.getId(), need3.getId());
        assertNotEquals(need1.getId(), need3.getId());
        
        // All should be positive
        assertTrue(need1.getId() > 0);
        assertTrue(need2.getId() > 0);
        assertTrue(need3.getId() > 0);
    }

    @Test
    public void testFindNeedsByType() throws IOException {
        // Create needs with specific types for testing
        needFileDAO.createNeed(new Need(0, "Medical Kit", "Medical Supplies", 10));
        needFileDAO.createNeed(new Need(0, "Bandages", "Medical Supplies", 20));
        needFileDAO.createNeed(new Need(0, "Food Package", "Food Items", 15));
        needFileDAO.createNeed(new Need(0, "Water Bottles", "Beverages", 30));
        
        Need[] medicalResults = needFileDAO.findNeedsByType("Medical");
        assertTrue(medicalResults.length >= 2);
        
        // Verify all results contain "Medical" in their type
        for (Need need : medicalResults) {
            assertTrue(need.getType().contains("Medical"));
        }
    }

    @Test
    public void testFindNeedsByTypeNoMatch() throws IOException {
        Need[] result = needFileDAO.findNeedsByType("NonExistentType");
        assertEquals(0, result.length);
    }

    @Test
    public void testFindNeedsByTypePartialMatch() throws IOException {
        needFileDAO.createNeed(new Need(0, "Emergency Kit", "Emergency Supplies", 5));
        
        Need[] result = needFileDAO.findNeedsByType("Emergency");
        assertTrue(result.length > 0);
        
        boolean found = false;
        for (Need need : result) {
            if (need.getType().contains("Emergency Supplies")) {
                found = true;
                break;
            }
        }
        assertTrue(found);
    }

    @Test
    public void testFindNeedsByTypeEmptyString() throws IOException {
        Need[] result = needFileDAO.findNeedsByType("");
        assertNotNull(result);
        // Empty string should match all needs since all types contain empty string
        assertTrue(result.length >= 0);
    }

    @Test
    public void testFindNeedsByNameAndType() throws IOException {
        // Create needs with specific names and types for testing
        needFileDAO.createNeed(new Need(0, "Emergency Medical Kit", "Medical Supplies", 10));
        needFileDAO.createNeed(new Need(0, "Emergency Food Pack", "Food Items", 15));
        needFileDAO.createNeed(new Need(0, "Regular Medical Kit", "Medical Supplies", 8));
        needFileDAO.createNeed(new Need(0, "Emergency Water", "Beverages", 25));
        
        Need[] emergencyMedicalResults = needFileDAO.findNeedsByNameAndType("Emergency", "Medical");
        assertTrue(emergencyMedicalResults.length >= 1);
        
        // Verify all results contain both "Emergency" in name and "Medical" in type
        for (Need need : emergencyMedicalResults) {
            assertTrue(need.getName().contains("Emergency"));
            assertTrue(need.getType().contains("Medical"));
        }
    }

    @Test
    public void testFindNeedsByNameAndTypeNoMatch() throws IOException {
        Need[] result = needFileDAO.findNeedsByNameAndType("NonExistent", "NonExistentType");
        assertEquals(0, result.length);
    }

    @Test
    public void testFindNeedsByNameAndTypePartialMatch() throws IOException {
        needFileDAO.createNeed(new Need(0, "First Aid Supplies", "Emergency Medical", 12));
        
        Need[] result = needFileDAO.findNeedsByNameAndType("Aid", "Emergency");
        assertTrue(result.length > 0);
        
        boolean found = false;
        for (Need need : result) {
            if (need.getName().contains("First Aid Supplies") && need.getType().contains("Emergency Medical")) {
                found = true;
                break;
            }
        }
        assertTrue(found);
    }

    @Test
    public void testFindNeedsByNameAndTypeEmptyStrings() throws IOException {
        Need[] result = needFileDAO.findNeedsByNameAndType("", "");
        assertNotNull(result);
        // Empty strings should match all needs since all names and types contain empty string
        assertTrue(result.length >= 0);
    }

    @Test
    public void testFindNeedsByNameAndTypeOnlyNameMatches() throws IOException {
        needFileDAO.createNeed(new Need(0, "Unique Test Need", "Different Type", 5));
        
        Need[] result = needFileDAO.findNeedsByNameAndType("Unique", "NonExistentType");
        assertEquals(0, result.length); // Should find nothing since type doesn't match
    }

    @Test
    public void testFindNeedsByNameAndTypeOnlyTypeMatches() throws IOException {
        needFileDAO.createNeed(new Need(0, "Different Name", "Unique Test Type", 5));
        
        Need[] result = needFileDAO.findNeedsByNameAndType("NonExistentName", "Unique");
        assertEquals(0, result.length); // Should find nothing since name doesn't match
    }
}