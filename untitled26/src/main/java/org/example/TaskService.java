package org.example;// TaskService.java
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;


public class TaskService {
    private final TaskDao taskDao;
    private final Scanner scanner;

    public TaskService(TaskDao taskDao) {
        this.taskDao = taskDao;
        this.scanner = new Scanner(System.in);
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n Задачки ");
            System.out.println("1. Показать все задачи");
            System.out.println("2. Показать задачи на сегодня");
            System.out.println("3. Показать просроченные задачи");
            System.out.println("4. Показать выполненные задачи");
            System.out.println("5. Добавить задачу");
            System.out.println("6. Удалить задачу");
            System.out.println("7. Отметить как выполненную");
            System.out.println("8. Поменять");
            System.out.println("0. Выход");
            System.out.print("Приказывайте, сэр: ");

            int choice = readIntInput();

            switch (choice) {
                case 1 -> showAllTasks();
                case 2 -> showTodayTasks();
                case 3 -> showOverdueTasks();
                case 4 -> showCompletedTasks();
                case 5 -> addTask();
                case 6 -> deleteTask();
                case 7 -> markTaskAsCompleted();
                case 8 -> updateTask();
                case 0 -> {
                    System.out.println("Выйти из цитадели?");
                    return;
                }
            }
        }
    }

    private void showAllTasks() {
        List<Task> tasks = taskDao.findAll();
        printTaskList("Все и сразу", tasks);
    }

    private void showTodayTasks() {
        List<Task> tasks = taskDao.findTodayTasks();
        printTaskList("На сегодня", tasks);
    }

    private void showOverdueTasks() {
        List<Task> tasks = taskDao.findOverdueTasks();
        printTaskList("Просраченные", tasks);
    }

    private void showCompletedTasks() {
        List<Task> tasks = taskDao.findByCompleted(true);
        printTaskList("Выполненные", tasks);
    }

    private void showPendingTasks() {
        List<Task> tasks = taskDao.findByCompleted(false);
        printTaskList("Задачи", tasks);
    }

    private void addTask() {
        System.out.println("\n Новая задача");

        System.out.print("Название: ");
        String title = scanner.nextLine();

        System.out.print("Описание: ");
        String description = scanner.nextLine();

        System.out.print("Срок (гггг-мм-дд): ");
        String dueDateStr = scanner.nextLine();
        LocalDate dueDate = LocalDate.parse(dueDateStr);

        System.out.print("Категория: ");
        String category = scanner.nextLine();

        System.out.println("Приоритет:");
        System.out.println("1. Низкий");
        System.out.println("2. Средний");
        System.out.println("3. Высокий");
        System.out.print("Выберите приоритет: ");
        int priorityChoice = readIntInput();

        Task.Priority priority = switch (priorityChoice) {
            case 1 -> Task.Priority.LOW;
            case 3 -> Task.Priority.HIGH;
            default -> Task.Priority.MEDIUM;
        };

        Task task = new Task(title, description, dueDate, priority, category);
        Long taskId = taskDao.save(task);

        System.out.println("Задача с ID: " + taskId);
    }

    private void deleteTask() {
        System.out.print("Введите ID ");
        Long taskId = readLongInput();

        if (taskDao.delete(taskId)) {
            System.out.println("Задача удалена");
        } else {
            System.out.println("Задача не найдена!");
        }
    }

    private void markTaskAsCompleted() {
        System.out.print("Введите ID ");
        Long taskId = readLongInput();

        if (taskDao.markAsCompleted(taskId)) {
            System.out.println("Задача выполненная");
        } else {
            System.out.println("Задача не найдена!");
        }
    }

    private void updateTask() {
        System.out.print("Введите ID ");
        Long taskId = readLongInput();

        Optional<Task> optionalTask = taskDao.findById(taskId);
        if (optionalTask.isEmpty()) {
            System.out.println("Задача не найдена!");
            return;
        }

        Task task = optionalTask.get();
        System.out.println("Редактирование ");

        System.out.print("Новое название (текущее: " + task.getTitle() + "): ");
        String newTitle = scanner.nextLine();
        if (!newTitle.trim().isEmpty()) {
            task.setTitle(newTitle);
        }

        System.out.print("Новое описание (текущее: " + task.getDescription() + "): ");
        String newDescription = scanner.nextLine();
        if (!newDescription.trim().isEmpty()) {
            task.setDescription(newDescription);
        }

        System.out.print("Новый срок (гггг-мм-дд, текущий: " + task.getDueDate() + "): ");
        String newDueDateStr = scanner.nextLine();
        if (!newDueDateStr.trim().isEmpty()) {
            task.setDueDate(LocalDate.parse(newDueDateStr));
        }

        System.out.print("Новая категория (текущая: " + task.getCategory() + "): ");
        String newCategory = scanner.nextLine();
        if (!newCategory.trim().isEmpty()) {
            task.setCategory(newCategory);
        }

        if (taskDao.update(task)) {
            System.out.println("Задача обновлена");
        }
    }


    private void printTaskList(String title, List<Task> tasks) {
        System.out.println(title);
        if (tasks.isEmpty()) {
            System.out.println("Задачи не найдены.");
        } else {
            for (int i = 0; i < tasks.size(); i++) {
                System.out.println((i + 1) + ". " + tasks.get(i));
                Task task = tasks.get(i);
                if (task.getDescription() != null && !task.getDescription().trim().isEmpty()) {
                    System.out.println(" Описание: " + task.getDescription());
                }
                System.out.println("   ID: " + task.getId());
                System.out.println();
            }
        }
    }

    private int readIntInput() {
        while (true) {
            try {
                int input = Integer.parseInt(scanner.nextLine());
                return input;
            } catch (NumberFormatException e) {
                System.out.print("не число ");
            }
        }
    }

    private Long readLongInput() {
        while (true) {
            try {
                return Long.parseLong(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("не число ");
            }
        }
    }
}