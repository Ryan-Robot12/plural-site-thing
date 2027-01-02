package core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import data.JournalEntry;
import data.Attachment;

import java.awt.Color;
import java.io.File;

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
	// i'm not writing comments for all these
	// this should all be self explanatory:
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
				new Color(0, 0, 0), new HashMap<String, String>(), false, new Journal());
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
					Color color, Map<String, String> extraFields, boolean archived, Journal journal) {
		this.systemID = systemID;
		this.alterID = alterID;
		setFirst(firstName);
		setLast(lastName);
		setAge(age);
		setRoles(roles);
		setPronouns(pronouns);
		setNote(note);
		setImages(images);
		setColor(color);
		this.extraFields = extraFields;
		this.archived = archived;
		this.journal = journal;
		this.journal.setAlter(this);
		this.deleted = false;
	}
	
	/**
	 * Makes a new entry in this alter's journal
	 * @param entry the user's entry
	 */
	public void addJournalEntry(String title, String entry) {
		journal.makeEntry(title, entry);
	}
	
	/**
	 * Makes a new entry in this alter's journal
	 * @param entry the user's entry
	 * @param attachments a list of attachments in this entry
	 */
	public void makeEntry(String title, String entry, List<String> attachmentPaths) {
		journal.makeEntry(title, entry, attachmentPaths);
	}
	
	/**
	 * Archives this alter's journal
	 */
	public void archiveJournal() {
		journal.archive();
	}
	
	/**
	 * Checks if this alter's journal is deleted
	 * @return true if it is
	 */
	public boolean isJournalArchived() {
		return this.journal.isArchived();
	}
	
	/**
	 * Unarchives this alter's journal
	 */
	public void unarchiveJournal() {
		journal.unarchive();
	}
	
	/**
	 * Deletes this alter's journal
	 */
	public void deleteJournal() {
		journal.delete();
	}
	
	/**
	 * Checks if this alter's journal has been marked as deleted
	 * @return true if it has been
	 */
	public boolean isJournalDeleted() {
		return this.journal.isDeleted();
	}
	
	/**
	 * Gets and returns this alter's journal, or null
	 * @return Journal object, or null
	 */
	public Journal getJournal() {
		return this.journal;
	}
	
	/**
	 * Gets and returns an Iterable object of JournalEntries, most recent first
	 * @return Iterable<JournalEntry> or null
	 */
	public Iterable<JournalEntry> getJournalEntries() {
		return journal.getAllEntries().reversed();
	}
	
	/**
	 * Marks a journal entry as deleted
	 * @param entry entry to delete
	 * @return true if success
	 */
	public boolean deleteJournalEntry(JournalEntry entry) {
		return journal.deleteEntry(entry);
	}
	
	/**
	 * Marks a journal entry as deleted
	 * @param entryID ID of the entry to delete
	 * @return true if success
	 */
	public boolean deleteJournalEntry(int entryID) {
		return journal.deleteEntry(entryID);
	}
	
	/**
	 * Gets this alter's system ID
	 * @return system ID
	 */
	public String getSystemID() {
		return systemID;
	}
	/**
	 * Gets this alter's ID
	 * @return alter ID
	 */
	public String getAlterID() {
		return alterID;
	}

	/**
	 * Gets the first name of this alter
	 * @return first name
	 */
	public String getFirstName() {
		return firstName;
	}

	/**
	 * Sets the first name of this alter
	 * param fname first name
	 */
	public void setFirst(String fname) {
		this.firstName = fname;
	}

	/**
	 * Gets the last name of this alter
	 * @return last name
	 */
	public String getLastName() {
		return lastName;
	}

	/**
	 * Sets the last name of this alter
	 * param lname last name
	 */
	public void setLast(String lname) {
		this.lastName = lname;
	}

	/**
	 * Gets the age of this alter
	 * @return age
	 */
	public int getAge() {
		return age;
	}

	/**
	 * Sets the age of this alter
	 * param age the age
	 */
	public void setAge(int age) {
		this.age = age;
	}

	/**
	 * Gets the roles this alter has
	 * @return List<String> of roles
	 */
	public List<String> getRoles() {
		return roles;
	}

	/**
	 * Sets the roles this alter has
	 * @param roles List<String> of roles
	 */
	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	/**
	 * Gets the pronouns this alter has
	 * @return List<String> of pronouns
	 */
	public List<String> getPronouns() {
		return pronouns;
	}

	/**
	 * Sets the pronouns this alter has
	 * @param pronouns List<String> of pronouns
	 */
	public void setPronouns(List<String> pronouns) {
		this.pronouns = pronouns;
	}

	/**
	 * Gets the note this alter has
	 * @return the alter's note
	 */
	public String getNote() {
		return note;
	}

	/**
	 * Sets the note this alter has
	 * @param note the alter's note
	 */
	public void setNote(String note) {
		this.note = note;
	}

	/**
	 * Gets the Map of images associated with this alter
	 * @return Map[String imageType, String filepath]
	 */
	public Map<String, String> getImagePaths() {
		return images;
	}

	/**
	 * Sets the Map of images associated with this alter
	 * @return Map[String imageType, String filepath]
	 */
	public void setImages(Map<String, String> imgpaths) {
		this.images = imgpaths;
	}

	/**
	 * Gets the color of this alter's profile page
	 * @return Color object
	 */
	public Color getColor() {
		return color;
	}

	/**
	 * Sets the color of this alter's profile page
	 * @param color Color object to represent the alter's profile
	 */
	public void setColor(Color color) {
		this.color = color;
	}

	/**
	 * Gets the Map of extra fields associated with this alter
	 * @return Map[fieldName, value]
	 */
	public Map<String, String> getExtraFields() {
		return extraFields;
	}
	
	/**
	 * Adds a field to this alter
	 * @param field field name
	 * @param value value of the field
	 * @return old value, or null
	 */
	public String addField(String field, String value) {
		return extraFields.put(field, value);
	}

	/**
	 * Gets a field value of this alter
	 * @param field field name
	 * @return the field value, or null
	 */
	public String getField(String field) {
		return extraFields.get(field);
	}

	/**
	 * Updates an existing field associated with this alter
	 * @param field field name
	 * @param value value of the field
	 * @return old value, or null
	 */
	public String updateField(String field, String value) {
		return extraFields.put(field, value);
	}

	/**
	 * Removes a field value of this alter
	 * @param field field name
	 * @return the removed field's value, or null
	 */
	public void removeField(String field) {
		extraFields.remove(field);
	}

	/**
	 * Checks if this alter has been marked as deleted
	 * @return True if it has
	 */
	public boolean isDeleted() {
		return deleted;
	}
	
	/**
	 * Helper function to delete files
	 * @param path file path to attempt to delete
	 */
	private void deleteFile(String path) {
		File file = new File(path);
		if (!file.exists() || !file.isFile()) {
			return;
		}
		try {
			file.delete();
		} catch (SecurityException err) {}
	}

	/**
	 * Marks this alter as deleted and attempts to delete all associated files
	 */
	public void delete() {
		this.deleted = true;
		for (String filepath : this.images.values()) {
			this.deleteFile(filepath);
		}
	}

	/**
	 * Checks if this alter has been marked as archived
	 * @return True if it has
	 */
	public boolean isArchived() {
		return archived;
	}
	
	/**
	 * Marks this alter as archived
	 */
	public void archive() {
		this.archived = true;
	}
	
	/**
	 * Marks this alter as unarchived
	 */
	public void unarchive() {
		this.archived = false;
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
