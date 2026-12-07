package com.ekolagja.eko_lagja.polls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.polls.domain.PollOption;

class PollOptionTest {

    @Test
    void optionMustHaveText() {
        assertThrows(IllegalArgumentException.class, () ->
                new PollOption("")
        );
    }

    @Test
    void optionMustNotContainOnlySpaces() {
        assertThrows(IllegalArgumentException.class, () ->
                new PollOption("   ")
        );
    }

    @Test
    void optionMustTrimText() {
        PollOption option = new PollOption("  Po  ");

        assertEquals("Po", option.getText());
    }

    @Test
    void eachOptionMustHaveUniqueId() {
        PollOption option1 = new PollOption("Po");
        PollOption option2 = new PollOption("Jo");

        assertNotEquals(option1.getId(), option2.getId());
    }

    @Test
    void optionMustHaveId() {
        PollOption option = new PollOption("Po");

        assertNotNull(option.getId());
    }
}