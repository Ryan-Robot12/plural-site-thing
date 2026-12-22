package data;

/**
 * Helper class. Pretty boring
 */
public class Relationship {
	/**
	 * The type of this relationship
	 */
	private String relationshipType;

	/**
	 * Creates a new relationship
	 * @param type the type of this relationship
	 */
	public Relationship(String type) {
		relationshipType = type;
	}
	
	/**
	 * Gets the type of this relationship
	 * @return
	 */
	public String getType() {
		return relationshipType;
	}
}
