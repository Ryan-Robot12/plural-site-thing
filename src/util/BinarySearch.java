package util;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class BinarySearch<V> {
	private Comparator<V> comparator;
	
	public BinarySearch(Comparator<V> comparator) {
		this.comparator	= comparator;
	}
	
	/**
	 * Searches for an item in a list using binary search, and returns either -1 (no match), or:
	 * the exact index, if an exact match was found, or,
	 * the item with the largest index that is less than searchItem.
	 * @param <T> Type of the item in the list
	 * @param data list of items, sorted in ascending order (index n < index n + 1)
	 * @param searchItem item to search for
	 * @param extractor function that takes in an item of type T, and returns an item of type V
	 * @return -1 if error, otherwise the item with the largest index that is considered <= searchItem
	 */
	public <T> int search(List<T> data, V searchItem, Function<? super T, ? extends V> extractor) {
		if (data == null || data.isEmpty()) {
			return -1;
		}
		int low = 0;
        int high = data.size() - 1;
        int resultIndex = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            T current = data.get(mid);
            V item = extractor.apply(current);
            // list is sorted in ascending order
            // if res > 0, item is greater than what we are looking for
            // so go lower/earlier in the list
            // i think
            int res = this.comparator.compare(item, searchItem);

            if (res < 0) {
                resultIndex = mid;
                low = mid + 1;
            } else if (res > 0) {
                high = mid - 1;
            } else {
            	return mid;
            }
        }
        return resultIndex;
	}
}
