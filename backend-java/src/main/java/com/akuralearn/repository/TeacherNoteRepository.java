package com.akuralearn.repository;

import com.akuralearn.model.entity.TeacherNote;
import com.akuralearn.model.entity.StudentProfile;
import com.akuralearn.model.entity.TeacherProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TeacherNoteRepository extends JpaRepository<TeacherNote, UUID> {

    List<TeacherNote> findByStudent(StudentProfile student);

    List<TeacherNote> findByStudentOrderByCreatedAtDesc(StudentProfile student);

    List<TeacherNote> findByTeacher(TeacherProfile teacher);

    List<TeacherNote> findByStudentAndWeekNumber(StudentProfile student, Integer weekNumber);
}
