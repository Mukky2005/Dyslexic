package com.akuralearn.repository;

import com.akuralearn.model.entity.AssignedActivity;
import com.akuralearn.model.entity.StudentProfile;
import com.akuralearn.model.entity.TeacherProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssignedActivityRepository extends JpaRepository<AssignedActivity, UUID> {

    List<AssignedActivity> findByStudent(StudentProfile student);

    List<AssignedActivity> findByStudentAndStatus(StudentProfile student, AssignedActivity.ActivityStatus status);

    List<AssignedActivity> findByTeacher(TeacherProfile teacher);

    List<AssignedActivity> findByStudentOrderByAssignedDateDesc(StudentProfile student);
}
