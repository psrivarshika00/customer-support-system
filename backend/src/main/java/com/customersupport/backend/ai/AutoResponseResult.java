package com.customersupport.backend.ai;

public record AutoResponseResult(boolean answered, String replyBody) {

	private static final AutoResponseResult NOT_ANSWERED = new AutoResponseResult(false, null);

	public static AutoResponseResult notAnswered() {
		return NOT_ANSWERED;
	}

	public static AutoResponseResult answered(String replyBody) {
		return new AutoResponseResult(true, replyBody);
	}

}
