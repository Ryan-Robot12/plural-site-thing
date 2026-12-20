package managers;

import java.util.*;

import data.Alter;

public class GroupManager {

	private Map<String, List<Alter>> groups;

	public GroupManager(Map<String, List<Alter>> initialGroups) {
		this.groups = initialGroups;
	}

	public void createGroup(String name) {
		groups.put(name, new ArrayList<Alter>());
	}

	public List<Alter> removeGroup(String name) {
		return groups.remove(name);
	}

	public boolean addAlterToGroup(String groupName, Alter alter) {
		List<Alter> group = groups.get(groupName);
		if (group == null) {
			return false;
		}
		group.addLast(alter);
		return true;
	}

	public boolean removeAlterFromGroup(String groupName, Alter alter) {
		List<Alter> group = groups.get(groupName);
		if (group == null) {
			return false;
		}
		return group.remove(alter);
	}

	public Iterable<String> getGroups() {
		return groups.keySet();
	}

	public List<Alter> getAltersInGroup(String groupName) {
		return groups.remove(groupName);
	}

}
