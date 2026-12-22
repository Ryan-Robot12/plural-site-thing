package managers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import core.Alter;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.dsa.map.hashing.SeparateChainingHashMap;

public class GenderManager {
	private Map<String, List<Alter>> genders;
	private Set<String> uniqueGenders;

	public GenderManager() {
		this(new SeparateChainingHashMap<String, List<Alter>>());
	}
	
	public GenderManager(Map<String, List<Alter>> initialGenders) {
		this.genders = initialGenders;
		this.uniqueGenders = new HashSet<String>();
		for (Map.Entry<String, List<Alter>> entry : initialGenders.entrySet()) {
			this.uniqueGenders.add(entry.getKey());
		}
	}

	public boolean createGender(String name) {
		if (uniqueGenders.contains(name)) {
			return false;
		}
		genders.put(name, new ArrayList<Alter>());
		uniqueGenders.add(name);
		return true;
	}

	public List<Alter> removeGender(String name) {
		return genders.remove(name);
	}

	public boolean addAlterToGender(String gender, Alter alter) {
		if (!uniqueGenders.contains(gender)) {
			return false;
		}
		List<Alter> group = genders.get(gender);
		if (group == null) {
			genders.put(gender, new ArrayList<Alter>());
			group = genders.get(gender);
		}
		group.addLast(alter);
		return true;
	}

	public boolean removeAlterFromGender(String gender, Alter alter) {
		if (!uniqueGenders.contains(gender)) {
			return false;
		}
		List<Alter> group = genders.get(gender);
		if (group == null) {
			genders.put(gender, new ArrayList<Alter>());
			group = genders.get(gender);
		}
		return group.remove(alter);
	}

	public Iterable<String> getGenders() {
		return uniqueGenders;
	}

	public Iterable<Alter> getAltersInGender(String gender) {
		return genders.get(gender);
	}
}
