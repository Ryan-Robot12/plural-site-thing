package data;

public enum FrontStatus {
	/**
	 * The alter is currently fronting
	 */
	CURRENTLY_FRONTING,
	/**
	 * The alter is currently co-fronting
	 */
	CURRENTLY_COFRONTING,
	/**
	 * The alter is currently co-con
	 */
	CURRENTLY_COCON,
	/**
	 * The alter is currently exerting passive influence
	 */
	CURRENTLY_PASSIVE,
	/**
	 * The alter is not currently at front
	 */
	NONE
}
