package pluralsite.data;

public class Relationship {
	private String relationshipType;

	public Relationship(String type) {
		relationshipType = type;
	}
	
	public String getType() {
		return relationshipType;
	}
}
