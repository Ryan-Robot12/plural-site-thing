package data;

public enum FrontStatus {
	/**
	 * The alter is currently fronting
	 */
	FRONTING,
	/**
	 * The alter is currently co-fronting
	 */
	COFRONTING,
	/**
	 * The alter is currently co-con
	 */
	COCON,
	/**
	 * The alter is currently exerting passive influence
	 */
	PASSIVE_INFLUENCE,
	/**
	 * The alter is not currently at front
	 */
	NONE
}
