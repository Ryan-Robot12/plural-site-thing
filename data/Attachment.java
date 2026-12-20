package data;

public class Attachment implements Comparable<Attachment> {
	public static int attachmentNum = 0;
	
	private String filepath;
	private int id;
	private boolean deleted;
	
	public Attachment(String filepath, int id) {
		this.filepath = filepath;
		this.id = id;
		this.deleted = false;
	}
	
	public String getFilepath() {
		return filepath;
	}

	public int getId() {
		return id;
	}
	
	public void delete() {
		this.deleted = true;
	}
	
	public boolean isDeleted() {
		return this.deleted;
	}

	@Override
	public int compareTo(Attachment o) {
		return this.getId() > o.getId() ? 1 : this.getId() < o.getId() ? -1 : 0;
	}
}
