package managers;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

import core.Alter;

public class RoleManager {
	/**
	 * Mapping of roles:alters with those roles
	 */
	private Map<String, Set<Alter>> rolesToAlters;
	/**
	 * Set of roles (uniqueness!)
	 */
	private Set<String> uniqueRoles;

	/**
	 * Constructs a new, empty RoleManager
	 */
	public RoleManager() {
		this(new HashMap<String, Set<Alter>>());
	}
	
	/**
	 * Constructs a new RoleManager with the given intial role mappings and unique roles
	 * @param initialRoles initial roles
	 * @param uniqueRoles
	 */
	public RoleManager(Map<String, Set<Alter>> initialRoles) {
		this.rolesToAlters = initialRoles;
		this.uniqueRoles = initialRoles.keySet();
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
