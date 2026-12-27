package data;

import java.time.LocalDateTime;
import java.util.Objects;

import core.Alter;

/**
 * Helper class for managing front entries and history tracking
 */
public class FrontEntry {
	/**
	 * What time (server time) the alter started fronting
	 */
	public LocalDateTime start;
	/**
	 * What time (server time) the alter left front
	 */
	public LocalDateTime end;
	/**
	 * Who it was
	 */
	public Alter alter;
	/**
	 * Any notes (e.g. feeling, trigger, etc)
	 */
	public String note;
	/**
	 * Type (front, co-front, co-con, passive influence)
	 */
	public FrontStatus type;
	/**
	 * Whether or not this entry has been deleted
	 */
	public boolean isDeleted;
	
	/**
	 * Creates a new FrontEntry
	 * @param alter the alter at front
	 * @param type the type (front, co-front, co-con, passive influence)
	 * @param note any notes the user had
	 * @param id ID of this entry
	 */
	public FrontEntry(Alter alter, FrontStatus type, String note) {
		this(alter, type, note, LocalDateTime.now(), null);
	}

	/**

	 * Creates a new FrontEntry
	 * @param alter the alter at front
	 * @param type the type (front, co-front, co-con, passive influence)
	 * @param note any notes the user had
	 * @param start when (server time) the alter started fronting
	 * @param end when (server time) the alter left front
	 * @param id ID of this entry
	 */
	public FrontEntry(Alter alter, FrontStatus type, String note, LocalDateTime start, LocalDateTime end) {
		this.start = start;
		this.end = end;
		this.alter = alter;
		this.note = note;
		this.type = type;
	}
	
	public void delete() {
		this.isDeleted = true;
	}
	
	public boolean isDeleted() {
		return this.isDeleted;
	}
	
	private String typeString() {
		if (this.type == FrontStatus.NONE) {
			return "NONE";
		}
		if (this.type == FrontStatus.FRONTING) {
			return "FRONTING";
		}
		if (this.type == FrontStatus.COFRONTING) {
			return "COFRONTING";
		}
		if (this.type == FrontStatus.COCON) {
			return "COCON";
		}
		if (this.type == FrontStatus.PASSIVE_INFLUENCE) {
			return "PASSIVE_INFLUENCE";
		}
		return "ERR";
	}
	
	@Override
	public String toString() {
		return this.getClass().getSimpleName() + "<alter=" + this.alter + ", type=" + this.typeString() + ", note=" + this.note + ", start=" + this.start + ">";
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(alter, end, Boolean.valueOf(isDeleted), note, start, type);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		FrontEntry other = (FrontEntry) obj;
		return Objects.equals(alter, other.alter) && Objects.equals(end, other.end) && isDeleted == other.isDeleted
				&& Objects.equals(note, other.note) && Objects.equals(start, other.start) && type == other.type;
	}
}
