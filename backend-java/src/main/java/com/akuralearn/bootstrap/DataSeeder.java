package com.akuralearn.bootstrap;

import com.akuralearn.model.entity.ActivityLibrary;
import com.akuralearn.model.entity.Organization;
import com.akuralearn.model.entity.TeacherProfile;
import com.akuralearn.model.entity.User;
import com.akuralearn.repository.ActivityLibraryRepository;
import com.akuralearn.repository.OrganizationRepository;
import com.akuralearn.repository.TeacherProfileRepository;
import com.akuralearn.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final TeacherProfileRepository teacherProfileRepository;
    private final ActivityLibraryRepository activityLibraryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        seedOrganizations();
        seedTeacher();
        seedActivities();
    }

    private void seedOrganizations() {
        if (organizationRepository.count() == 0) {
            log.info("Seeding Organizations...");

            createOrganization("DAV Public School", "Delhi", "Delhi");
            createOrganization("MAV School", "Mumbai", "Maharashtra");
            createOrganization("Greenwood High", "Bangalore", "Karnataka");
            createOrganization("St. Mary's School", "Chennai", "Tamil Nadu");
            createOrganization("Vellore International School", "Vellore", "Tamil Nadu",
                    Organization.OrganizationType.SCHOOL);
            createOrganization("Chennai Govt Higher Secondary School", "Chennai", "Tamil Nadu",
                    Organization.OrganizationType.GOVT_SCHOOL);
        }
    }

    private Organization createOrganization(String name, String district, String state) {
        return createOrganization(name, district, state, Organization.OrganizationType.SCHOOL);
    }

    private Organization createOrganization(String name, String district, String state,
            Organization.OrganizationType type) {
        Organization org = Organization.builder()
                .name(name)
                .type(type)
                .district(district)
                .state(state)
                .officialEmail("contact@" + name.toLowerCase().replace(" ", "") + ".com")
                .contactPersonName("Admin")
                .phone("1234567890")
                .status(Organization.OrganizationStatus.ACTIVE)
                .approvalDate(LocalDateTime.now())
                .build();

        return organizationRepository.save(org);
    }

    private void seedTeacher() {
        // Seeding teachers for all schools to ensure students can register
        seedTeacher("DAV Public School", "teacher1@gmail.com", "Demo Teacher");
        seedTeacher("Greenwood High", "greenwood.teacher@gmail.com", "Greenwood Teacher");
        seedTeacher("St. Mary's School", "stmarys.teacher@gmail.com", "St. Mary's Teacher");
        seedTeacher("Vellore International School", "vis.teacher@gmail.com", "VIS Teacher");
    }

    private void seedTeacher(String schoolName, String email, String name) {
        if (userRepository.findByEmail(email).isEmpty()) {
            log.info("Seeding Teacher for " + schoolName + "...");

            Optional<Organization> school = organizationRepository.findAll().stream()
                    .filter(o -> o.getName().equals(schoolName))
                    .findFirst();

            if (school.isEmpty()) {
                log.warn(schoolName + " not found, skipping teacher seed.");
                return;
            }

            User user = User.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode("password123"))
                    .name(name)
                    .role(User.UserRole.TEACHER)
                    .phone("9876543210")
                    .isActive(true)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            user = userRepository.save(user);

            TeacherProfile profile = TeacherProfile.builder()
                    .user(user)
                    .organization(school.get())
                    .status(TeacherProfile.TeacherStatus.ACTIVE)
                    .studentCount(0)
                    .maxStudents(30)
                    .createdAt(LocalDateTime.now())
                    .build();

            teacherProfileRepository.save(profile);
            log.info("Teacher " + name + " seeded successfully.");
        }
    }

    private void seedActivities() {
        if (activityLibraryRepository.count() == 0) {
            log.info("Seeding Activities...");

            // Spelling
            createActivity("Word Builder",
                    "Arrange letters to form correct words from sounds.",
                    "Listen to the word, then drag the letters into the correct order.",
                    "Improved spelling and phonemic awareness",
                    "Device with sound",
                    10,
                    ActivityLibrary.DyslexiaLevel.LOW_LEVEL,
                    ActivityLibrary.ActivityType.SPELLING);

            // Listening
            createActivity("Sound Match",
                    "Identify objects based on their initial sounds.",
                    "Listen to the sound (e.g., 'Buh') and select the object that starts with it (e.g., Ball).",
                    "Better auditory processing",
                    "Headphones recommended",
                    5,
                    ActivityLibrary.DyslexiaLevel.LOW_LEVEL,
                    ActivityLibrary.ActivityType.LISTENING);

            // Memory
            createActivity("Symbol Flip",
                    "Match pairs of identical symbols to train visual memory.",
                    "Flip cards to find matching pairs. Try to remember card positions.",
                    "Enhanced visual working memory",
                    "None",
                    15,
                    ActivityLibrary.DyslexiaLevel.MID_LEVEL,
                    ActivityLibrary.ActivityType.MEMORY);

            // Reading
            createActivity("Sight Word Chase",
                    "Recognize and read high-frequency words quickly.",
                    "Read the word shown on the screen out loud before it disappears.",
                    "Increased reading speed and fluency",
                    "Microphone enabled",
                    10,
                    ActivityLibrary.DyslexiaLevel.MID_LEVEL,
                    ActivityLibrary.ActivityType.READING);

            log.info("Activities seeded successfully.");
        }
    }

    private void createActivity(String name, String objective, String instructions, String outcomes, String materials,
            Integer duration, ActivityLibrary.DyslexiaLevel level, ActivityLibrary.ActivityType type) {
        ActivityLibrary activity = ActivityLibrary.builder()
                .name(name)
                .objective(objective)
                .instructions(instructions)
                .expectedOutcomes(outcomes)
                .materialsNeeded(materials)
                .durationMinutes(duration)
                .dyslexiaLevel(level)
                .activityType(type)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        activityLibraryRepository.save(activity);
    }
}
