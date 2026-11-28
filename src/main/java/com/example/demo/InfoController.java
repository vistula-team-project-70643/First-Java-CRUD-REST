package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class InfoController {

	@GetMapping("/api/info")
	public Map<String, String> getInfo() {
		Map<String, String> info = new LinkedHashMap<>();
		info.put("studentId", "70643");
		info.put("applicationName", "First-Java-CRUD-REST");
		info.put("version", "1.0.0");
		return info;
	}
}