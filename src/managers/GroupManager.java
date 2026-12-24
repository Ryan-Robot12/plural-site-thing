package managers;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

import core.Alter;

public class GroupManager {
	/**
	 * Mapping of group:alters in that group
	 */
	private Map<String, Set<Alter>> groups;

	/**
	 * Constructs a new, empty GroupManager
	 */
	public GroupManager() {
		this(new HashMap<String, Set<Alter>>());
	}
	
	/**
	 * Constructs a new GroupManager with the given intial group mappings
	 * @param initialGroups initial groups
	 */
	public GroupManager(Map<String, Set<Alter>> initialGroups) {
		this.groups = initialGroups;
	}
	
	/**
	 * Returns the Map of groupName:Set[Alter]
	 * @return Map<String, Set<Alter>> of groups
	 */
	public Map<String, Set<Alter>> getGroupsMap() {
		return groups;
	}
	
	/**
	 * Gets the unique groups
	 * @return a Set of group names
	 */
	public Set<String> getUniqueGroups() {
		return groups.keySet();
	}

	/**
	 * Adds a new group
	 * @param group group name
	 * @return false if the group already exists, true if adding the new group is successful
	 */
	public boolean createGroup(String group) {
		if (groups.get(group) != null) {
			return false;
		}
		groups.put(group, new HashSet<Alter>());
		// TODO: IO lol
		return true;
	}

	/**
	 * Removes a group from the map
	 * @param group group to remove
	 * @return true if the group existed, false if not
	 */
	public boolean removeGroup(String group) {
		if (groups.get(group) == null) {
			return false;
		}
		groups.remove(group);
		return true;
	}

	/**
	 * Adds an alter to a given group, creating the group if necessary
	 * @param alter the alter to add
	 * @param group the group to add the alter to
	 * @return true if the alter was already in that group
	 */
	public boolean addAlterToGroup(Alter alter, String group) {
		Set<Alter> altersInGroup = groups.get(group);
		if (altersInGroup == null) {
			groups.put(group, new HashSet<Alter>());
			altersInGroup = groups.get(group);
		}
		return altersInGroup.add(alter);
	}

	/**
	 * Removes an alter from the given group
	 * @param alter the alter to remove
	 * @param group the group to remove the alter from
	 * @return true if the alter had that group
	 */
	public boolean removeAlterFromGroup(Alter alter, String group) {
		Set<Alter> altersInGroup = groups.get(group);
		if (altersInGroup == null) {
			return false;
		}
		return altersInGroup.remove(alter);
	}
	
	public boolean isAlterInGroup(Alter alter, String group) {
		Set<Alter> altersInGroup = groups.get(group);
		if (altersInGroup == null) {
			return false;
		}
		return altersInGroup.contains(alter);
	}
	
	public Set<Alter> getAltersInGroup(String group) {
		return groups.get(group);
	}
	
	public boolean groupExists(String group) {
		return groups.get(group) != null;
	}
}
