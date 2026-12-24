package data;

import java.io.File;

/**
 * Helper class to represent an attachment, and whether or not it has been deleted yet
 */
public class Attachment implements Comparable<Attachment> {
	/**
	 * How many attachments are there \_(._.)_/
	 */
	public static int attachmentNum = 0;
	
	/**
	 * What is the path to this attachment's file?
	 */
	private String filepath;
	/**
	 * What is the ID of this attachment?
	 */
	private int id;
	/**
	 * has this attachment been deleted?
	 * used when data is being saved to disk to skip saving this one 
	 * and delete the attached file
	 */
	private boolean deleted;
	
	/**
	 * Creates a new Attachment
	 * @param filepath RELATIVE path to the given file
	 * @param id the ID of this attachment
	 */
	public Attachment(String filepath, int id) {
		this.filepath = filepath;
		this.id = id;
		this.deleted = false;
		Attachment.attachmentNum++;
	}
	
	/**
	 * Returns true if the filepath this attachment is linked to exists
	 * @return True if the file exists and is not a directory or otherwise not a file
	 */
	public boolean fileExists() {
		File file = new File(this.filepath);
		this.deleted = !(file.exists() && file.isFile());
		return !this.deleted;
	}
	
	/**
	 * Gets the filepath of this image
	 * @return the path to the relevant file
	 */
	public String getFilepath() {
		return filepath;
	}

	/**
	 * Gets the ID of this attachment
	 * @return ID of this attachment
	 */
	public int getId() {
		return id;
	}
	
	/**
	 * Marks this attachment as deleted and attempts to delete the linked file on disk.
	 * Catches a SecurityException if it happens.
	 * @return true if successful (file doesnt exist or was deleted successfully), false if not or SecurityException is thrown
	 */
	public boolean delete() {
		this.deleted = true;
		if (!fileExists()) {
			return true;
		}
		File toDelete = new File(this.filepath);
		try {
			return toDelete.delete();
		} catch (SecurityException err) {
			this.deleted = false;
			return false;
		}
	}
	
	/**
	 * Checks if this attachment has been deleted
	 * @return True the linked file has been deleted OR this attachment has been marked as deleted
	 */
	public boolean isDeleted() {
		return this.deleted || !this.fileExists();
	}
	
	@Override
	public boolean equals(Object other) {
		if (!(other instanceof Attachment)) {
			return false;
		}
		Attachment o = (Attachment)other;
		return o.getId() == this.getId() && o.getFilepath().equals(this.getFilepath());
	}

	@Override
	public int compareTo(Attachment o) {
		return this.getId() > o.getId() ? 1 : this.getId() < o.getId() ? -1 : 0;
	}
}
