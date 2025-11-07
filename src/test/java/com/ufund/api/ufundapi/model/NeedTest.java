package com.ufund.api.ufundapi.model;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;


@Tag("Model-tier")
public class NeedTest {
    
    @Test
    public void testCtor(){
        Need need = new Need(1, "Cracker","Food",10);
        assertEquals(1, need.getId());
        assertEquals("Cracker", need.getName());
    }

    @Test
    public void testName(){
        Need need = new Need(1, "Soup","Food",5);
        assertEquals("Soup", need.getName());
        need.setName("Water");
        assertEquals("Water", need.getName());
    }

    @Test
    public void testToString(){
        Need need = new Need(1, "Apple","Food",5);
        assertEquals("Need [id=1, name=Apple, type=Food, quantity=5]", need.toString());
    }

    @Test
    public void testSettersAndGetters() {
        Need need = new Need(1, "Test", "TestType", 10);
        
        // Test all getters
        assertEquals(1, need.getId());
        assertEquals("Test", need.getName());
        assertEquals("TestType", need.getType());
        assertEquals(10, need.getQuantity());
        
        // Test all setters (except id which is immutable)
        need.setName("Updated");
        need.setType("UpdatedType");
        need.setQuantity(20);
        
        assertEquals(1, need.getId()); // ID should remain the same
        assertEquals("Updated", need.getName());
        assertEquals("UpdatedType", need.getType());
        assertEquals(20, need.getQuantity());
    }

    @Test
    public void testConstructorWithZeroQuantity() {
        Need need = new Need(1, "ZeroQuantity", "Type", 0);
        assertEquals(0, need.getQuantity());
    }

    @Test
    public void testConstructorWithNegativeQuantity() {
        Need need = new Need(1, "NegativeQuantity", "Type", -5);
        assertEquals(-5, need.getQuantity());
    }

    @Test
    public void testConstructorWithLargeQuantity() {
        Need need = new Need(1, "LargeQuantity", "Type", Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, need.getQuantity());
    }

    @Test
    public void testSetNullName() {
        Need need = new Need(1, "Original", "Type", 5);
        need.setName(null);
        assertEquals(null, need.getName());
    }

    @Test
    public void testSetEmptyName() {
        Need need = new Need(1, "Original", "Type", 5);
        need.setName("");
        assertEquals("", need.getName());
    }

    @Test
    public void testSetNullType() {
        Need need = new Need(1, "Name", "Original", 5);
        need.setType(null);
        assertEquals(null, need.getType());
    }

    @Test
    public void testSetEmptyType() {
        Need need = new Need(1, "Name", "Original", 5);
        need.setType("");
        assertEquals("", need.getType());
    }

    @Test
    public void testConstructorWithNullValues() {
        Need need = new Need(1, null, null, 5);
        assertEquals(1, need.getId());
        assertEquals(null, need.getName());
        assertEquals(null, need.getType());
        assertEquals(5, need.getQuantity());
    }

    @Test
    public void testToStringWithNullValues() {
        Need need = new Need(1, null, null, 5);
        String result = need.toString();
        assertTrue(result.contains("id=1"));
        assertTrue(result.contains("name=null"));
        assertTrue(result.contains("type=null"));
        assertTrue(result.contains("quantity=5"));
    }

    @Test
    public void testToStringWithEmptyValues() {
        Need need = new Need(1, "", "", 0);
        String result = need.toString();
        assertTrue(result.contains("id=1"));
        assertTrue(result.contains("name="));
        assertTrue(result.contains("type="));
        assertTrue(result.contains("quantity=0"));
    }
}
