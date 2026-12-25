package ru.learningplatform.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ru.learningplatform.dto.QuizDto.AnswerOptionRequest;
import ru.learningplatform.dto.QuizDto.AnswerRequest;
import ru.learningplatform.dto.QuizDto.QuestionRequest;
import ru.learningplatform.entity.AnswerOption;
import ru.learningplatform.entity.Question;

final class QuizGrader {
    private QuizGrader() {
    }

    static void checkOptions(QuestionRequest question) {
        long correct = question.options().stream().filter(AnswerOptionRequest::correct).count();
        if (correct != 1) {
            throw ApiException.invalid("У вопроса должен быть ровно один правильный ответ");
        }
        long distinct = question.options().stream()
                .map(o -> o.text().strip()).distinct().count();
        if (distinct != question.options().size()) {
            throw ApiException.invalid("Варианты ответа не должны повторяться");
        }
    }

    static int score(List<Question> questions, List<AnswerRequest> answers) {
        Map<Long, Long> selected = new HashMap<>();
        for (AnswerRequest answer : answers) {
            if (selected.put(answer.questionId(), answer.optionId()) != null) {
                throw ApiException.invalid("На один вопрос получено несколько ответов");
            }
        }

        int score = 0;
        for (Question question : questions) {
            Long optionId = selected.remove(question.getId());
            if (optionId == null) {
                throw ApiException.invalid("В тесте остались вопросы без ответа");
            }
            AnswerOption option = question.getOptions().stream()
                    .filter(o -> o.getId().equals(optionId))
                    .findFirst()
                    .orElseThrow(() -> ApiException.invalid("Вариант ответа не относится к вопросу"));
            if (option.isCorrect()) {
                score++;
            }
        }
        if (!selected.isEmpty()) {
            throw ApiException.invalid("Вопрос не относится к тесту");
        }
        return score;
    }
}
