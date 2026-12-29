package managers;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

import core.Alter;

// TODO: phase out & replace with just searching
public class GenderManager {
	/**
	 * Mapping of gender:alters with that gender
	 */
	private Map<String, Set<Alter>> genders;

	/**
	 * Constructs a new, empty GenderManager
	 */
	public GenderManager() {
		this(new HashMap<String, Set<Alter>>());
	}
	
	/**
	 * Constructs a new GenderManager with the given intial group mappings
	 * @param initialGenders initial genders
	 */
	public GenderManager(Map<String, Set<Alter>> initialGenders) {
		this.genders = initialGenders;
	}
	
	/**
	 * Returns the Map of genderName:Set[Alter]
	 * @return Map[String, Set[Alter]] of genders
	 */
	public Map<String, Set<Alter>> getGendersMap() {
		return genders;
	}
	
	/**
	 * Gets the unique genders
	 * @return a Set of gender names
	 */
	public Set<String> getUniqueGenders() {
		return genders.keySet();
	}

	/**
	 * Adds a new group
	 * @param gender gender name
	 * @return false if the gender already exists, true if adding the new gender is successful
	 */
	public boolean createGender(String gender) {
		if (genders.get(gender) != null) {
			return false;
		}
		genders.put(gender, new HashSet<Alter>());
		// TODO: IO lol
		return true;
	}

	/**
	 * Removes a group from the map
	 * @param gender gender to remove
	 * @return true if the gender existed, false if not
	 */
	public boolean removeGender(String gender) {
		if (genders.get(gender) == null) {
			return false;
		}
		genders.remove(gender);
		return true;
	}

	/**
	 * Adds an alter to a given gender, creating the gender if necessary
	 * @param alter the alter to add
	 * @param gender the gender to add the alter to
	 * @return true if the alter was already in that gender
	 */
	public boolean addAlterToGender(Alter alter, String gender) {
		Set<Alter> altersWithGender = genders.get(gender);
		if (altersWithGender == null) {
			genders.put(gender, new HashSet<Alter>());
			altersWithGender = genders.get(gender);
		}
		return altersWithGender.add(alter);
	}

	/**
	 * Removes an alter from the given gender
	 * @param alter the alter to remove
	 * @param gender the gender to remove the alter from
	 * @return true if the alter had that gender
	 */
	public boolean removeAlterFromGender(Alter alter, String gender) {
		Set<Alter> altersWithGender = genders.get(gender);
		if (altersWithGender == null) {
			return false;
		}
		return altersWithGender.remove(alter);
	}
	
	public boolean isAlterInGender(Alter alter, String gender) {
		Set<Alter> altersWithGender = genders.get(gender);
		if (altersWithGender == null) {
			return false;
		}
		return altersWithGender.contains(alter);
	}
	
	public Set<Alter> getAltersInGender(String gender) {
		return genders.get(gender);
	}
	
	public boolean genderExists(String group) {
		return genders.get(group) != null;
	}
}
