package by.edu.example.taskmanager.service;

import by.edu.example.taskmanager.exception.InvalidTaskPriorityException;
import by.edu.example.taskmanager.model.TaskPriority;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Разбирает строковое представление приоритета задачи без учёта регистра. */
@Component
public class TaskPriorityParser {

    /** Преобразует строковое значение приоритета в элемент перечисления TaskPriority. */
    public TaskPriority parse(String rawValue) {
        if (rawValue == null) {
            return null;
        }
        try {
            return TaskPriority.valueOf(rawValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException cause) {
            throw new InvalidTaskPriorityException(rawValue, cause);
        }
    }
}
