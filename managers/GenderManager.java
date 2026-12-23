package managers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;

import core.Alter;

/**
 * Class for managing which alters are a part of which genders
 */
public class GenderManager {
	/**
	 * Mapping of gender:list of alters with that gender
	 */
	private Map<String, List<Alter>> genders;

	/**
	 * Creates a new GenderManager with no initial genders
	 */
	public GenderManager() {
		this(new HashMap<String, List<Alter>>());
	}
	
	/**
	 * Creates a new GenderManager with a mapping of initial gender:alters
	 * @param initialGenders Map of [genderName, List[AltersWithThatGender]]
	 */
	public GenderManager(Map<String, List<Alter>> initialGenders) {
		this.genders = initialGenders;
	}

	/**
	 * Creates a new gender with the given name
	 * @param gender name of the new gender
	 * @return false if the gender already exists in the map, true if successful
	 */
	public boolean createGender(String gender) {
		if (genders.get(gender) != null) {
			return false;
		}
		genders.put(gender, new ArrayList<Alter>());
		return true;
	}
	
	/**
	 * Checks if the given gender does not exist in the map yet
	 * @param gender gender to check
	 * @return true if the gender name is available, false if not
	 */
	public boolean checkGender(String gender) {
		return genders.get(gender) == null;
	}

	/**
	 * Removes a gender with the given name
	 * @param name name of the gender to remove
	 * @return null if there was no gender with that name, otherwise a List of Alter(s) with that gender
	 */
	public List<Alter> removeGender(String name) {
		return genders.remove(name);
	}

	/**
	 * Adds an alter to the given gender
	 * @param gender name of the gender
	 * @param alter alter to add
	 * @return false if gender does not exist in the map, true if successful
	 */
	public boolean addAlterToGender(String gender, Alter alter) {
		if (genders.get(gender) == null) {
			return false;
		}
		List<Alter> genderGroup = genders.get(gender);
		genderGroup.addLast(alter);
		return true;
	}

	/**
	 * Removes an alter to the given gender
	 * @param gender name of the gender
	 * @param alter alter to remove
	 * @return false if gender does not exist, true if the gender does exist and the alter was in it
	 */
	public boolean removeAlterFromGender(String gender, Alter alter) {
		if (genders.get(gender) == null) {
			return false;
		}
		List<Alter> group = genders.get(gender);
		return group.remove(alter);
	}

	/**
	 * Gets the set of gender names
	 * @return a Set of gender names
	 */
	public Set<String> getGroupNames() {
		return genders.keySet();
	}

	/**
	 * Gets all alters in a given gender 
	 * @param gender name of the gender to get
	 * @return null if the gender does not exist, otherwise List<Alter> of alters with that gender
	 */
	public List<Alter> getAltersInGender(String gender) {
		return genders.get(gender);
	}
}
