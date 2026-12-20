package pluralsite.io;

import java.io.*;
import java.util.*;

import edu.ncsu.csc316.dsa.map.hashing.SeparateChainingHashMap;
import pluralsite.data.Alter;

public class IO {

	public static <K extends Comparable<K>, V> boolean saveJsonData(String filepath, SeparateChainingHashMap<K, V> data) {
		return false;
	}

	public static <K, V> SeparateChainingHashMap<String, HashMap<String, Alter>> loadJsonData(String filepath) {
		return null;
	}
}
