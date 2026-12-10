package com.ekolagja.eko_lagja.help.application.port.in;

import java.util.List;

import com.ekolagja.eko_lagja.help.domain.HelpPost;

public interface ListHelpPosts {

    List<HelpPost> listAll();
}