package com.example.pockettrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class CategoriesTest {

    @Test
    public void hasFiveCategories() {
        assertEquals(5, Categories.ALL.length);
    }

    @Test
    public void containsFood() {
        assertTrue(Arrays.asList(Categories.ALL).contains("Food"));
    }
}
