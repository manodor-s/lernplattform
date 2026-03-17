

CREATE TABLE `app_user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_email` (`email`)
);

CREATE TABLE `Lesson` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `ordinal` INT NOT NULL,
    `title` VARCHAR(255) NOT NULL,
    `text` TEXT NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE `Exercise` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `lesson_id` BIGINT UNSIGNED NOT NULL,
    `title` VARCHAR(255) NOT NULL,
    `description` TEXT NOT NULL,
    `instruction` TEXT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_exercise_lesson_id` (`lesson_id`),
    CONSTRAINT `fk_exercise_lesson`
        FOREIGN KEY (`lesson_id`) REFERENCES `Lesson` (`id`)
);

CREATE TABLE `Hint` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `exercise_id` BIGINT UNSIGNED NOT NULL,
    `text` TEXT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_hint_exercise_id` (`exercise_id`),
    CONSTRAINT `fk_hint_exercise`
        FOREIGN KEY (`exercise_id`) REFERENCES `Exercise` (`id`)
);

CREATE TABLE `ExerciseTestcase` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `exercise_id` BIGINT UNSIGNED NOT NULL,
    `sample_input` TEXT NOT NULL,
    `sample_output` TEXT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_exercisetestcase_exercise_id` (`exercise_id`),
    CONSTRAINT `fk_exercisetestcase_exercise`
        FOREIGN KEY (`exercise_id`) REFERENCES `Exercise` (`id`)
);

CREATE TABLE `Quiz` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `lesson_id` BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_quiz_lesson_id` (`lesson_id`),
    CONSTRAINT `fk_quiz_lesson`
        FOREIGN KEY (`lesson_id`) REFERENCES `Lesson` (`id`)
);

CREATE TABLE `Question` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `quiz_id` BIGINT UNSIGNED NOT NULL,
    `question_text` TEXT NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_question_quiz_id` (`quiz_id`),
    CONSTRAINT `fk_question_quiz`
        FOREIGN KEY (`quiz_id`) REFERENCES `Quiz` (`id`)
);

CREATE TABLE `Answer` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `question_id` BIGINT UNSIGNED NOT NULL,
    `answer_text` TEXT NOT NULL,
    `is_correct` BOOLEAN NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_answer_question_id` (`question_id`),
    CONSTRAINT `fk_answer_question`
        FOREIGN KEY (`question_id`) REFERENCES `Question` (`id`)
);

CREATE TABLE `UserQuiz` (
    `user_id` BIGINT UNSIGNED NOT NULL,
    `quiz_id` BIGINT UNSIGNED NOT NULL,
    `is_finished` BOOLEAN NOT NULL,
    `score` INT NOT NULL,
    PRIMARY KEY (`user_id`, `quiz_id`),
    CONSTRAINT `fk_userquiz_user`
        FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`),
    CONSTRAINT `fk_userquiz_quiz`
        FOREIGN KEY (`quiz_id`) REFERENCES `Quiz` (`id`)
);

CREATE TABLE `UserExercise` (
    `user_id` BIGINT UNSIGNED NOT NULL,
    `exercise_id` BIGINT UNSIGNED NOT NULL,
    `is_finished` BOOLEAN NOT NULL,
    PRIMARY KEY (`user_id`, `exercise_id`),
    CONSTRAINT `fk_userexercise_user`
        FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`),
    CONSTRAINT `fk_userexercise_exercise`
        FOREIGN KEY (`exercise_id`) REFERENCES `Exercise` (`id`)
);

CREATE TABLE `UserLesson` (
    `user_id` BIGINT UNSIGNED NOT NULL,
    `lesson_id` BIGINT UNSIGNED NOT NULL,
    `is_finished` BOOLEAN NOT NULL,
    PRIMARY KEY (`user_id`, `lesson_id`),
    CONSTRAINT `fk_userlesson_user`
        FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`),
    CONSTRAINT `fk_userlesson_lesson`
        FOREIGN KEY (`lesson_id`) REFERENCES `Lesson` (`id`)
);

CREATE TABLE `UserExerciseAnswer` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `exercise_id` BIGINT UNSIGNED NOT NULL,
    `answer_text` TEXT NOT NULL,
    `is_correct` BOOLEAN NOT NULL,
    `attempt_number` INT NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_userexerciseanswer_user_id` (`user_id`),
    KEY `idx_userexerciseanswer_exercise_id` (`exercise_id`),
    KEY `idx_userexerciseanswer_attempt` (`user_id`, `exercise_id`, `attempt_number`),
    CONSTRAINT `fk_userexerciseanswer_user`
        FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`),
    CONSTRAINT `fk_userexerciseanswer_exercise`
        FOREIGN KEY (`exercise_id`) REFERENCES `Exercise` (`id`)
);

CREATE TABLE `UserQuestionAnswer` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `question_id` BIGINT UNSIGNED NOT NULL,
    `answer_id` BIGINT UNSIGNED NOT NULL,
    `is_correct` BOOLEAN NOT NULL,
    `attempt_number` INT NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_userquestionanswer_user_id` (`user_id`),
    KEY `idx_userquestionanswer_question_id` (`question_id`),
    KEY `idx_userquestionanswer_answer_id` (`answer_id`),
    KEY `idx_userquestionanswer_attempt` (`user_id`, `question_id`, `attempt_number`),
    CONSTRAINT `fk_userquestionanswer_user`
        FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`),
    CONSTRAINT `fk_userquestionanswer_question`
        FOREIGN KEY (`question_id`) REFERENCES `Question` (`id`),
    CONSTRAINT `fk_userquestionanswer_answer`
        FOREIGN KEY (`answer_id`) REFERENCES `Answer` (`id`)
);


