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

    private int calculateSymptomScore(int days, int baseScore, int perDayBonus, int maxScore) {
        if (days <= 0) return 0;
        int score = baseScore + (days - 1) * perDayBonus;
        return Math.min(score, maxScore);
    }

    private int calculateAgeGroupScore(String ageGroup) {
        if (ageGroup == null) return 0;
        switch (ageGroup) {
            case "0-17":
                return 5;
            case "18-44":
                return 0;
            case "45-64":
                return 10;
            case "65+":
                return 25;
            default:
                return 0;
        }
    }

    private String getSymptomDescription(String name, int days) {
        if (days <= 0) return null;
        return name + "（" + days + "天）";
    }

    @PostMapping("/check")
    public CheckResult check(@RequestBody CheckRequest request) {
        int score = 0;
        List<String> symptomDetails = new ArrayList<>();

        int feverScore = calculateSymptomScore(request.getFeverDays(), 30, 5, 70);
        if (feverScore > 0) {
            score += feverScore;
            symptomDetails.add(getSymptomDescription("发热", request.getFeverDays()));
        }

        int coughScore = calculateSymptomScore(request.getCoughDays(), 20, 3, 45);
        if (coughScore > 0) {
            score += coughScore;
            symptomDetails.add(getSymptomDescription("咳嗽", request.getCoughDays()));
        }

        int fatigueScore = calculateSymptomScore(request.getFatigueDays(), 10, 2, 25);
        if (fatigueScore > 0) {
            score += fatigueScore;
            symptomDetails.add(getSymptomDescription("乏力", request.getFatigueDays()));
        }

        int soreThroatScore = calculateSymptomScore(request.getSoreThroatDays(), 8, 2, 20);
        if (soreThroatScore > 0) {
            score += soreThroatScore;
            symptomDetails.add(getSymptomDescription("咽痛", request.getSoreThroatDays()));
        }

        int runnyNoseScore = calculateSymptomScore(request.getRunnyNoseDays(), 5, 1, 15);
        if (runnyNoseScore > 0) {
            score += runnyNoseScore;
            symptomDetails.add(getSymptomDescription("流涕", request.getRunnyNoseDays()));
        }

        int dyspneaScore = calculateSymptomScore(request.getDyspneaDays(), 40, 10, 90);
        if (dyspneaScore > 0) {
            score += dyspneaScore;
            symptomDetails.add(getSymptomDescription("呼吸困难", request.getDyspneaDays()));
        }

        if (request.isHasChronicDisease()) {
            score += 20;
            symptomDetails.add("有基础病");
        }

        int ageScore = calculateAgeGroupScore(request.getAgeGroup());
        if (ageScore > 0) {
            score += ageScore;
        }

        if (request.isCloseContact()) {
            score += 35;
            symptomDetails.add("近7天有密切接触史");
        }

        String level;
        List<String> suggestions = new ArrayList<>();
        
        if (!symptomDetails.isEmpty()) {
            suggestions.add("症状明细：" + String.join("、", symptomDetails));
        }

        if (score >= 90) {
            level = "极高风险";
            suggestions.add("立即进行抗原/核酸检测，并尽快就医。");
            suggestions.add("严格居家隔离，避免与他人接触。");
            suggestions.add("密切监测生命体征，如呼吸困难加重请紧急就医。");
        } else if (score >= 60) {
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
                "均衡饮食和规律睡眠有助于提升免疫力。",
                "老年人和有基础病者属于高风险人群，需特别注意防护。",
                "如出现呼吸困难、持续高热等重症症状，请立即就医。"
        );
    }
}
