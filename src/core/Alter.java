package core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import data.JournalEntry;
import data.Attachment;

import java.awt.Color;

/**
 * Class to represent an alter and all relevant data, including:
 * system ID
 * alter ID
 * first & last name
 * age
 * roles
 * pronouns
 * if deleted
 * if archived
 * the alter's journal
 * color (for profile stuff, e.g. red)
 * a map of images (e.g. {pfp: /path/to/pfp.png, banner: path/to/banner.jpg})
 * a note to be displayed on the alter's profile
 * a map of extra fields (e.g. {trigger: oreos, likes: oreos})
 */
public class Alter {
	private String systemID;
	private String alterID;
	private String firstName;
	private String lastName;
	private int age;
	private List<String> roles;
	private List<String> pronouns;
	private String note;
	private Map<String, String> images;
	private Color color;
	private Map<String, String> extraFields;
	private boolean deleted;
	private boolean archived;
	private Journal journal;

	/**
	 * Creates a new blank alter with the given system ID and alter ID
	 * @param systemID the ID of the system this alter is a part of
	 * @param alterID the ID of this alter within that system
	 */
	public Alter(String systemID, String alterID) {
		this(systemID, alterID, "", "", 0, new ArrayList<String>(), new ArrayList<String>(), "", new HashMap<String, String>(),
				new Color(0, 0, 0), new HashMap<String, String>(), false, false, new Journal());
	}

	/**
	 * Creates a new blank alter with the given system ID and alter ID
	 * @param systemID the ID of the system this alter is a part of
	 * @param alterID the ID of this alter within that system
	 * @param firstName the alter's first name
	 * @param lastName the alter's last name
	 * @param age the alter's age
	 * @param roles the alter's roles
	 * @param pronouns the alter's pronouns
	 * @param note a note to be displayed on the alter's page
	 * @param images a map of type:path for the alter's images
	 * @param color the color displayed on the alter's profile
	 * @param extraFields any extra fields to display on the alter's profile
	 * @param deleted if this alter has been marked as deleted, but not yet deleted
	 * @param archived if this alter has been marked as archived
	 * @param journal this alter's journal
	 */
	public Alter(String systemID, String alterID, String firstName, String lastName, int age,
					List<String> roles, List<String> pronouns, String note, Map<String, String> images,
					Color color, Map<String, String> extraFields, boolean deleted, boolean archived, Journal journal) {
		setSystemID(systemID);
		setAlterID(alterID);
		setFirst(firstName);
		setLast(lastName);
		setAge(age);
		setRoles(roles);
		setPronouns(pronouns);
		setNote(note);
		setImages(images);
		setColor(color);
		this.extraFields = extraFields;
		setDeleted(deleted);
		setArchived(archived);
		this.journal = journal;
		this.journal.setAlter(this);
	}
	
	/**
	 * Makes a new entry in this alter's journal
	 * @param entry the user's entry
	 */
	public void addJournalEntry(String entry) {
		journal.makeEntry(entry);
	}
	
	/**
	 * Makes a new entry in this alter's journal
	 * @param entry the user's entry
	 * @param attachments a list of attachments in this entry
	 */
	public void makeEntry(String entry, List<String> attachmentPaths) {
		journal.makeEntry(entry, attachmentPaths);
	}
	
	public void archiveJournal() {
		journal.archive();
	}
	
	public boolean isJournalArchived() {
		return this.journal.isArchived();
	}
	
	public void unarchiveJournal() {
		journal.unarchive();
	}
	
	public void deleteJournal() {
		journal.delete();
	}
	
	public boolean isJournalDeleted() {
		return this.journal.isDeleted();
	}
	
	public Journal getJournal() {
		return this.journal;
	}
	
	public Iterable<JournalEntry> getJournalEntries() {
		return journal.getAllEntries();
	}
	
	public boolean deleteJournalEntry(JournalEntry entry) {
		return journal.deleteEntry(entry);
	}
	
	public boolean deleteJournalEntry(int entryID) {
		return journal.deleteEntry(entryID);
	}
	
	public String getSystemID() {
		return systemID;
	}

	public void setSystemID(String systemID) {
		this.systemID = systemID;
	}

	public String getAlterID() {
		return alterID;
	}

	public void setAlterID(String alterID) {
		this.alterID = alterID;
	}

	public String getFname() {
		return firstName;
	}

	public void setFirst(String fname) {
		this.firstName = fname;
	}

	public String getLname() {
		return lastName;
	}

	public void setLast(String lname) {
		this.lastName = lname;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public List<String> getRoles() {
		return roles;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	public List<String> getPronouns() {
		return pronouns;
	}

	public void setPronouns(List<String> pronouns) {
		this.pronouns = pronouns;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Map<String, String> getImgpaths() {
		return images;
	}

	public void setImages(Map<String, String> imgpaths) {
		this.images = imgpaths;
	}

	public Color getColor() {
		return color;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public Map<String, String> getExtraFields() {
		return extraFields;
	}
	
	public String addField(String field, String value) {
		return extraFields.put(field, value);
	}
	
	public String getField(String field) {
		return extraFields.get(field);
	}
	
	public String updateField(String field, String value) {
		return extraFields.put(field, value);
	}
	
	public void removeField(String field) {
		extraFields.remove(field);
	}

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public boolean isArchived() {
		return archived;
	}

	public void setArchived(boolean archived) {
		this.archived = archived;
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(alterID, systemID);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Alter other = (Alter) obj;
		return Objects.equals(alterID, other.alterID) && Objects.equals(systemID, other.systemID);
	}
	
	@Override
	public String toString() {
		return this.getClass().getSimpleName() + "<systemid=" + this.getSystemID() + ", alterid=" + this.getAlterID() + ">";
	}
}
