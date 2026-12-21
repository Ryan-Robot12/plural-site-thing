package managers;

import core.Alter;
import edu.ncsu.csc316.dsa.map.Map;
import edu.ncsu.csc316.dsa.map.hashing.SeparateChainingHashMap;
import edu.ncsu.csc316.dsa.set.HashSet;
import edu.ncsu.csc316.dsa.set.Set;

public class RoleManager {

	private Map<String, Set<Alter>> rolesToAlters;
	private Set<String> uniqueRoles;
	
	public RoleManager() {
		this(new SeparateChainingHashMap<String, Set<Alter>>(), new HashSet<String>());
	}
	
	public RoleManager(Map<String, Set<Alter>> initialRoles, Set<String> uniqueRoles) {
		this.rolesToAlters = initialRoles;
		this.uniqueRoles = uniqueRoles;
	}
	
	public Map<String, Set<Alter>> getRolesMap() {
		return rolesToAlters;
	}
	
	public Set<String> getUniqueRoles() {
		return uniqueRoles;
	}

	public boolean addRole(String role) {
		if (uniqueRoles.contains(role)) {
			return false;
		}
		uniqueRoles.add(role);
		rolesToAlters.put(role, new HashSet<Alter>());
		// TODO: IO
		return true;
	}

	public boolean removeRole(String role) {
		if (!uniqueRoles.contains(role)) {
			return false;
		}
		uniqueRoles.remove(role);
		rolesToAlters.remove(role);
		return true;
	}

	public boolean addAlterToRole(Alter alter, String role) {
		if (uniqueRoles.contains(role)) {
			return false;
		}
		Set<Alter> altersInRole = rolesToAlters.get(role);
		if (altersInRole == null) {
			rolesToAlters.put(role, new HashSet<Alter>());
			altersInRole = rolesToAlters.get(role);
		}
		altersInRole.add(alter);
		return true;
	}

	public boolean removeAlterFromRole(Alter alter, String role) {
		if (uniqueRoles.contains(role)) {
			return false;
		}
		Set<Alter> altersInRole = rolesToAlters.get(role);
		if (altersInRole == null) {
			rolesToAlters.put(role, new HashSet<Alter>());
			altersInRole = rolesToAlters.get(role);
		}
		altersInRole.remove(alter);
		return true;
	}
}
