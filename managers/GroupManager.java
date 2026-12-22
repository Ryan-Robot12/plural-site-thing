package managers;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;

import core.Alter;

/**
 * Class for managing which alters are a part of which groups, and which
 */
public class GroupManager {
	/**
	 * Mapping of group:list of alters in that group
	 */
	private Map<String, List<Alter>> groups;

	/**
	 * Creates a new GroupManager with no groups
	 */
	public GroupManager() {
		this(new HashMap<String, List<Alter>>());
	}
	
	/**
	 * Creates a new GroupManager with a mapping of initial group:alters
	 * @param initialGroups Map of [groupName, List[AltersInGroup]]
	 */
	public GroupManager(Map<String, List<Alter>> initialGroups) {
		this.groups = initialGroups;
	}

	/**
	 * Creates a new group with the given name
	 * @param name name of the new group
	 * @return false if a group with the given name already exists, true if successful
	 */
	public boolean createGroup(String name) {
		if (groups.get(name) != null) {
			return false;
		}
		groups.put(name, new ArrayList<Alter>());
		return true;
	}
	
	/**
	 * Checks if the given group's name is not taken yet
	 * @param name name to check
	 * @return true if the name is available, false if not
	 */
	public boolean checkName(String name) {
		return groups.get(name) == null;
	}

	/**
	 * Removes a group with the given name
	 * @param name name of the group to remove
	 * @return null if there was no group with that name, otherwise a List of Alter(s) that were in that group
	 */
	public List<Alter> removeGroup(String name) {
		return groups.remove(name);
	}

	/**
	 * Adds an alter to the given group
	 * @param groupName name of the group
	 * @param alter alter to add
	 * @return false if group does not exist, true if successful
	 */
	public boolean addAlterToGroup(String groupName, Alter alter) {
		if (groups.get(groupName) == null) {
			return false;
		}
		List<Alter> group = groups.get(groupName);
		group.addLast(alter);
		return true;
	}

	/**
	 * Removes an alter to the given group
	 * @param groupName name of the group
	 * @param alter alter to remove
	 * @return false if group does not exist, true if the group does exist and the alter was in it
	 */
	public boolean removeAlterFromGroup(String groupName, Alter alter) {
		if (groups.get(groupName) == null) {
			return false;
		}
		List<Alter> group = groups.get(groupName);
		return group.remove(alter);
	}

	/**
	 * Gets the set of group names
	 * @return a Set of group names
	 */
	public Set<String> getGroupNames() {
		return groups.keySet();
	}

	/**
	 * Gets all alters in a given group 
	 * @param groupName name of the group to get
	 * @return null if the group does not exist, otherwise List<Alter> of alters in the group
	 */
	public List<Alter> getAltersInGroup(String groupName) {
		return groups.get(groupName);
	}
}
