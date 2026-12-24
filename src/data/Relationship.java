package data;

import core.Alter;

/**
 * Helper class. Pretty boring
 */
public class Relationship {
	/**
	 * The type of this relationship
	 */
	private String relationshipType;
	private Alter alter1;
	private Alter alter2;

	/**
	 * Creates a new relationship
	 * @param type the type of this relationship
	 */
	public Relationship(Alter alter1, Alter alter2, String type) {
		this.alter1 = alter1;
		this.alter2 = alter2;
		relationshipType = type;
	}
	
	/**
	 * Gets the type of this relationship
	 * @return
	 */
	public String getType() {
		return relationshipType;
	}
	
	public Alter getAlter1() {
		return alter1;
	}

	public Alter getAlter2() {
		return alter2;
	}
}
