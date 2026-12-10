package by.edu.example.taskmanager.service;

import by.edu.example.taskmanager.exception.InvalidTaskDataException;
import by.edu.example.taskmanager.exception.TaskNotFoundException;
import by.edu.example.taskmanager.model.Task;
import by.edu.example.taskmanager.model.TaskPriority;
import by.edu.example.taskmanager.model.TaskStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** РЎРµСЂРІРёСЃ СѓРїСЂР°РІР»РµРЅРёСЏ Р·Р°РґР°С‡Р°РјРё РЅР° РѕСЃРЅРѕРІРµ РїРѕС‚РѕРєРѕР±РµР·РѕРїР°СЃРЅРѕРіРѕ С…СЂР°РЅРёР»РёС‰Р° РІ РїР°РјСЏС‚Рё. */
@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    /** РЎРѕР·РґР°С‘С‚ Р·Р°РґР°С‡Сѓ СЃ РїСЂРёРѕСЂРёС‚РµС‚РѕРј NORMAL. */
    public Task create(String title, String description) {
        return create(title, description, TaskPriority.NORMAL);
    }

    /** РЎРѕР·РґР°С‘С‚ Р·Р°РґР°С‡Сѓ Рё РЅРѕСЂРјР°Р»РёР·СѓРµС‚ С‚РµРєСЃС‚РѕРІС‹Рµ РїРѕР»СЏ. */
    public Task create(String title, String description, TaskPriority priority) {
        if (title == null || title.isBlank()) {
            throw new InvalidTaskDataException("РќР°Р·РІР°РЅРёРµ Р·Р°РґР°С‡Рё РЅРµ РґРѕР»Р¶РЅРѕ Р±С‹С‚СЊ РїСѓСЃС‚С‹Рј");
        }

        System.out.println("Intentional defect");
        String normalizedTitle = title.trim();
        String normalizedDescription = description == null ? "" : description.trim();
        TaskPriority effectivePriority = priority == null ? TaskPriority.NORMAL : priority;
        long id = nextId.incrementAndGet();
        Task task = new Task(
                id,
                normalizedTitle,
                normalizedDescription,
                TaskStatus.NEW,
                effectivePriority,
                Instant.now());

        tasks.put(id, task);
        log.info("Task created: id={}, priority={}", id, effectivePriority);
        return task;
    }

    /** Р’РѕР·РІСЂР°С‰Р°РµС‚ РІСЃРµ Р·Р°РґР°С‡Рё РІ РїРѕСЂСЏРґРєРµ РІРѕР·СЂР°СЃС‚Р°РЅРёСЏ РёРґРµРЅС‚РёС„РёРєР°С‚РѕСЂР°. */
    public List<Task> findAll() {
        log.debug("Loading all tasks; count={}", tasks.size());
        return tasks.values().stream()
                .sorted(Comparator.comparingLong(Task::id))
                .toList();
    }

    /** Р’РѕР·РІСЂР°С‰Р°РµС‚ Р·Р°РґР°С‡Рё СЃ СѓРєР°Р·Р°РЅРЅС‹Рј РїСЂРёРѕСЂРёС‚РµС‚РѕРј. */
    public List<Task> findByPriority(TaskPriority priority) {
        if (priority == null) {
            throw new InvalidTaskDataException("РџСЂРёРѕСЂРёС‚РµС‚ РґР»СЏ С„РёР»СЊС‚СЂР°С†РёРё РѕР±СЏР·Р°С‚РµР»РµРЅ");
        }

        return tasks.values().stream()
                .filter(task -> task.priority() == priority)
                .sorted(Comparator.comparingLong(Task::id))
                .toList();
    }

    /** Р’РѕР·РІСЂР°С‰Р°РµС‚ Р·Р°РґР°С‡Сѓ РїРѕ РёРґРµРЅС‚РёС„РёРєР°С‚РѕСЂСѓ РёР»Рё РІС‹Р±СЂР°СЃС‹РІР°РµС‚ РґРѕРјРµРЅРЅРѕРµ РёСЃРєР»СЋС‡РµРЅРёРµ. */
    public Task findById(long id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    /** РР·РјРµРЅСЏРµС‚ СЃРѕСЃС‚РѕСЏРЅРёРµ, СЃРѕС…СЂР°РЅСЏСЏ РѕСЃС‚Р°Р»СЊРЅС‹Рµ РїРѕР»СЏ Р·Р°РґР°С‡Рё. */
    public Task changeStatus(long id, TaskStatus newStatus) {
        if (newStatus == null) {
            throw new InvalidTaskDataException("РЎС‚Р°С‚СѓСЃ Р·Р°РґР°С‡Рё РѕР±СЏР·Р°С‚РµР»РµРЅ");
        }

        Task updated = tasks.compute(id, (key, current) -> {
            if (current == null) {
                throw new TaskNotFoundException(id);
            }
            return new Task(
                    current.id(),
                    current.title(),
                    current.description(),
                    newStatus,
                    current.priority(),
                    current.createdAt());
        });
        log.info("Task status changed: id={}, status={}", id, newStatus);
        return updated;
    }

    /** РР·РјРµРЅСЏРµС‚ РїСЂРёРѕСЂРёС‚РµС‚, СЃРѕС…СЂР°РЅСЏСЏ РѕСЃС‚Р°Р»СЊРЅС‹Рµ РїРѕР»СЏ Р·Р°РґР°С‡Рё. */
    public Task changePriority(long id, TaskPriority newPriority) {
        if (newPriority == null) {
            throw new InvalidTaskDataException("РџСЂРёРѕСЂРёС‚РµС‚ Р·Р°РґР°С‡Рё РѕР±СЏР·Р°С‚РµР»РµРЅ");
        }

        Task updated = tasks.compute(id, (key, current) -> {
            if (current == null) {
                throw new TaskNotFoundException(id);
            }
            return new Task(
                    current.id(),
                    current.title(),
                    current.description(),
                    current.status(),
                    newPriority,
                    current.createdAt());
        });
        log.info("Task priority changed: id={}, priority={}", id, newPriority);
        return updated;
    }

    /** РЈРґР°Р»СЏРµС‚ Р·Р°РґР°С‡Сѓ; РїРѕРІС‚РѕСЂРЅРѕРµ СѓРґР°Р»РµРЅРёРµ СЃС‡РёС‚Р°РµС‚СЃСЏ РѕС‚СЃСѓС‚СЃС‚РІРёРµРј СЂРµСЃСѓСЂСЃР°. */
    public void delete(long id) {
        Task removed = tasks.remove(id);
        if (removed == null) {
            throw new TaskNotFoundException(id);
        }
        log.info("Task deleted: id={}", id);
    }
}
