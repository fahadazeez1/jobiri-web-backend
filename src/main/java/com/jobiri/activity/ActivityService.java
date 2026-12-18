package com.jobiri.activity;

import com.jobiri.common.ConstantExtension;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;

    public List<Activity> findLatest() {
        return activityRepository.findByOrderByAtDesc(Limit.of(ConstantExtension.MAX_ACTIVITIES));
    }

    public Activity log(String icon, String tone, String text, String candidateId) {
        Activity activity = new Activity();
        activity.setIcon(icon);
        activity.setTone(tone);
        activity.setText(text);
        activity.setAt(Instant.now());
        activity.setCandidateId(candidateId);
        return activityRepository.save(activity);
    }
}
