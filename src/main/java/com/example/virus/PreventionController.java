package com.example.virus;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api")
public class PreventionController {

    private final List<CheckResult> history = new CopyOnWriteArrayList<>();

    @PostMapping("/check")
    public CheckResult check(@RequestBody CheckRequest request) {
        int score = 0;
        if (request.isFever()) {
            score += 35;
        }
        if (request.isCough()) {
            score += 25;
        }
        if (request.isFatigue()) {
            score += 15;
        }
        if (request.isCloseContact()) {
            score += 35;
        }

        String level;
        List<String> suggestions = new ArrayList<>();
        if (score >= 60) {
            level = "高风险";
            suggestions.add("尽快进行抗原/核酸检测。");
            suggestions.add("减少外出并单独房间休息。");
            suggestions.add("持续监测体温，必要时联系医生。");
        } else if (score >= 30) {
            level = "中风险";
            suggestions.add("佩戴口罩并减少聚集。");
            suggestions.add("保持手卫生和居家通风。");
            suggestions.add("如症状加重，请及时就医。");
        } else {
            level = "低风险";
            suggestions.add("保持良好作息和饮食。");
            suggestions.add("在人群密集场所佩戴口罩。");
            suggestions.add("坚持手卫生和环境清洁。");
        }

        String name = request.getName() == null || request.getName().isBlank() ? "匿名用户" : request.getName().trim();
        CheckResult result = new CheckResult(name, level, score, suggestions, LocalDateTime.now());
        history.add(0, result);
        if (history.size() > 20) {
            history.remove(history.size() - 1);
        }
        return result;
    }

    @GetMapping("/history")
    public List<CheckResult> history() {
        return history;
    }

    @GetMapping("/tips")
    public List<String> tips() {
        return List.of(
                "勤洗手，避免用手触摸眼口鼻。",
                "室内每天通风 2-3 次，每次 20 分钟以上。",
                "出现发热、咳嗽等症状时减少社交并做好防护。",
                "均衡饮食和规律睡眠有助于提升免疫力。"
        );
    }
}
