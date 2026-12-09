package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StackTest {

    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushesElements() {
        Stack<String> stack = new Stack<>();

        stack.push("First");
        stack.push("Second");

        assertEquals(2, stack.size());
        assertFalse(stack.isEmpty());
    }

    @Test
    void rejectsNull() {
        Stack<String> stack = new Stack<>();

        assertThrows(
            IllegalArgumentException.class,
            () -> stack.push(null)
        );
    }

    @Test
    void peeksWithoutRemoving() {
        Stack<String> stack = new Stack<>();

        stack.push("First");
        stack.push("Second");

        assertEquals("Second", stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    void popsInCorrectOrder() {
        Stack<Integer> stack = new Stack<>();

        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(30, stack.pop());
        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void throwsExceptionWhenPeekingEmptyStack() {
        Stack<String> stack = new Stack<>();

        assertThrows(
            NoSuchElementException.class,
            () -> stack.peek()
        );
    }

    @Test
    void throwsExceptionWhenPoppingEmptyStack() {
        Stack<String> stack = new Stack<>();

        assertThrows(
            NoSuchElementException.class,
            () -> stack.pop()
        );
    }
}