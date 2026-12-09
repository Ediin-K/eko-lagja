package com.ekolagja.eko_lagja.polls.application.port.in;

import java.util.UUID;

import com.ekolagja.eko_lagja.polls.domain.Poll;

public interface ClosePoll {

    Poll closePoll(UUID pollId);
}