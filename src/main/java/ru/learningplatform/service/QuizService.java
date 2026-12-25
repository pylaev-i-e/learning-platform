package ru.learningplatform.service;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.QuizDto.AnswerOptionRequest;
import ru.learningplatform.dto.QuizDto.QuestionRequest;
import ru.learningplatform.dto.QuizDto.QuizRequest;
import ru.learningplatform.dto.QuizDto.QuizResponse;
import ru.learningplatform.dto.QuizDto.QuizSubmissionRequest;
import ru.learningplatform.dto.QuizDto.QuizSubmissionResponse;
import ru.learningplatform.entity.CourseModule;
import ru.learningplatform.entity.Question;
import ru.learningplatform.entity.Quiz;
import ru.learningplatform.entity.QuizSubmission;
import ru.learningplatform.entity.User;
import ru.learningplatform.repository.CourseModuleRepository;
import ru.learningplatform.repository.QuizRepository;
import ru.learningplatform.repository.QuizSubmissionRepository;

@Service
@Transactional(readOnly = true)
public class QuizService {
    private final CourseModuleRepository modules;
    private final QuizRepository quizzes;
    private final QuizSubmissionRepository results;
    private final CourseAccess access;

    public QuizService(CourseModuleRepository modules,
                       QuizRepository quizzes,
                       QuizSubmissionRepository results,
                       CourseAccess access) {
        this.modules = modules;
        this.quizzes = quizzes;
        this.results = results;
        this.access = access;
    }

    @Transactional
    public QuizResponse create(Long moduleId, QuizRequest input) {
        CourseModule module = modules.findById(moduleId)
                .orElseThrow(() -> ApiException.notFound("Модуль не найден"));
        access.checkCourseTeacher(module.getCourse(), input.teacherId());
        Quiz quiz = new Quiz(module, input.title().strip());
        module.getQuizzes().add(quiz);
        addQuestions(quiz, input.questions());
        return QuizResponse.from(quizzes.saveAndFlush(quiz));
    }

    public QuizResponse get(Long quizId) {
        return QuizResponse.from(findQuiz(quizId));
    }

    @Transactional
    public QuizResponse update(Long quizId, QuizRequest input) {
        Quiz quiz = findQuiz(quizId);
        access.checkCourseTeacher(quiz.getModule().getCourse(), input.teacherId());
        if (results.existsByQuizId(quizId)) {
            throw ApiException.conflict("После первой попытки тест нельзя изменить");
        }
        quiz.update(input.title().strip());
        quiz.getQuestions().clear();
        addQuestions(quiz, input.questions());
        // До сборки ответа Hibernate должен присвоить ID новым вопросам и вариантам.
        quizzes.flush();
        return QuizResponse.from(quiz);
    }

    @Transactional
    public void delete(Long quizId, Long teacherId) {
        Quiz quiz = findQuiz(quizId);
        access.checkCourseTeacher(quiz.getModule().getCourse(), teacherId);
        if (results.existsByQuizId(quizId)) {
            throw ApiException.conflict("У теста уже есть результаты");
        }
        quiz.getModule().getQuizzes().remove(quiz);
    }

    @Transactional
    public QuizSubmissionResponse take(Long quizId, QuizSubmissionRequest input) {
        Quiz quiz = findQuiz(quizId);
        User student = access.requireEnrolledStudent(quiz.getModule().getCourse(), input.studentId());
        int score = QuizGrader.score(quiz.getQuestions(), input.answers());
        QuizSubmission result = new QuizSubmission(quiz, student, score, quiz.getQuestions().size(), Instant.now());
        results.save(result);
        return QuizSubmissionResponse.from(result);
    }

    public List<QuizSubmissionResponse> results(Long quizId) {
        findQuiz(quizId);
        return results.findByQuizIdOrderById(quizId).stream().map(QuizSubmissionResponse::from).toList();
    }

    public List<QuizSubmissionResponse> history(Long studentId) {
        access.findUser(studentId);
        return results.findByStudentIdOrderById(studentId).stream().map(QuizSubmissionResponse::from).toList();
    }

    public QuizSubmissionResponse result(Long submissionId) {
        return QuizSubmissionResponse.from(findQuizSubmission(submissionId));
    }

    private void addQuestions(Quiz quiz, List<QuestionRequest> questions) {
        for (QuestionRequest item : questions) {
            QuizGrader.checkOptions(item);
            Question question = quiz.addQuestion(item.text().strip());
            for (AnswerOptionRequest option : item.options()) {
                question.addOption(option.text().strip(), option.correct());
            }
        }
    }

    private Quiz findQuiz(Long quizId) {
        return quizzes.findById(quizId).orElseThrow(() -> ApiException.notFound("Тест не найден"));
    }

    private QuizSubmission findQuizSubmission(Long submissionId) {
        return results.findById(submissionId).orElseThrow(() -> ApiException.notFound("Результат не найден"));
    }
}
