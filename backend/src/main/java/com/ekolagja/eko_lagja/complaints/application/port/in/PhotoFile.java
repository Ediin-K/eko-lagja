package com.ekolagja.eko_lagja.complaints.application.port.in;

public record PhotoFile(String fileName, String contentType, byte[] content) {
}
