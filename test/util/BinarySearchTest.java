package util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This class has been entirely written by Google Gemini. I cannot be arsed to write test cases for a binary search function.
 * I know how to use binary search, I know how it works, and I know I can write test cases, but I do not see the point in writing my own 
 * in this case.
 * I want to be sure that the extractor function and the search works correctly, and thus, here we are.
 */
class BinarySearchTest {

    private BinarySearch<Integer> intSearch;

    record RecordItem(String name, int score) {}

    @BeforeEach
    void setUp() {
        intSearch = new BinarySearch<Integer>(Comparator.naturalOrder());
    }

    @Nested
    class NullAndEmptyCases {

        @Test
        void nullListReturnsMinusOne() {
            assertEquals(-1, intSearch.search(null, 10, Function.identity()));
        }

        @Test
        void emptyListReturnsMinusOne() {
            assertEquals(-1, intSearch.search(Collections.emptyList(), 10, Function.identity()));
        }
    }

    @Nested
    class SingleElementCases {

        @Test
        void singleElementExactMatch() {
            assertEquals(0, intSearch.search(List.of(42), 42, Function.identity()));
        }

        @Test
        void singleElementLessThanSearchItem() {
            assertEquals(0, intSearch.search(List.of(10), 20, Function.identity()));
        }

        @Test
        void singleElementGreaterThanSearchItem() {
            assertEquals(-1, intSearch.search(List.of(30), 20, Function.identity()));
        }
    }

    @Nested
    class ExactAndFloorCases {

        private final List<Integer> sortedData = List.of(10, 20, 30, 40, 50);

        static Stream<Arguments> searchCases() {
            return Stream.of(
                // Exact matches (start, middle, end, inner)
                Arguments.of(10, 0, "first element exact match"),
                Arguments.of(30, 2, "middle element exact match"),
                Arguments.of(50, 4, "last element exact match"),
                Arguments.of(20, 1, "second element exact match"),
                Arguments.of(40, 3, "fourth element exact match"),

                // No exact match -> largest index with value < searchItem
                Arguments.of(15, 0, "between index 0 and 1 -> returns 0"),
                Arguments.of(25, 1, "between index 1 and 2 -> returns 1"),
                Arguments.of(35, 2, "between index 2 and 3 -> returns 2"),
                Arguments.of(45, 3, "between index 3 and 4 -> returns 3"),
                Arguments.of(99, 4, "greater than all elements -> returns last index 4"),

                // No exact match and no element < searchItem
                Arguments.of(5, -1, "smaller than all elements -> returns -1")
            );
        }

        @ParameterizedTest(name = "{2} (searchItem={0})")
        @MethodSource("searchCases")
        void parameterizedSearch(int searchItem, int expectedIndex, String description) {
            assertEquals(expectedIndex, intSearch.search(sortedData, searchItem, Function.identity()));
        }

        @Test
        void evenSizedList() {
            List<Integer> evenData = List.of(2, 4, 6, 8, 10, 12);
            assertEquals(2, intSearch.search(evenData, 6, Function.identity()));
            assertEquals(2, intSearch.search(evenData, 7, Function.identity()));
            assertEquals(5, intSearch.search(evenData, 100, Function.identity()));
            assertEquals(-1, intSearch.search(evenData, 1, Function.identity()));
        }
    }

    @Nested
    class DuplicatesAndCustomizations {

        @Test
        void duplicateValuesExactMatch() {
            List<Integer> dupes = List.of(10, 20, 20, 20, 30);
            int idx = intSearch.search(dupes, 20, Function.identity());
            assertTrue(idx >= 1 && idx <= 3, "Expected index within [1, 3], got " + idx);
            assertEquals(20, dupes.get(idx));
        }

        @Test
        void duplicateValuesFloorMatch() {
            List<Integer> dupes = List.of(10, 10, 30, 30, 50);
            // Largest element < 30 is at index 1 (value 10)
            assertEquals(1, intSearch.search(dupes, 30 - 1, Function.identity()));
            // Largest element < 25 is at index 1 (value 10)
            assertEquals(1, intSearch.search(dupes, 25, Function.identity()));
        }

        @Test
        void customExtractor() {
            List<RecordItem> items = List.of(
                new RecordItem("Alice", 10),
                new RecordItem("Bob", 20),
                new RecordItem("Charlie", 30),
                new RecordItem("Diana", 40)
            );

            assertEquals(2, intSearch.search(items, 30, RecordItem::score));
            assertEquals(1, intSearch.search(items, 25, RecordItem::score));
            assertEquals(-1, intSearch.search(items, 5, RecordItem::score));
        }

        @Test
        void customComparator() {
            // Sorted by string length ascending
            BinarySearch<Integer> lengthSearch = new BinarySearch<Integer>(Comparator.naturalOrder());
            List<String> words = List.of("a", "to", "cat", "bird", "house");

            assertEquals(2, lengthSearch.search(words, 3, String::length));
            assertEquals(4, lengthSearch.search(words, 5, String::length));
            assertEquals(-1, lengthSearch.search(words, 0, String::length));
        }
    }

    @Nested
    class ErrorAndNullArgs {

        @Test
        void nullExtractorThrows() {
            assertThrows(NullPointerException.class,
                () -> intSearch.search(List.of(1, 2, 3), 2, null));
        }

        @Test
        void nullComparatorThrows() {
            BinarySearch<Integer> nullCompSearch = new BinarySearch<>(null);
            assertThrows(NullPointerException.class,
                () -> nullCompSearch.search(List.of(1, 2, 3), 2, Function.identity()));
        }
    }
}