package uk.ac.stmarys.cps5001.supermarket.algorithm;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MergeSortTest {

    @Test
    void sortsAscending() {

        List<Integer> input = List.of(8, 3, 1, 9, 4);

        List<Integer> result = MergeSort.sort(
                input, Comparator.naturalOrder());

        assertEquals(List.of(1, 3, 4, 8, 9), result);
    }

    @Test
    void sortsDescending() {

        List<Integer> input = List.of(8, 3, 1, 9, 4);

        List<Integer> result = MergeSort.sort(
                input, Comparator.reverseOrder());

        assertEquals(List.of(9, 8, 4, 3, 1), result);
    }

    @Test
    void handlesEmptyList() {

        List<Integer> input = new ArrayList<>();

        assertTrue(MergeSort.sort(
                input, Comparator.naturalOrder()).isEmpty());
    }

    @Test
    void handlesSingleElement() {

        List<Integer> input = List.of(5);

        assertEquals(input, MergeSort.sort(
                input, Comparator.naturalOrder()));
    }

    @Test
    void handlesDuplicateValues() {

        List<Integer> input = List.of(4, 2, 4, 1, 2);

        assertEquals(
                List.of(1, 2, 2, 4, 4),
                MergeSort.sort(input, Comparator.naturalOrder()));
    }

    @Test
    void handlesNegativeValues() {

        List<Integer> input = List.of(-3, 5, -8, 0);

        assertEquals(
                List.of(-8, -3, 0, 5),
                MergeSort.sort(input, Comparator.naturalOrder()));
    }

    @Test
    void doesNotModifyOriginalList() {

        List<Integer> input =
                new ArrayList<>(List.of(3, 1, 2));

        MergeSort.sort(input, Comparator.naturalOrder());

        assertEquals(List.of(3, 1, 2), input);
    }

    @Test
    void preservesOrderOfEqualElements() {

        List<String> input =
                List.of("BB", "A", "CC", "D");

        List<String> result = MergeSort.sort(
                input, Comparator.comparingInt(String::length));

        assertEquals(
                List.of("A", "D", "BB", "CC"), result);
    }
}