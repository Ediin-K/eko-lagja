package com.ekolagja.eko_lagja.complaints.application.port.in;

public interface AddInternalNoteUseCase {

	void addInternalNote(Long complaintId, String text);
}
