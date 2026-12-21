package managers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import core.Alter;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.dsa.map.hashing.SeparateChainingHashMap;

public class GroupManager {
	private Map<String, List<Alter>> groups;
	private Set<String> groupNames;

	public GroupManager() {
		this(new SeparateChainingHashMap<String, List<Alter>>());
	}
	
	public GroupManager(Map<String, List<Alter>> initialGroups) {
		this.groups = initialGroups;
		this.groupNames = new HashSet<String>();
		for (Map.Entry<String, List<Alter>> entry : initialGroups.entrySet()) {
			this.groupNames.add(entry.getKey());
		}
	}

	public boolean createGroup(String name) {
		if (groupNames.contains(name)) {
			return false;
		}
		groups.put(name, new ArrayList<Alter>());
		groupNames.add(name);
		return true;
	}

	public List<Alter> removeGroup(String name) {
		return groups.remove(name);
	}

	public boolean addAlterToGroup(String groupName, Alter alter) {
		if (!groupNames.contains(groupName)) {
			return false;
		}
		List<Alter> group = groups.get(groupName);
		if (group == null) {
			groups.put(groupName, new ArrayList<Alter>());
			group = groups.get(groupName);
		}
		group.addLast(alter);
		return true;
	}

	public boolean removeAlterFromGroup(String groupName, Alter alter) {
		if (!groupNames.contains(groupName)) {
			return false;
		}
		List<Alter> group = groups.get(groupName);
		if (group == null) {
			groups.put(groupName, new ArrayList<Alter>());
			group = groups.get(groupName);
		}
		return group.remove(alter);
	}

	public Iterable<String> getGroups() {
		return groupNames;
	}

	public Iterable<Alter> getAltersInGroup(String groupName) {
		return groups.get(groupName);
	}
}
