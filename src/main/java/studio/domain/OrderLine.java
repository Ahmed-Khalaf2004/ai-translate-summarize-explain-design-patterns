package studio.domain;

import studio.service.AiService;

/** One service with the text it should work on. */
public record OrderLine(AiService service, String input) { }
