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
	 * Constructs a new, empty RoleManager
	 */
	public RoleManager() {
		this(new HashMap<String, Set<Alter>>());
	}
	
	/**
	 * Constructs a new RoleManager with the given intial role mappings and unique roles
	 * @param initialRoles initial roles
	 */
	public RoleManager(Map<String, Set<Alter>> initialRoles) {
		this.rolesToAlters = initialRoles;
	}
	
	/**
	 * Returns the Map of roleName:Set<Alter>
	 * @return Map<String, Set<Alter>> of roles
	 */
	public Map<String, Set<Alter>> getRolesMap() {
		return rolesToAlters;
	}
	
	/**
	 * Gets the unique roles
	 * @return a Set of role names
	 */
	public Set<String> getUniqueRoles() {
		return rolesToAlters.keySet();
	}

	/**
	 * Adds a new role
	 * @param role role name
	 * @return false if the role already exists, true if adding the new role is successful
	 */
	public boolean addRole(String role) {
		if (rolesToAlters.get(role) != null) {
			return false;
		}
		rolesToAlters.put(role, new HashSet<Alter>());
		// TODO: IO lol
		return true;
	}

	/**
	 * Removes a role from the map
	 * @param role role to remove
	 * @return true if the role existed, false if not
	 */
	public boolean removeRole(String role) {
		if (rolesToAlters.get(role) == null) {
			return false;
		}
		rolesToAlters.remove(role);
		return true;
	}

	/**
	 * Adds an alter to a given role, creating the role if necessary
	 * @param alter the alter to add
	 * @param role the role to add the alter to
	 * @return true if the alter was already in that role
	 */
	public boolean addAlterToRole(Alter alter, String role) {
		Set<Alter> altersInRole = rolesToAlters.get(role);
		if (altersInRole == null) {
			rolesToAlters.put(role, new HashSet<Alter>());
			altersInRole = rolesToAlters.get(role);
		}
		return altersInRole.add(alter);
	}

	/**
	 * Removes an alter from the given role, creating the role if necessary
	 * @param alter the alter to remove
	 * @param role the role to remove the alter from
	 * @return true if the alter had that role
	 */
	public boolean removeAlterFromRole(Alter alter, String role) {
		Set<Alter> altersInRole = rolesToAlters.get(role);
		if (altersInRole == null) {
			return false;
		}
		return altersInRole.remove(alter);
	}
	
	public boolean isAlterInRole(Alter alter, String role) {
		Set<Alter> altersInRole = rolesToAlters.get(role);
		if (altersInRole == null) {
			return false;
		}
		return altersInRole.contains(alter);
	}
	
	public Set<Alter> getAltersInRole(String role) {
		return rolesToAlters.get(role);
	}
	
	public boolean roleExists(String role) {
		return rolesToAlters.get(role) != null;
	}
}
