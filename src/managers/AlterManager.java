package managers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import core.Alter;
import core.Chat;
import data.FrontEntry;
import data.Relationship;
import edu.ncsu.csc316.dsa.graph.Graph;

/**
 * Class for managing a single system's alters and interactions
 */
public class AlterManager {
	private ChatManager chatManager;
	private FrontManager frontManager;
	private GenderManager genderManager;
	private GroupManager groupManager;
	private RelationshipManager relationshipManager;
	private RoleManager roleManager;
	private Map<String, Alter> alters;
	
	/**
	 * Constructs a new empty AlterManager
	 */
	public AlterManager() {
		this(new ArrayList<Alter>());
	}
	
	/**
	 * Constructs a new AlterManager with only a given list of alters
	 * @param initialAlters initial alters in this system
	 */
	public AlterManager(List<Alter> initialAlters) {
		this(initialAlters, new ChatManager(), new FrontManager(), new GenderManager(), new GroupManager(),
				new RelationshipManager(), new RoleManager());
	}
	
	// TODO: allow for passing lists to all
	/**
	 * 
	 * @param initialAlters
	 * @param initialChats
	 * @param frontStatuses
	 * @param frontHistory
	 * @param initialGenders
	 * @param initialGroups
	 * @param initialRelationships
	 * @param initialRoles
	 */
	public AlterManager(List<Alter> initialAlters, List<Chat> initialChats, 
							Map<Alter, FrontEntry> frontStatuses, Map<Alter, List<FrontEntry>> frontHistory, 
							Map<String, Set<Alter>> initialGenders, Map<String, Set<Alter>> initialGroups,
							Graph<Alter, Relationship> initialRelationships, Map<String, Set<Alter>> initialRoles) {
		this(initialAlters, new ChatManager(initialChats), new FrontManager(frontStatuses, new FrontHistoryManager(frontHistory)), 
				new GenderManager(initialGenders), new GroupManager(initialGroups), new RelationshipManager(initialRelationships), new RoleManager(initialRoles));
	}
	
	/**
	 * Constructs a new AlterManager with all of the given data:
	 * @param initialAlters List of initial alters
	 * @param chatManager Manager for chats between alters
	 * @param frontManager Manager for current and past front entries
	 * @param genderManager Manager for sorting by gender.
	 * @param groupManager Manager for alter groups
	 * @param relationshipManager Manager for relationships between alters
	 * @param roleManager Manager for alter roles
	 */
	public AlterManager(List<Alter> initialAlters, ChatManager chatManager, FrontManager frontManager,
							GenderManager genderManager, GroupManager groupManager, RelationshipManager relationshipManager,
							RoleManager roleManager) {
		alters = new HashMap<String, Alter>();
		for (Alter alter : initialAlters) {
			alters.put(alter.getAlterID(), alter);
		}
		this.chatManager = chatManager;
		this.frontManager = frontManager;
		this.genderManager = genderManager;
		this.groupManager = groupManager;
		this.relationshipManager = relationshipManager;
		this.roleManager = roleManager;
	}
	
	// -----
	// ChatManager
	// -----

	// -----
	// Util functions
	// -----
	/**
	 * Adds an alter to the map
	 * @param alter alter to add
	 * @return True if the alter was not previously in the map
	 */
	public boolean addAlter(Alter alter) {
		return alters.put(alter.getAlterID(), alter) == null;
	}
	
	/**
	 * Removes an alter from the map
	 * @param alterid ID of the alter to remove
	 * @return True if the alter was in the map
	 */
	public boolean removeAlter(String alterid) {
		return alters.remove(alterid) != null;
	}

	/**
	 * Removes an alter from the map
	 * @param alter the alter to remove
	 * @return True if the alter was in the map
	 */
	public boolean removeAlter(Alter alter) {
		return this.removeAlter(alter.getAlterID());
	}
	
	/**
	 * Gets an alter by the given alter ID
	 * @param alterid ID of the alter to get
	 * @return the alter, or null
	 */
	public Alter findAlterById(String alterid) {
		return alters.get(alterid);
	}
	
	/**
	 * Checks if the given alter is in this system
	 * @param alterID ID to check
	 * @return True if the alter is in this system
	 */
	public boolean isAlterInSystem(String alterID) {
		return alters.get(alterID) != null;
	}

	/**
	 * Gets the Set of all alter IDs that are in this system.
	 * @return Set[String] of alter IDs
	 */
	public Set<String> getAlterIDs() {
		return alters.keySet();
	}
	
	/**
	 * Gets all alters in this system
	 * @return Collection[Alter] of alters
	 */
	public Collection<Alter> getAlters() {
		return alters.values();
	}
}
