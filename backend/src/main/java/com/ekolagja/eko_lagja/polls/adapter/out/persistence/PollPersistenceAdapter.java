package com.ekolagja.eko_lagja.polls.adapter.out.persistence;

import org.springframework.stereotype.Component;
import org.springframework.dao.DataIntegrityViolationException;

import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.in.PollConflictException;
import com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity.PollEntity;
import com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity.PollOptionEntity;
import com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity.VoteEntity;
import com.ekolagja.eko_lagja.polls.adapter.out.persistence.repository.PollRepository;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

@Component
public class PollPersistenceAdapter implements Polls {

    private final PollRepository pollRepository;

    public PollPersistenceAdapter(PollRepository pollRepository) {
        this.pollRepository = pollRepository;
    }

    @Override
    public Optional<Poll> findById(UUID pollId) {

        return pollRepository.findById(pollId)
                .map(entity -> {

                    var options = entity.getOptions().stream()
                            .map(option -> new PollOption(
                                    option.getId(),
                                    option.getText()
                            ))
                            .toList();

                    var votes = entity.getVotes().stream()
                            .map(vote -> new Vote(
                                    vote.getId(),
                                    vote.getPoll().getId(),
                                    vote.getOption().getId(),
                                    vote.getResidentId(),
                                    vote.getVotedAt()
                            ))
                            .toList();

                    return new Poll(
                            entity.getId(),
                            entity.getQuestion(),
                            entity.getDescription(),
                            entity.getStartDate(),
                            entity.getEndDate(),
                            entity.isAnonymous(),
                            options,
                            votes
                    );
                });
    }

    @Override
    public List<Poll> findAll() {
        return pollRepository.findAllByOrderByStartDateDesc().stream()
                .map(entity -> findById(entity.getId()).orElseThrow())
                .toList();
    }

    @Override
    public Poll save(Poll poll) {

        PollEntity entity = new PollEntity(
                poll.getId(),
                poll.getQuestion(),
                poll.getDescription(),
                poll.getStartDate(),
                poll.getEndDate(),
                poll.isAnonymous()
        );

        poll.getOptions().forEach(option -> {

            PollOptionEntity optionEntity = new PollOptionEntity(
                    option.getId(),
                    option.getText(),
                    entity
            );

            entity.addOption(optionEntity);
        });

        poll.getVotes().forEach(vote -> {

            PollOptionEntity optionEntity = entity.getOptions().stream()
                    .filter(option -> option.getId().equals(vote.getOptionId()))
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalArgumentException("Vote option not found.")
                    );

            VoteEntity voteEntity = new VoteEntity(
                    vote.getId(),
                    entity,
                    optionEntity,
                    vote.getResidentId(),
                    vote.getVotedAt()
            );

            entity.addVote(voteEntity);
        });

        try {
            pollRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException exception) {
            throw new PollConflictException("ALREADY_VOTED");
        }

        return poll;
    }
}
