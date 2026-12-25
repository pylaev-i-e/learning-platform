package ru.learningplatform.service;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.AssignmentDto.AssignmentRequest;
import ru.learningplatform.dto.AssignmentDto.AssignmentResponse;
import ru.learningplatform.dto.AssignmentDto.GradeRequest;
import ru.learningplatform.dto.AssignmentDto.SubmissionRequest;
import ru.learningplatform.dto.AssignmentDto.SubmissionResponse;
import ru.learningplatform.entity.Assignment;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.Lesson;
import ru.learningplatform.entity.Submission;
import ru.learningplatform.entity.User;
import ru.learningplatform.repository.AssignmentRepository;
import ru.learningplatform.repository.LessonRepository;
import ru.learningplatform.repository.SubmissionRepository;

@Service
@Transactional(readOnly = true)
public class AssignmentService {
    private final LessonRepository lessons;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final CourseAccess access;

    public AssignmentService(LessonRepository lessons,
                             AssignmentRepository assignments,
                             SubmissionRepository submissions,
                             CourseAccess access) {
        this.lessons = lessons;
        this.assignments = assignments;
        this.submissions = submissions;
        this.access = access;
    }

    @Transactional
    public AssignmentResponse create(Long lessonId, AssignmentRequest input) {
        Lesson lesson = lessons.findById(lessonId)
                .orElseThrow(() -> ApiException.notFound("Урок не найден"));
        access.checkCourseTeacher(lesson.getModule().getCourse(), input.teacherId());
        Assignment assignment = new Assignment(lesson, input.title().strip(), input.description(),
                input.dueDate(), input.maxScore());
        lesson.getAssignments().add(assignment);
        return AssignmentResponse.from(assignments.save(assignment));
    }

    public AssignmentResponse get(Long assignmentId) {
        return AssignmentResponse.from(findAssignment(assignmentId));
    }

    @Transactional
    public AssignmentResponse update(Long assignmentId, AssignmentRequest input) {
        Assignment assignment = findAssignment(assignmentId);
        access.checkCourseTeacher(courseOf(assignment), input.teacherId());
        String title = input.title().strip();
        boolean textChanged = !assignment.getTitle().equals(title)
                || !assignment.getDescription().equals(input.description());
        if (textChanged && submissions.existsByAssignmentId(assignmentId)) {
            throw ApiException.conflict("После первой сдачи нельзя менять название и условие задания");
        }
        if (submissions.existsByAssignmentIdAndScoreGreaterThan(assignmentId, input.maxScore())) {
            throw ApiException.conflict("Максимум ниже уже выставленной оценки");
        }
        assignment.update(title, input.description(), input.dueDate(), input.maxScore());
        return AssignmentResponse.from(assignment);
    }

    @Transactional
    public void delete(Long assignmentId, Long teacherId) {
        Assignment assignment = findAssignment(assignmentId);
        access.checkCourseTeacher(courseOf(assignment), teacherId);
        if (submissions.existsByAssignmentId(assignmentId)) {
            throw ApiException.conflict("По заданию уже есть решения");
        }
        assignment.getLesson().getAssignments().remove(assignment);
    }

    public List<AssignmentResponse> forStudent(Long studentId) {
        access.requireStudent(studentId);
        return assignments.forStudent(studentId).stream().map(AssignmentResponse::from).toList();
    }

    @Transactional
    public SubmissionResponse submit(Long assignmentId, SubmissionRequest input) {
        Assignment assignment = findAssignment(assignmentId);
        User student = access.requireEnrolledStudent(courseOf(assignment), input.studentId());
        if (submissions.existsByAssignmentIdAndStudentId(assignmentId, student.getId())) {
            throw ApiException.conflict("Студент уже сдал это задание");
        }
        Instant now = Instant.now();
        if (assignment.isOverdue(now)) {
            throw ApiException.conflict("Срок сдачи задания истёк");
        }
        Submission submission = new Submission(assignment, student, input.content(), now);
        submissions.save(submission);
        return SubmissionResponse.from(submission);
    }

    public List<SubmissionResponse> submissionsForAssignment(Long assignmentId) {
        findAssignment(assignmentId);
        return submissions.findByAssignmentIdOrderById(assignmentId).stream().map(SubmissionResponse::from).toList();
    }

    public List<SubmissionResponse> submissionsForStudent(Long studentId) {
        access.findUser(studentId);
        return submissions.findByStudentIdOrderById(studentId).stream().map(SubmissionResponse::from).toList();
    }

    public SubmissionResponse submission(Long submissionId) {
        return SubmissionResponse.from(findSubmission(submissionId));
    }

    @Transactional
    public SubmissionResponse grade(Long submissionId, GradeRequest input) {
        Submission submission = findSubmission(submissionId);
        Assignment assignment = submission.getAssignment();
        access.checkCourseTeacher(courseOf(assignment), input.teacherId());
        if (!assignment.acceptsScore(input.score())) {
            throw ApiException.invalid("Допустимая оценка от 0 до " + assignment.getMaxScore());
        }
        submission.grade(input.score(), input.feedback());
        return SubmissionResponse.from(submission);
    }

    private Course courseOf(Assignment assignment) {
        return assignment.getLesson().getModule().getCourse();
    }

    private Assignment findAssignment(Long assignmentId) {
        return assignments.findById(assignmentId).orElseThrow(() -> ApiException.notFound("Задание не найдено"));
    }

    private Submission findSubmission(Long submissionId) {
        return submissions.findById(submissionId).orElseThrow(() -> ApiException.notFound("Решение не найдено"));
    }
}
