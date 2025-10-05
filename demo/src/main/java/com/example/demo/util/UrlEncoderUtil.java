package com.example.demo.util;

import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

public class UrlEncoderUtil {
	public static String encodeUrl(String value) {
		try {
			return URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
		} catch (UnsupportedEncodingException e) {
			System.out.println("URL ENCODING ERROR: " + e.getMessage());
			return value;
		}
	}
}
