package com.bankmind.quality;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryFeedbackRepository {
    private final ConcurrentHashMap<String, UserFeedback> feedbackByUserAndMessage = new ConcurrentHashMap<>();

    public UserFeedback save(UserFeedback feedback) {
        String key = feedback.userId() + ":" + feedback.messageId();
        feedbackByUserAndMessage.put(key, feedback);
        return feedback;
    }

    public List<UserFeedback> findAll() {
        return List.copyOf(feedbackByUserAndMessage.values());
    }

    public synchronized void clear() {
        feedbackByUserAndMessage.clear();
    }
}
